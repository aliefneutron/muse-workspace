// Copyright 2026 Alief Neutron. Apache-2.0.
package com.ldjx.accountmanager

import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.net.http.SslError
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.view.ViewGroup
import android.webkit.PermissionRequest
import android.webkit.SslErrorHandler
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.webkit.ScriptHandler
import androidx.webkit.WebMessageCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONObject

/** Independent Proton session. Only same-origin, main-frame config downloads enter the store. */
class WorkspaceProtonActivity : AppCompatActivity() {
    private var browser: WebView? = null
    private var hook: ScriptHandler? = null
    private lateinit var status: TextView
    private var importing = false
    private val navigation = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val dark = getSharedPreferences("workspace_ui", 0).getBoolean("dark", systemDark)
        setTheme(androidx.appcompat.R.style.Theme_AppCompat_DayNight_NoActionBar)
        delegate.localNightMode = if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        super.onCreate(savedInstanceState)
        title = "Proton · Muse Workspace"
        val bg = Color.parseColor(if (dark) "#130F1D" else "#F7F3FC")
        val fg = Color.parseColor(if (dark) "#F5EFFF" else "#241A37")
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = if (dark) 0 else View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        val pad = (8 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val heading = TextView(this).apply {
            text = "Proton VPN · Muse Workspace"; textSize = 18f; setTextColor(fg)
            setPadding(pad, pad, pad, 0)
        }
        root.addView(heading)
        status = TextView(this).apply { textSize = 12f; setTextColor(fg); setPadding(pad, pad, pad, pad) }
        root.addView(status)
        fun row(vararg actions: Pair<String, () -> Unit>) {
            val line = LinearLayout(this).apply { setPadding(pad, 0, pad, 0) }
            actions.forEach { (label, action) ->
                val button = Button(this).apply {
                    text = label; isAllCaps = false; textSize = 12f; setTextColor(Color.WHITE)
                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#7134CD"))
                    setOnClickListener { if (!importing) action() }
                }
                navigation.add(button)
                line.addView(button, LinearLayout.LayoutParams(0, -2, 1f))
            }
            root.addView(line)
        }
        row("Login / Konfigurasi" to { browser?.loadUrl(WorkspaceProtonPolicy.DOWNLOADS) },
            "Daftar Gratis" to { browser?.loadUrl(WorkspaceProtonPolicy.SIGNUP) })
        row("Kembali" to { goBack() }, "Selesai" to { finish() })
        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply { max = 100 }
        root.addView(progress, LinearLayout.LayoutParams(-1, 3 * pad / 4))
        setContentView(root)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { goBack() }
        })
        val features = listOf(WebViewFeature.MULTI_PROFILE, WebViewFeature.WEB_MESSAGE_LISTENER, WebViewFeature.DOCUMENT_START_SCRIPT)
        if (features.any { !WebViewFeature.isFeatureSupported(it) }) {
            status.text = "Sinkronisasi otomatis memerlukan Android System WebView terbaru. Perbarui WebView atau gunakan impor file manual."
            return
        }
        try {
            val view = WebView(this)
            browser = view
            WebViewCompat.setProfile(view, "workspace-proton-vpn")
            check(WebViewCompat.getProfile(view).name == "workspace-proton-vpn")
            WebViewCompat.getProfile(view).cookieManager.apply {
                setAcceptCookie(true)
                setAcceptThirdPartyCookies(view, true)
            }
            view.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                setSupportMultipleWindows(false)
                javaScriptCanOpenWindowsAutomatically = false
                useWideViewPort = true
                loadWithOverviewMode = true
            }
            WebViewCompat.addWebMessageListener(view, "workspaceConfigBridge", setOf(WorkspaceProtonPolicy.ORIGIN)) {
                web, message, source, mainFrame, _ ->
                if (mainFrame && WorkspaceProtonPolicy.isCaptureOrigin(source.toString()) &&
                    WorkspaceProtonPolicy.isCapturePage(web.url ?: "") && message.type == WebMessageCompat.TYPE_STRING) {
                    handleMessage(message.data)
                }
            }
            val script = assets.open("workspace-proton-download.js").bufferedReader().use { it.readText() }
            hook = WebViewCompat.addDocumentStartJavaScript(view, script, setOf(WorkspaceProtonPolicy.ORIGIN))
            view.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(web: WebView, request: WebResourceRequest): Boolean {
                    if (!request.isForMainFrame) return false
                    if (WorkspaceProtonPolicy.isAccountPage(request.url.toString())) return false
                    if (request.url.scheme == "https" && request.url.host in setOf("proton.me", "www.proton.me", "protonvpn.com", "www.protonvpn.com")) {
                        runCatching { startActivity(Intent(Intent.ACTION_VIEW, request.url)) }
                        return true
                    }
                    status.text = "Navigasi di luar halaman akun Proton dibatasi. Selesaikan login dan unduh konfigurasi dari Downloads."
                    return true
                }
                override fun onPageFinished(web: WebView, url: String?) {
                    if (!importing) status.text = "Halaman resmi Proton. Login → Downloads → WireGuard → Create → Download. File .conf langsung diimpor."
                }
                override fun onReceivedSslError(web: WebView, handler: SslErrorHandler, error: SslError) {
                    handler.cancel()
                    status.text = "Sertifikat halaman tidak valid. Periksa tanggal HP dan jaringan, lalu coba lagi."
                }
                override fun onReceivedError(web: WebView, request: WebResourceRequest, error: WebResourceError) {
                    if (request.isForMainFrame) status.text = "Halaman Proton gagal dimuat. Periksa internet lalu buka Login / Konfigurasi lagi."
                }
            }
            view.webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(web: WebView, value: Int) { progress.progress = value; progress.visibility = if (value < 100) View.VISIBLE else View.GONE }
                override fun onPermissionRequest(request: PermissionRequest) { request.deny() }
            }
            view.setDownloadListener { url, _, disposition, mime, _ ->
                if (!WorkspaceProtonPolicy.isCapturePage(view.url ?: "")) return@setDownloadListener
                if (url.length > 90000) { status.text = "Unduhan melebihi batas ukuran."; return@setDownloadListener }
                val guessed = runCatching { URLUtil.guessFileName(url, disposition, mime) }.getOrDefault("")
                val name = WorkspaceProtonPolicy.downloadName(url, guessed)
                if (name == null) {
                    status.text = "Pilih Download pada konfigurasi WireGuard .conf, bukan installer atau OpenVPN."
                    return@setDownloadListener
                }
                val safeUrl = JSONObject.quote(url)
                val safeName = JSONObject.quote(name.take(120))
                view.evaluateJavascript("window.__workspaceCaptureDownload && window.__workspaceCaptureDownload($safeUrl, $safeName);", null)
            }
            root.addView(view, LinearLayout.LayoutParams(-1, 0, 1f))
            status.text = "Login akun Proton yang sudah ada, atau pilih Daftar Gratis."
            view.loadUrl(WorkspaceProtonPolicy.DOWNLOADS)
        } catch (_: Exception) {
            status.text = "Browser Proton tidak dapat disiapkan. Perbarui Android System WebView dan coba lagi."
        }
    }

    private fun handleMessage(raw: String?) {
        if (importing || raw == null) return
        if (raw.length > 90000) { status.text = "Konfigurasi melebihi batas ukuran."; return }
        try {
            val payload = JSONObject(raw)
            if (payload.optString("kind") != "wireguard") {
                status.text = "Unduhan konfigurasi gagal dibaca. Tekan Download .conf lagi; impor file manual juga tersedia."
                return
            }
            if (WorkspaceVpnRuntime.up || WorkspaceVpnRuntime.busy) {
                status.text = "Putuskan VPN terlebih dahulu sebelum mengganti konfigurasi."
                return
            }
            val name = payload.getString("name").take(120).substringAfterLast('/').substringAfterLast('\\')
            require(name.endsWith(".conf", true))
            val encoded = payload.getString("base64")
            require(encoded.length <= 87384)
            val bytes = Base64.decode(encoded, Base64.DEFAULT)
            require(bytes.isNotEmpty() && bytes.size <= WorkspaceVpnConfig.MAX_BYTES)
            importing = true
            navigation.forEach { it.isEnabled = false }
            status.text = "Memvalidasi dan menyimpan konfigurasi terenkripsi…"
            WorkspaceVpnRuntime.worker.execute {
                try {
                    WorkspaceVpnConfig.parse(bytes, packageName)
                    WorkspaceVpnStore.save(applicationContext, bytes, name)
                    WorkspaceVpnRuntime.failure = null
                    WorkspaceVpnRuntime.status = "Konfigurasi Proton tersinkron otomatis. Tekan Hubungkan VPN."
                    WorkspaceVpnRuntime.ipResult = "IP dan negara belum diperiksa."
                    runOnUiThread { if (!isFinishing && !isDestroyed) { setResult(RESULT_OK); finish() } }
                } catch (_: Exception) {
                    runOnUiThread {
                        importing = false
                        navigation.forEach { it.isEnabled = true }
                        status.text = "Konfigurasi tidak valid atau gagal disimpan. Konfigurasi lama dipertahankan. Unduh WireGuard full tunnel dengan DNS."
                    }
                }
            }
        } catch (_: Exception) {
            status.text = "Data unduhan bukan konfigurasi WireGuard yang valid."
        }
    }

    private fun goBack() {
        if (importing) return
        val view = browser
        if (view != null && view.canGoBack()) view.goBack() else finish()
    }

    override fun onDestroy() {
        runCatching { hook?.remove() }
        browser?.let { view ->
            view.stopLoading()
            runCatching { WebViewCompat.removeWebMessageListener(view, "workspaceConfigBridge") }
            (view.parent as? ViewGroup)?.removeView(view)
            view.destroy()
        }
        browser = null
        super.onDestroy()
    }
}
