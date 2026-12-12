package com.aim.games

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.aim.games.data.Game
import com.aim.games.data.GameCatalog
import com.aim.games.ui.GameLoadingBgView
import org.json.JSONObject

/**
 * One dedicated, fullscreen screen for a single game.
 * Orientation, URL and title come from the game catalog.
 */
class GameActivity : AppCompatActivity() {

    companion object {
        private const val EX_TITLE = "title"
        private const val EX_EMOJI = "emoji"
        private const val EX_URL = "url"
        private const val EX_TAB = "tab"
        private const val EX_ORIENTATION = "orientation"
        private const val EX_PLAYER = "player"
        private const val EX_GAME_ID = "game_id"
        private const val EX_COLOR_START = "color_start"
        private const val EX_COLOR_END = "color_end"

        fun intent(
            context: Context,
            game: Game,
            playerName: String,
            roomCode: String? = null
        ): Intent {
            val baseUrl = GameCatalog.resolveUrl(game)
            val cleanCode = roomCode?.trim()?.uppercase()?.takeIf { it.matches(Regex("^[A-Z0-9]{6}$")) }
            val finalUrl = if (cleanCode != null && game.tab.isNullOrBlank()) {
                Uri.parse(baseUrl).buildUpon().appendQueryParameter("room", cleanCode).build().toString()
            } else {
                baseUrl
            }
            return Intent(context, GameActivity::class.java).apply {
                putExtra(EX_TITLE, game.title)
                putExtra(EX_EMOJI, game.emoji)
                putExtra(EX_URL, finalUrl)
                putExtra(EX_TAB, game.tab)
                putExtra(EX_ORIENTATION, game.orientation)
                putExtra(EX_PLAYER, playerName)
                putExtra(EX_GAME_ID, game.id)
                putExtra(EX_COLOR_START, game.colorStart)
                putExtra(EX_COLOR_END, game.colorEnd)
            }
        }
    }

    private lateinit var webView: WebView
    private lateinit var loadingOverlay: View
    private lateinit var loadingPercent: TextView
    private lateinit var errorLayout: LinearLayout

    private lateinit var gameUrl: String
    private var legacyTab: String? = null
    private var playerName: String = ""
    private var overlayHidden = false
    private var renderGone = false
    private var leaveDialog: AlertDialog? = null

    @SuppressLint("SetJavaScriptEnabled", "AddJavascriptInterface")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation = when (intent.getStringExtra(EX_ORIENTATION)) {
            "landscape" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            "auto" -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
            else -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_game)
        enterImmersiveMode()

        gameUrl = intent.getStringExtra(EX_URL) ?: GameCatalog.BASE + "/Game/"
        legacyTab = intent.getStringExtra(EX_TAB)
        playerName = intent.getStringExtra(EX_PLAYER) ?: ""

        webView = findViewById(R.id.gameWebView)
        ViewCompat.setOnApplyWindowInsetsListener(webView) { view, insets ->
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(0, 0, 0, ime.bottom)
            val density = view.resources.displayMetrics.density.coerceAtLeast(1f)
            val imeCssPx = kotlin.math.round(ime.bottom / density).toInt()
            webView.post {
                webView.evaluateJavascript(
                    "document.documentElement.style.setProperty('--ime-h','${imeCssPx}px');window.dispatchEvent(new Event('aims-ime'));",
                    null
                )
            }
            insets
        }
        loadingOverlay = findViewById(R.id.loadingOverlay)
        loadingPercent = findViewById(R.id.loadingPercent)
        errorLayout = findViewById(R.id.errorLayout)
        findViewById<TextView>(R.id.loadingTitle).text = intent.getStringExtra(EX_TITLE) ?: ""
        findViewById<TextView>(R.id.loadingEmoji).text = intent.getStringExtra(EX_EMOJI) ?: ""
        findViewById<GameLoadingBgView>(R.id.loadingArtwork).setGame(
            id = intent.getStringExtra(EX_GAME_ID) ?: "",
            start = intent.getIntExtra(EX_COLOR_START, 0xFF3B82F6.toInt()),
            end = intent.getIntExtra(EX_COLOR_END, 0xFF7C3AED.toInt())
        )

        findViewById<Button>(R.id.retryButton).setOnClickListener { retry() }
        findViewById<Button>(R.id.closeButton).setOnClickListener { finish() }

