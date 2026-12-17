package com.romanempire.aurelisdigital

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator

class MainActivity : AppCompatActivity() {
    private enum class ScreenState { SPLASH, LOADING, CONTENT, OFFLINE, TIMEOUT, UNAVAILABLE }

    private lateinit var root: FrameLayout
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var webView: WebView
    private lateinit var statusLayer: LinearLayout
    private lateinit var statusTitle: TextView
    private lateinit var statusMessage: TextView
    private lateinit var statusButton: MaterialButton
    private lateinit var progress: CircularProgressIndicator
    private lateinit var connectivityManager: ConnectivityManager
    private lateinit var splashView: SplashView
    private var screenState = ScreenState.SPLASH
    private var fileChooserCallback: android.webkit.ValueCallback<Array<Uri>>? = null
    private var wasOffline = false
    private var mainFrameUnavailable = false

    private val fileChooser = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val callback = fileChooserCallback ?: return@registerForActivityResult
        val selected = if (result.resultCode == RESULT_OK) {
            WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        } else {
            null
        }
        callback.onReceiveValue(selected)
        fileChooserCallback = null
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            runOnUiThread {
                if (wasOffline || screenState == ScreenState.OFFLINE) {
                    wasOffline = false
                    loadWebsite()
                }
            }
        }

        override fun onLost(network: Network) {
            runOnUiThread {
                if (!isConnected()) {
                    wasOffline = true
                    if (screenState != ScreenState.SPLASH) showStatus(ScreenState.OFFLINE)
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        hideSystemBars()
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        buildInterface()
        configureWebView()
        registerNetworkCallback()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (::webView.isInitialized && webView.canGoBack()) {
                    webView.goBack()
                } else if (screenState != ScreenState.CONTENT) {
                    loadWebsite()
                } else {
                    finish()
                }
            }
        })
    }

    private fun buildInterface() {
        root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(8, 10, 15)) }
        swipeRefresh = SwipeRefreshLayout(this).apply {
            setColorSchemeColors(Color.rgb(216, 182, 106))
            setProgressBackgroundColorSchemeColor(Color.rgb(17, 21, 29))
            setOnRefreshListener { loadWebsite() }
        }
        webView = WebView(this)
        swipeRefresh.addView(
            webView,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
        root.addView(
            swipeRefresh,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
        statusLayer = createStatusLayer()
        root.addView(
            statusLayer,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
        progress = CircularProgressIndicator(this).apply {
            indicatorSize = dp(38)
            trackThickness = dp(3)
            setIndicatorColor(Color.rgb(216, 182, 106))
            trackColor = Color.rgb(50, 42, 27)
        }
        root.addView(
            progress,
            FrameLayout.LayoutParams(dp(42), dp(42), Gravity.CENTER)
        )
        setContentView(root)
        showStatus(ScreenState.SPLASH)
        splashView = SplashView(this) {
            root.removeView(splashView)
            loadWebsite()
        }
        root.addView(
            splashView,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
    }

    private fun createStatusLayer(): LinearLayout {
        val layer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(32), dp(24), dp(32), dp(24))
            setBackgroundColor(Color.rgb(8, 10, 15))
            visibility = View.GONE
        }
        val emblem = EmblemView(this).apply { reveal() }
        layer.addView(emblem, LinearLayout.LayoutParams(dp(128), dp(128)).apply {
            bottomMargin = dp(30)
        })
        val title = TextView(this).apply {
            text = getString(R.string.loading)
            setTextColor(Color.rgb(245, 222, 160))
            textSize = 23f
            typeface = android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        layer.addView(title, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        statusTitle = title
        statusMessage = TextView(this).apply {
            setTextColor(Color.rgb(167, 163, 154))
            textSize = 15f
            gravity = Gravity.CENTER
            setLineSpacing(dp(4).toFloat(), 1f)
        }
        layer.addView(statusMessage, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(12)
            bottomMargin = dp(26)
        })
        statusButton = MaterialButton(this).apply {
            text = getString(R.string.retry)
            setTextColor(Color.rgb(8, 10, 15))
            backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(216, 182, 106))
            cornerRadius = dp(28)
            setOnClickListener { loadWebsite() }
        }
        layer.addView(statusButton, LinearLayout.LayoutParams(dp(172), dp(52)))
        return layer
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        webView.setBackgroundColor(Color.rgb(8, 10, 15))
        webView.isVerticalScrollBarEnabled = false
        webView.isHorizontalScrollBarEnabled = false
        webView.overScrollMode = View.OVER_SCROLL_NEVER
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            builtInZoomControls = false
            displayZoomControls = false
            cacheMode = WebSettings.LOAD_DEFAULT
            safeBrowsingEnabled = true
        }
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, false)
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                return handleNavigation(request.url)
            }

            @Deprecated("Deprecated in Java")
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                return handleNavigation(Uri.parse(url))
            }

            override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                mainFrameUnavailable = false
                if (screenState != ScreenState.SPLASH) {
                    screenState = ScreenState.LOADING
                    statusLayer.visibility = View.GONE
                    progress.visibility = View.VISIBLE
                }
            }

            override fun onPageCommitVisible(view: WebView, url: String?) {
                if (mainFrameUnavailable) return
                screenState = ScreenState.CONTENT
                statusLayer.visibility = View.GONE
                progress.visibility = View.GONE
                swipeRefresh.isRefreshing = false
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                if (request.isForMainFrame) {
                    showStatus(if (isConnected()) ScreenState.TIMEOUT else ScreenState.OFFLINE)
                }
            }

            override fun onReceivedHttpError(
                view: WebView,
                request: WebResourceRequest,
                errorResponse: android.webkit.WebResourceResponse
            ) {
                if (request.isForMainFrame && errorResponse.statusCode >= 500) {
                    mainFrameUnavailable = true
                    showStatus(ScreenState.UNAVAILABLE)
                }
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView,
                filePathCallback: android.webkit.ValueCallback<Array<Uri>>,
                fileChooserParams: FileChooserParams
            ): Boolean {
                fileChooserCallback?.onReceiveValue(null)
                fileChooserCallback = filePathCallback
                return try {
                    fileChooser.launch(fileChooserParams.createIntent())
                    true
                } catch (_: ActivityNotFoundException) {
                    fileChooserCallback = null
                    filePathCallback.onReceiveValue(null)
                    false
                }
            }
        }
        webView.setDownloadListener(DownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            val uri = Uri.parse(url)
            if (!uri.scheme.equals("https", ignoreCase = true)) {
                Toast.makeText(this, "Only secure downloads are supported.", Toast.LENGTH_SHORT).show()
                return@DownloadListener
            }
            val request = DownloadManager.Request(uri)
                .setMimeType(mimeType)
                .addRequestHeader("User-Agent", userAgent)
                .addRequestHeader("Cookie", CookieManager.getInstance().getCookie(url).orEmpty())
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    android.webkit.URLUtil.guessFileName(url, contentDisposition, mimeType)
                )
            (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
            Toast.makeText(this, "Download started.", Toast.LENGTH_SHORT).show()
        })
    }

    private fun handleNavigation(uri: Uri): Boolean {
        val url = uri.toString()
        if (NavigationPolicy.isTrustedWebsiteUrl(url)) return false
        if (NavigationPolicy.isWebUrl(url) ||
            uri.scheme.equals("mailto", ignoreCase = true) ||
            uri.scheme.equals("tel", ignoreCase = true)
        ) {
            return try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
                true
            } catch (_: ActivityNotFoundException) {
                true
            }
        }
        return true
    }

    private fun loadWebsite() {
        swipeRefresh.isRefreshing = false
        if (!isConnected()) {
            wasOffline = true
            showStatus(ScreenState.OFFLINE)
            return
        }
        screenState = ScreenState.LOADING
        statusLayer.visibility = View.GONE
        progress.visibility = View.VISIBLE
        if (webView.url.isNullOrBlank() || !NavigationPolicy.isTrustedWebsiteUrl(webView.url.orEmpty())) {
            webView.loadUrl(WEBSITE_URL)
        } else {
            webView.reload()
        }
    }

    private fun showStatus(state: ScreenState) {
        screenState = state
        swipeRefresh.isRefreshing = false
        progress.visibility = View.GONE
        if (state == ScreenState.SPLASH) {
            statusLayer.visibility = View.GONE
            return
        }
        statusLayer.visibility = View.VISIBLE
        when (state) {
            ScreenState.LOADING -> {
                statusTitle.setText(R.string.loading)
                statusMessage.text = ""
                statusButton.visibility = View.GONE
            }
            ScreenState.OFFLINE -> {
                statusTitle.setText(R.string.offline_title)
                statusMessage.setText(R.string.offline_message)
                statusButton.visibility = View.VISIBLE
            }
            ScreenState.TIMEOUT -> {
                statusTitle.setText(R.string.timeout_title)
                statusMessage.setText(R.string.timeout_message)
                statusButton.visibility = View.VISIBLE
            }
            ScreenState.UNAVAILABLE -> {
                statusTitle.setText(R.string.unavailable_title)
                statusMessage.setText(R.string.unavailable_message)
                statusButton.visibility = View.VISIBLE
            }
            else -> statusLayer.visibility = View.GONE
        }
    }

    private fun isConnected(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun registerNetworkCallback() {
        val request = android.net.NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(request, networkCallback)
    }

    private fun hideSystemBars() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        connectivityManager.unregisterNetworkCallback(networkCallback)
        fileChooserCallback?.onReceiveValue(null)
        fileChooserCallback = null
        webView.stopLoading()
        webView.destroy()
        super.onDestroy()
    }

    companion object {
        private const val WEBSITE_URL = "https://aurelis-digital.romanempire4777.workers.dev/"
    }
}
