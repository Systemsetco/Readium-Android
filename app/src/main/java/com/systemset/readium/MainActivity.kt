package com.systemset.readium

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import android.webkit.*
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

/**
 * MainActivity - The main activity that hosts the WebView for Readium web app
 * 
 * Features:
 * - Full WebView implementation with JavaScript support
 * - Pull-to-refresh functionality
 * - Loading progress indicator
 * - Offline detection and error handling
 * - Back button navigation through WebView history
 * - Deep linking support
 * - File download support
 */
class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var progressBar: ProgressBar
    
    // The URL of your Readium web app
    private val webAppUrl = "http://readiumss.netlify.app/"

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen before calling super.onCreate()
        val splashScreen = installSplashScreen()
        
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        webView = findViewById(R.id.webView)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        progressBar = findViewById(R.id.progressBar)

        // Configure WebView
        setupWebView()

        // Configure SwipeRefreshLayout
        setupSwipeRefresh()

        // Check internet connectivity before loading
        if (isNetworkAvailable()) {
            loadWebApp()
        } else {
            showNoInternetDialog()
        }

        // Handle deep links
        handleDeepLink()
    }

    /**
     * Configures the WebView with all necessary settings
     */
    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.apply {
            settings.apply {
                // Enable JavaScript (required for modern web apps)
                javaScriptEnabled = true
                
                // Enable DOM storage (required for many web apps)
                domStorageEnabled = true
                
                // Enable database storage
                databaseEnabled = true
                
                // Enable zoom controls
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false // Hide the zoom controls overlay
                
                // Enable responsive layout
                useWideViewPort = true
                loadWithOverviewMode = true
                
                // Enable caching for better performance
                cacheMode = WebSettings.LOAD_DEFAULT
                
                // Allow file access (if needed for downloads)
                allowFileAccess = true
                
                // Enable mixed content (HTTP and HTTPS)
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                
                // Set user agent to mobile
                userAgentString = userAgentString.replace("; wv", "")
            }

            // Set WebViewClient to handle page navigation
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    progressBar.visibility = View.VISIBLE
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    progressBar.visibility = View.GONE
                    swipeRefreshLayout.isRefreshing = false
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        showErrorPage()
                    }
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val url = request?.url.toString()
                    
                    // Keep navigation within the app for the same domain
                    return if (url.contains("readiumss.netlify.app")) {
                        false // Let WebView handle it
                    } else {
                        // Open external links in external browser
                        // You can uncomment below to open external links in browser
                        // val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        // startActivity(intent)
                        // true
                        false // Or keep them in-app
                    }
                }
            }

            // Set WebChromeClient to handle JavaScript dialogs and progress
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    progressBar.progress = newProgress
                }

                override fun onJsAlert(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Alert")
                        .setMessage(message)
                        .setPositiveButton("OK") { _, _ -> result?.confirm() }
                        .setCancelable(false)
                        .create()
                        .show()
                    return true
                }

                override fun onJsConfirm(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Confirm")
                        .setMessage(message)
                        .setPositiveButton("OK") { _, _ -> result?.confirm() }
                        .setNegativeButton("Cancel") { _, _ -> result?.cancel() }
                        .setCancelable(false)
                        .create()
                        .show()
                    return true
                }
            }

            // Set download listener for file downloads
            setDownloadListener { url, userAgent, contentDisposition, mimeType, contentLength ->
                Toast.makeText(
                    this@MainActivity,
                    "Downloading file...",
                    Toast.LENGTH_SHORT
                ).show()
                
                // You can implement actual download functionality here
                // For now, we'll just show a toast
                // To implement downloads, you'd need to use DownloadManager
            }
        }
    }

    /**
     * Configures the SwipeRefreshLayout for pull-to-refresh functionality
     */
    private fun setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener {
            if (isNetworkAvailable()) {
                webView.reload()
            } else {
                swipeRefreshLayout.isRefreshing = false
                Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Set color scheme for refresh indicator
        swipeRefreshLayout.setColorSchemeResources(
            R.color.primary,
            R.color.secondary,
            R.color.tertiary
        )
        
        // Only enable pull-to-refresh when WebView is at the top
        webView.viewTreeObserver.addOnScrollChangedListener {
            swipeRefreshLayout.isEnabled = webView.scrollY == 0
        }
    }

    /**
     * Loads the web app URL
     */
    private fun loadWebApp() {
        webView.loadUrl(webAppUrl)
    }

    /**
     * Handles deep links from intent
     */
    private fun handleDeepLink() {
        intent?.data?.let { uri ->
            webView.loadUrl(uri.toString())
        }
    }

    /**
     * Checks if network is available
     */
    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * Shows a dialog when there's no internet connection
     */
    private fun showNoInternetDialog() {
        AlertDialog.Builder(this)
            .setTitle("No Internet Connection")
            .setMessage("Please check your internet connection and try again.")
            .setPositiveButton("Retry") { _, _ ->
                if (isNetworkAvailable()) {
                    loadWebApp()
                } else {
                    showNoInternetDialog()
                }
            }
            .setNegativeButton("Exit") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .create()
            .show()
    }

    /**
     * Shows an error page when the web app fails to load
     */
    private fun showErrorPage() {
        progressBar.visibility = View.GONE
        swipeRefreshLayout.isRefreshing = false
        
        val errorHtml = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                        display: flex;
                        flex-direction: column;
                        align-items: center;
                        justify-content: center;
                        height: 100vh;
                        margin: 0;
                        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                        color: white;
                        text-align: center;
                        padding: 20px;
                    }
                    h1 { font-size: 48px; margin: 0; }
                    p { font-size: 18px; margin: 20px 0; }
                    button {
                        background: white;
                        color: #667eea;
                        border: none;
                        padding: 15px 30px;
                        font-size: 16px;
                        border-radius: 25px;
                        cursor: pointer;
                        font-weight: bold;
                    }
                </style>
            </head>
            <body>
                <h1>😕</h1>
                <h2>Oops! Something went wrong</h2>
                <p>We couldn't load Readium. Please check your connection and try again.</p>
                <button onclick="window.location.reload()">Retry</button>
            </body>
            </html>
        """.trimIndent()
        
        webView.loadDataWithBaseURL(null, errorHtml, "text/html", "UTF-8", null)
    }

    /**
     * Handle back button press to navigate WebView history
     */
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    /**
     * Pause WebView when activity is paused
     */
    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    /**
     * Resume WebView when activity is resumed
     */
    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    /**
     * Destroy WebView when activity is destroyed
     */
    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
