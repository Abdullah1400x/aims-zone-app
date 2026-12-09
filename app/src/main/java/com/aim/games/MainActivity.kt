package com.aim.games

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import org.json.JSONObject
import java.io.File
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var loadingOverlay: LinearLayout
    private lateinit var loadingLogo: ImageView
    private lateinit var loadingPercentText: TextView
    private lateinit var offlineLayout: LinearLayout
    private lateinit var retryButton: Button

    private var pulseAnimator: ObjectAnimator? = null
    private var isInitialLoad = true
    private val portalUrl = "https://aimszone.web.app/Game/"
    private val versionJsonUrl = "https://aimszone.web.app/Game/version.json"
    private var backPressedTime: Long = 0

    private var downloadId: Long = -1L
    private var downloadReceiver: BroadcastReceiver? = null
    private var isReceiverRegistered = false
    private var isInstallTriggered = false

    private val progressHandler = Handler(Looper.getMainLooper())
    private var progressRunnable: Runnable? = null
    private var updateProgressBar: ProgressBar? = null
    private var updateProgressText: TextView? = null
    private var updateProgressContainer: LinearLayout? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        enableImmersiveMode()

        webView = findViewById(R.id.webView)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        loadingOverlay = findViewById(R.id.loadingOverlay)
        loadingLogo = findViewById(R.id.loadingLogo)
        loadingPercentText = findViewById(R.id.loadingPercentText)
        offlineLayout = findViewById(R.id.offlineLayout)
        retryButton = findViewById(R.id.retryButton)

        startLogoPulseAnimation()
        setupWebView()
        setupBackNavigation()

        swipeRefresh.setOnRefreshListener {
            if (isNetworkAvailable()) {
                offlineLayout.visibility = View.GONE
                webView.reload()
            } else {
                swipeRefresh.isRefreshing = false
                showOfflineScreen()
            }
        }

        retryButton.setOnClickListener {
            showLoadingTransition()
            checkForForceUpdate {
                loadPortal()
            }
        }

        checkForForceUpdate {
            loadPortal()
        }
    }

    private fun startLogoPulseAnimation() {
        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.94f, 1.06f)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.94f, 1.06f)
        pulseAnimator = ObjectAnimator.ofPropertyValuesHolder(loadingLogo, scaleX, scaleY).apply {
            duration = 800
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            start()
        }
    }

    private fun showLoadingTransition() {
        loadingOverlay.alpha = 1f
        loadingOverlay.visibility = View.VISIBLE
        pulseAnimator?.start()
    }

    private fun hideLoadingTransition() {
        if (loadingOverlay.visibility != View.VISIBLE) return
        loadingOverlay.animate()
            .alpha(0f)
            .setDuration(400)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    loadingOverlay.visibility = View.GONE
                    pulseAnimator?.cancel()
                }
            })
            .start()
    }

    private fun enableImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.allowFileAccess = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                loadingPercentText.text = "Loading $newProgress%"
                if (newProgress >= 100) {
                    swipeRefresh.isRefreshing = false
                    if (isInitialLoad) {
                        isInitialLoad = false
                        hideLoadingTransition()
                    }
                }
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                offlineLayout.visibility = View.GONE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                swipeRefresh.isRefreshing = false
                if (isInitialLoad) {
                    isInitialLoad = false
                    hideLoadingTransition()
                }
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false
                if (url.contains("aimszone.web.app") ||
                    url.contains("gamemonetize") ||
                    url.contains("gamedistribution")
                ) {
                    return false
                }
                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    true
                } catch (e: Exception) {
                    false
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    showOfflineScreen()
                }
            }
        }
    }

    private fun getCurrentVersionCode(): Int {
        return try {
            val info = packageManager.getPackageInfo(packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                info.versionCode
            }
        } catch (e: Exception) {
            1
        }
    }

    private fun checkForForceUpdate(onNoUpdateNeeded: () -> Unit) {
        if (!isNetworkAvailable()) {
            onNoUpdateNeeded()
            return
        }

        Thread {
            try {
                val jsonText = URL(versionJsonUrl).readText()
                val obj = JSONObject(jsonText)
                val latestCode = obj.optInt("latest_version_code", getCurrentVersionCode())
                val forceUpdate = obj.optBoolean("force_update", true)
                val apkUrl = obj.optString("apk_url", "")
                val message = obj.optString(
                    "message",
                    "অ্যাপটির নতুন ভার্সন এসেছে। ব্যবহার চালিয়ে যেতে এখনই আপডেট করুন।"
                )

                runOnUiThread {
                    if (latestCode > getCurrentVersionCode() && forceUpdate && apkUrl.isNotEmpty()) {
                        loadingOverlay.visibility = View.GONE
                        pulseAnimator?.cancel()
                        showForceUpdateDialog(message, apkUrl)
                    } else {
                        onNoUpdateNeeded()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { onNoUpdateNeeded() }
            }
        }.start()
    }

    private fun showForceUpdateDialog(message: String, apkUrl: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_force_update, null)

        val messageText = dialogView.findViewById<TextView>(R.id.updateMessageText)
        val btnUpdateNow = dialogView.findViewById<Button>(R.id.btnUpdateNow)
        val btnBrowserDownload = dialogView.findViewById<Button>(R.id.btnBrowserDownload)
        val btnExitApp = dialogView.findViewById<TextView>(R.id.btnExitApp)

        updateProgressContainer = dialogView.findViewById(R.id.updateProgressContainer)
        updateProgressBar = dialogView.findViewById(R.id.updateProgressBar)
        updateProgressText = dialogView.findViewById(R.id.updateProgressText)

        messageText.text = message

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnUpdateNow.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !packageManager.canRequestPackageInstalls()
            ) {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:$packageName")
                    )
                )
                Toast.makeText(
                    this,
                    "Allow permission for AIM's Zone, then tap Update Now again",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                btnUpdateNow.isEnabled = false
                btnBrowserDownload.isEnabled = false
                btnUpdateNow.text = "Downloading..."
                updateProgressContainer?.visibility = View.VISIBLE
                updateProgressBar?.progress = 0
                updateProgressText?.text = "Downloading... 0%"
                downloadAndInstallApk(apkUrl)
            }
        }

        btnBrowserDownload.setOnClickListener {
            openApkInBrowser(apkUrl)
        }

        btnExitApp.setOnClickListener {
            stopProgressTracking()
            dialog.dismiss()
            finishAffinity()
        }

        dialog.show()
    }

    private fun openApkInBrowser(apkUrl: String) {
        try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(browserIntent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "ব্রাউজার ওপেন করা যায়নি। লিংকটি কপি করে ব্রাউজারে দিন।",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun downloadAndInstallApk(apkUrl: String) {
        isInstallTriggered = false
        val fileName = "AimsZone_Update.apk"
        val outFile = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
        if (outFile.exists()) outFile.delete()

        val request = DownloadManager.Request(Uri.parse(apkUrl))
            .setTitle("AIM's Zone Update")
            .setDescription("Downloading latest version...")
            .setDestinationUri(Uri.fromFile(outFile))
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        cleanupReceiver()
        downloadReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) ?: -1L
                if (id == downloadId && !isInstallTriggered) {
                    isInstallTriggered = true
                    stopProgressTracking()
                    cleanupReceiver()
                    if (outFile.exists() && outFile.length() > 0L) {
                        updateProgressBar?.progress = 100
                        updateProgressText?.text = "Download complete! Opening installer..."
                        installApkFile(outFile)
                    } else {
                        updateProgressText?.text = "File not found. Try Browser option."
                        Toast.makeText(
                            this@MainActivity,
                            "Update file incomplete or missing. Try Browser download.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(
                downloadReceiver,
                IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(downloadReceiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
        }
        isReceiverRegistered = true

        val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadId = dm.enqueue(request)
        startProgressTracking(dm, downloadId, outFile)
    }

    private fun startProgressTracking(dm: DownloadManager, id: Long, outFile: File) {
        stopProgressTracking()
        progressRunnable = object : Runnable {
            override fun run() {
                val query = DownloadManager.Query().setFilterById(id)
                dm.query(query)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val bytesIdx =
                            cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                        val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                        val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)

                        if (bytesIdx != -1 && totalIdx != -1) {
                            val bytesDownloaded = cursor.getLong(bytesIdx)
                            val totalBytes = cursor.getLong(totalIdx)
                            if (totalBytes > 0L) {
                                val percent = ((bytesDownloaded * 100L) / totalBytes)
                                    .toInt()
                                    .coerceIn(0, 100)
                                updateProgressBar?.progress = percent
                                updateProgressText?.text = "Downloading... $percent%"
                            }
                        }

                        if (statusIdx != -1) {
                            val status = cursor.getInt(statusIdx)
                            if (status == DownloadManager.STATUS_SUCCESSFUL && !isInstallTriggered) {
                                isInstallTriggered = true
                                stopProgressTracking()
                                cleanupReceiver()
                                if (outFile.exists() && outFile.length() > 0L) {
                                    updateProgressBar?.progress = 100
                                    updateProgressText?.text = "Download complete! Opening installer..."
                                    installApkFile(outFile)
                                } else {
                                    updateProgressText?.text = "File not found. Try Browser option."
                                }
                                return
                            } else if (status == DownloadManager.STATUS_FAILED) {
                                stopProgressTracking()
                                cleanupReceiver()
                                updateProgressText?.text = "Download failed! Use Browser option."
                                return
                            }
                        }
                    }
                }
                progressHandler.postDelayed(this, 300L)
            }
        }
        progressHandler.post(progressRunnable!!)
    }

    private fun stopProgressTracking() {
        progressRunnable?.let { progressHandler.removeCallbacks(it) }
        progressRunnable = null
    }

    private fun installApkFile(apkFile: File) {
        try {
            val authority = "$packageName.fileprovider"
            val uri = FileProvider.getUriForFile(this, authority, apkFile)

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                clipData = ClipData.newRawUri("APK", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            grantUriPermission(
                packageName,
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            startActivity(intent)
        } catch (e: Exception) {
            updateProgressText?.text = "Install error: ${e.localizedMessage ?: "Failed"}"
            Toast.makeText(
                this,
                "Install screen open করা যায়নি: ${e.localizedMessage ?: "Unknown error"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun cleanupReceiver() {
        if (isReceiverRegistered && downloadReceiver != null) {
            try {
                unregisterReceiver(downloadReceiver)
            } catch (_: Exception) {
            }
            isReceiverRegistered = false
            downloadReceiver = null
        }
    }

    private fun loadPortal() {
        if (isNetworkAvailable()) {
            offlineLayout.visibility = View.GONE
            webView.visibility = View.VISIBLE
            webView.loadUrl(portalUrl)
        } else {
            showOfflineScreen()
        }
    }

    private fun showOfflineScreen() {
        swipeRefresh.isRefreshing = false
        loadingOverlay.visibility = View.GONE
        pulseAnimator?.cancel()
        offlineLayout.visibility = View.VISIBLE
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    if (backPressedTime + 2000 > System.currentTimeMillis()) {
                        finish()
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Press back again to exit AIM's Zone",
                            Toast.LENGTH_SHORT
                        ).show()
                        backPressedTime = System.currentTimeMillis()
                    }
                }
            }
        })
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersiveMode()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onDestroy() {
        stopProgressTracking()
        cleanupReceiver()
        pulseAnimator?.cancel()
        webView.destroy()
        super.onDestroy()
    }
}