        setupWebView()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = confirmLeave()
        })

        loadGame()
    }

    // ---------------------------------------------------------------- WebView

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val s = webView.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.mediaPlaybackRequiresUserGesture = false
        s.allowFileAccess = false
        s.useWideViewPort = true
        s.loadWithOverviewMode = true
        // Lets the web pages know they are running inside the app.
        s.userAgentString = s.userAgentString + " AimsZoneApp/2"

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        webView.setBackgroundColor(0xFF0F172A.toInt())
        webView.addJavascriptInterface(Bridge(), "AimsApp")

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                loadingPercent.text = when {
                    newProgress < 45 -> "Loading game…"
                    newProgress < 90 -> "Connecting to arena…"
                    else -> "Almost ready…"
                }
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                errorLayout.visibility = View.GONE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (overlayHidden) return
                val tab = legacyTab
                if (tab.isNullOrBlank()) {
                    hideLoading()
                } else {
                    // Current portal is a single page with tabs: show only the chosen game.
                    view?.evaluateJavascript(legacyScript(tab)) {
                        webView.postDelayed({ hideLoading() }, 450)
                    }
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                val host = uri.host ?: return false
                val gameHost = Uri.parse(gameUrl).host
                val portalHost = Uri.parse(GameCatalog.BASE).host
                val path = uri.path ?: ""
                return when {
                    host == gameHost && host != portalHost -> false
                    // Stay inside the games area; never open the main website inside the app.
                    host == portalHost -> !path.startsWith("/Game")
                    host.endsWith("gamemonetize.com") || host.endsWith("gamedistribution.com") -> false
                    else -> {
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, uri))
                        } catch (_: Exception) {
                        }
                        true
                    }
                }
            }

            override fun onReceivedError(
                view: WebView?, request: WebResourceRequest?, error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) showError()
            }

            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                renderGone = true
                showError()
                return true
            }
        }
    }

    private fun legacyScript(tab: String): String {
        val jsTab = JSONObject.quote(tab)
        val jsName = JSONObject.quote(playerName)
        return """
        (function(){
          var tab = $jsTab, pname = $jsName;
          if(!window.__aimsInjected){
            window.__aimsInjected = true;
            var st = document.createElement('style');
            st.textContent = '.topbar,.video-hero,.feature-strip,.tabs{display:none!important} body{overscroll-behavior:none}';
            document.head.appendChild(st);
          }
          var tries = 0;
          (function apply(){
            var b = document.querySelector('[data-tab="' + tab + '"]');
            var sec = document.getElementById(tab);
            if(b) b.click();
            ['lname','tname'].forEach(function(id){
              var e = document.getElementById(id);
              if(e && !e.value && pname) e.value = pname;
            });
            var done = !!(b && sec && !sec.classList.contains('hidden'));
            if(!done && tries++ < 20) setTimeout(apply, 150); else window.scrollTo(0,0);
          })();
        })();
        """.trimIndent()
    }

    private fun loadGame() {
        overlayHidden = false
        loadingOverlay.alpha = 1f
        loadingOverlay.visibility = View.VISIBLE
        if (isNetworkAvailable()) {
            errorLayout.visibility = View.GONE
            webView.loadUrl(gameUrl)
        } else {
            showError()
        }
    }

    private fun retry() {
        if (renderGone) {
            recreate()
        } else {
            loadGame()
        }
    }

    private fun hideLoading() {
        if (overlayHidden) return
        overlayHidden = true
        loadingOverlay.animate().alpha(0f).setDuration(350).withEndAction {
            loadingOverlay.visibility = View.GONE
        }.start()
    }

    private fun showError() {
        overlayHidden = true
        loadingOverlay.visibility = View.GONE
        errorLayout.visibility = View.VISIBLE
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // ------------------------------------------------------------- Back / UI

    private fun confirmLeave() {
        if (errorLayout.visibility == View.VISIBLE) {
            finish()
            return
        }
        if (leaveDialog?.isShowing == true) return
        leaveDialog = AlertDialog.Builder(this)
            .setTitle("Leave game?")
            .setMessage("If you are in an online room, your game may be interrupted.")
            .setPositiveButton("Leave") { _, _ -> finish() }
            .setNegativeButton("Stay", null)
            .show()
    }

    private fun enterImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enterImmersiveMode()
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
        leaveDialog?.dismiss()
        webView.destroy()
        super.onDestroy()
    }

    /** Small API that game pages can call: AimsApp.exitGame(), AimsApp.vibrate(ms), AimsApp.playerName(). */
    inner class Bridge {
        @JavascriptInterface
        fun exitGame() {
            runOnUiThread { finish() }
        }

        @JavascriptInterface
        fun playerName(): String = playerName

        /** Opens the Android share sheet (used by "Invite Friends"). */
        @JavascriptInterface
        fun share(text: String) {
            runOnUiThread {
                try {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    startActivity(Intent.createChooser(send, "Invite friends"))
                } catch (_: Exception) {
                }
            }
        }

        @JavascriptInterface
        fun copy(text: String) {
            runOnUiThread {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("AIM's Zone", text))
                Toast.makeText(this@GameActivity, "কপি হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun vibrate(ms: Int) {
            val duration = ms.coerceIn(1, 500).toLong()
            @Suppress("DEPRECATION")
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(duration)
            }
        }
    }
}
