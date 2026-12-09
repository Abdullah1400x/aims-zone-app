package com.aim.games

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * In-app updater (same behaviour as before, moved out of MainActivity).
 * Reads /Game/version.json:
 *   { "latest_version_code": 2, "force_update": true, "apk_url": "https://...", "message": "..." }
 */
class UpdateManager(private val activity: AppCompatActivity) {

    private val versionJsonUrl = "https://aimszone.web.app/Game/version.json"

    private var dialog: AlertDialog? = null
    private var downloadId: Long = -1L
    private var downloadReceiver: BroadcastReceiver? = null
    private var isReceiverRegistered = false
    private var isInstallTriggered = false

    private val progressHandler = Handler(Looper.getMainLooper())
    private var progressRunnable: Runnable? = null
    private var updateProgressBar: ProgressBar? = null
    private var updateProgressText: TextView? = null
    private var updateProgressContainer: LinearLayout? = null

    /** manual = true when the user taps "Check for updates" (shows feedback, allows dismissing). */
    fun check(manual: Boolean = false) {
        if (!isNetworkAvailable()) {
            if (manual) toast("No internet connection")
            return
        }
        Thread {
            try {
                val conn = URL(versionJsonUrl).openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.useCaches = false
                val obj = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val latestCode = obj.optInt("latest_version_code", getCurrentVersionCode())
                val force = obj.optBoolean("force_update", true)
                val apkUrl = obj.optString("apk_url", "")
                val message = obj.optString(
                    "message",
                    "অ্যাপটির নতুন ভার্সন এসেছে। ব্যবহার চালিয়ে যেতে এখনই আপডেট করুন।"
                )
                activity.runOnUiThread {
                    if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
                    if (latestCode > getCurrentVersionCode() && apkUrl.isNotEmpty() && (force || manual)) {
                        showUpdateDialog(message, apkUrl, force)
                    } else if (manual) {
                        toast("You're on the latest version")
                    }
                }
            } catch (e: Exception) {
                if (manual) activity.runOnUiThread { toast("Couldn't check for updates") }
            }
        }.start()
    }

    fun cleanup() {
        stopProgressTracking()
        cleanupReceiver()
        dialog?.dismiss()
        dialog = null
    }

    private fun toast(msg: String) = Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()

    private fun getCurrentVersionCode(): Int {
        return try {
            val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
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

    private fun showUpdateDialog(message: String, apkUrl: String, force: Boolean) {
        if (dialog?.isShowing == true) return
        val dialogView = activity.layoutInflater.inflate(R.layout.dialog_force_update, null)

        val messageText = dialogView.findViewById<TextView>(R.id.updateMessageText)
        val btnUpdateNow = dialogView.findViewById<Button>(R.id.btnUpdateNow)
        val btnBrowserDownload = dialogView.findViewById<Button>(R.id.btnBrowserDownload)
        val btnExitApp = dialogView.findViewById<TextView>(R.id.btnExitApp)

        updateProgressContainer = dialogView.findViewById(R.id.updateProgressContainer)
        updateProgressBar = dialogView.findViewById(R.id.updateProgressBar)
        updateProgressText = dialogView.findViewById(R.id.updateProgressText)

        messageText.text = message
        if (!force) btnExitApp.visibility = View.GONE

        val d = AlertDialog.Builder(activity)
            .setView(dialogView)
            .setCancelable(!force)
            .create()
        d.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog = d

        btnUpdateNow.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !activity.packageManager.canRequestPackageInstalls()
            ) {
                activity.startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${activity.packageName}")
                    )
                )
                Toast.makeText(
                    activity,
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

        btnBrowserDownload.setOnClickListener { openApkInBrowser(apkUrl) }

        btnExitApp.setOnClickListener {
            stopProgressTracking()
            d.dismiss()
            activity.finishAffinity()
        }

        d.show()
    }

    private fun openApkInBrowser(apkUrl: String) {
        try {
            activity.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            Toast.makeText(
                activity,
                "ব্রাউজার ওপেন করা যায়নি। লিংকটি কপি করে ব্রাউজারে দিন।",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun downloadAndInstallApk(apkUrl: String) {
        isInstallTriggered = false
        val outFile = File(
            activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            "AimsZone_Update.apk"
        )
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
                    onDownloadFinished(outFile)
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.registerReceiver(
                downloadReceiver,
                IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            activity.registerReceiver(downloadReceiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
        }
        isReceiverRegistered = true

        val dm = activity.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadId = dm.enqueue(request)
        startProgressTracking(dm, downloadId, outFile)
    }

    private fun onDownloadFinished(outFile: File) {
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
                activity,
                "Update file incomplete or missing. Try Browser download.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun startProgressTracking(dm: DownloadManager, id: Long, outFile: File) {
        stopProgressTracking()
        progressRunnable = object : Runnable {
            override fun run() {
                val query = DownloadManager.Query().setFilterById(id)
                dm.query(query)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val bytesIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                        val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                        val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)

                        if (bytesIdx != -1 && totalIdx != -1) {
                            val total = cursor.getLong(totalIdx)
                            if (total > 0L) {
                                val percent = ((cursor.getLong(bytesIdx) * 100L) / total).toInt().coerceIn(0, 100)
                                updateProgressBar?.progress = percent
                                updateProgressText?.text = "Downloading... $percent%"
                            }
                        }
                        if (statusIdx != -1) {
                            val status = cursor.getInt(statusIdx)
                            if (status == DownloadManager.STATUS_SUCCESSFUL && !isInstallTriggered) {
                                onDownloadFinished(outFile)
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
            val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.fileprovider", apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                clipData = ClipData.newRawUri("APK", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.grantUriPermission(activity.packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            activity.startActivity(intent)
        } catch (e: Exception) {
            updateProgressText?.text = "Install error: ${e.localizedMessage ?: "Failed"}"
            Toast.makeText(
                activity,
                "Install screen open করা যায়নি: ${e.localizedMessage ?: "Unknown error"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun cleanupReceiver() {
        if (isReceiverRegistered && downloadReceiver != null) {
            try {
                activity.unregisterReceiver(downloadReceiver)
            } catch (_: Exception) {
            }
            isReceiverRegistered = false
            downloadReceiver = null
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = activity.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
