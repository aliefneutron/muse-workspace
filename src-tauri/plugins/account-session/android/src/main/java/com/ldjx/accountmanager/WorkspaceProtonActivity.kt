// Copyright 2026 Alief Neutron. Apache-2.0.
package com.ldjx.accountmanager

import android.content.Intent
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.os.PersistableBundle
import androidx.appcompat.app.AlertDialog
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
open class WorkspaceProtonActivity : AppCompatActivity() {
    protected open val webshare = false
    private val portalOrigin get() = if (webshare) WorkspaceWebsharePolicy.ORIGIN else WorkspaceProtonPolicy.ORIGIN
    private val portalHome get() = if (webshare) WorkspaceWebsharePolicy.ORIGIN else WorkspaceProtonPolicy.DOWNLOADS
    private fun capturePage(url: String) = if (webshare) WorkspaceWebsharePolicy.isPage(url) else WorkspaceProtonPolicy.isCapturePage(url)
    private fun accountPage(url: String) = if (webshare) WorkspaceWebsharePolicy.isPage(url) else WorkspaceProtonPolicy.isAccountPage(url)
    private fun captureOrigin(url: String) = if (webshare) WorkspaceWebsharePolicy.isOrigin(url) else WorkspaceProtonPolicy.isCaptureOrigin(url)

    private var browser: WebView? = null
    private var hook: ScriptHandler? = null
    private lateinit var status: TextView
    private var importing = false
    private var proxyChooserShowing = false
    private val portalLabel get() = if (webshare) "Webshare" else "Proton"
    private val navigation = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val dark = getSharedPreferences("workspace_ui", 0).getBoolean("dark", systemDark)
        setTheme(androidx.appcompat.R.style.Theme_AppCompat_DayNight_NoActionBar)
        delegate.localNightMode = if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        super.onCreate(savedInstanceState)
        title = if (webshare) "Webshare · Muse Workspace" else "Proton · Muse Workspace"
        val bg = Color.parseColor(if (dark) "#130F1D" else "#F7F3FC")
        val fg = Color.parseColor(if (dark) "#F5EFFF" else "#241A37")
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = if (dark) 0 else View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        val pad = (8 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val heading = TextView(this).apply {
            text = if (webshare) "Webshare · Muse Workspace" else "Proton VPN · Muse Workspace"; textSize = 18f; setTextColor(fg)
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
        if (webshare) row("Dashboard / Proxy List" to { browser?.loadUrl(portalHome) })
        else row("Login / Konfigurasi" to { browser?.loadUrl(portalHome) },
            "Daftar Gratis" to { browser?.loadUrl(WorkspaceProtonPolicy.SIGNUP) })
        row("Kembali" to { goBack() }, "Browser luar" to {
            status.text = "Untuk browser luar, gunakan impor file atau tempel proxy secara manual setelah selesai."
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(portalHome))) }
        }, "Selesai" to { finish() })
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
            val profile = if (webshare) "workspace-webshare-proxy" else "workspace-proton-vpn"
            WebViewCompat.setProfile(view, profile)
            check(WebViewCompat.getProfile(view).name == profile)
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
            WebViewCompat.addWebMessageListener(view, "workspaceConfigBridge", setOf(portalOrigin)) {
                web, message, source, mainFrame, _ ->
                if (mainFrame && captureOrigin(source.toString()) &&
                    capturePage(web.url ?: "") && message.type == WebMessageCompat.TYPE_STRING) {
                    if (webshare) handleWebshareMessage(message.data) else handleMessage(message.data)
                }
            }
            val script = assets.open(if (webshare) "workspace-webshare-copy.js" else "workspace-proton-download.js").bufferedReader().use { it.readText() }
            hook = WebViewCompat.addDocumentStartJavaScript(view, script, setOf(portalOrigin))
            view.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(web: WebView, request: WebResourceRequest): Boolean {
                    if (!request.isForMainFrame) return false
                    if (accountPage(request.url.toString())) return false
                    if (request.url.scheme == "https" && request.url.host in setOf("proton.me", "www.proton.me", "protonvpn.com", "www.protonvpn.com", "webshare.io", "www.webshare.io")) {
                        runCatching { startActivity(Intent(Intent.ACTION_VIEW, request.url)) }
                        return true
                    }
                    status.text = "Navigasi di luar akun $portalLabel dibatasi. Gunakan Browser luar jika diperlukan."
                    return true
                }
                override fun onPageFinished(web: WebView, url: String?) {
                    if (!importing) status.text = if (webshare) "Halaman resmi Webshare. Pilih Proxy List → Copy URL HTTP/SOCKS5. URL masuk otomatis ke pengaturan akun; tekan Simpan untuk memakai." else "Halaman resmi Proton. Login → Downloads → WireGuard → Create → Download. File .conf langsung diimpor."
                }
                override fun onReceivedSslError(web: WebView, handler: SslErrorHandler, error: SslError) {
                    handler.cancel()
                    status.text = "Sertifikat halaman tidak valid. Periksa tanggal HP dan jaringan, lalu coba lagi."
                }
                override fun onReceivedError(web: WebView, request: WebResourceRequest, error: WebResourceError) {
                    if (request.isForMainFrame) status.text = "Halaman $portalLabel gagal dimuat. Periksa internet lalu buka dashboard lagi."
                }
            }
            view.webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(web: WebView, value: Int) { progress.progress = value; progress.visibility = if (value < 100) View.VISIBLE else View.GONE }
                override fun onPermissionRequest(request: PermissionRequest) { request.deny() }
            }
            view.setDownloadListener { url, _, disposition, mime, _ ->
                if (webshare) { status.text = "Gunakan Copy URL pada Proxy List untuk mengisi proxy akun."; return@setDownloadListener }
                if (!capturePage(view.url ?: "")) return@setDownloadListener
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
            status.text = if (webshare) "Login Webshare, pilih Proxy List dan Copy URL proxy. Pembelian paket tetap dilakukan sendiri." else "Login akun Proton yang sudah ada, atau pilih Daftar Gratis."
            view.loadUrl(portalHome)
        } catch (_: Exception) {
            status.text = "Browser $portalLabel tidak dapat disiapkan. Perbarui Android System WebView dan coba lagi."
        }
    }

    private fun handleWebshareMessage(raw: String?) {
        if (raw == null || raw.length > 20000 || importing || proxyChooserShowing) return
        try {
            val payload = JSONObject(raw)
            if (payload.optString("kind") != "proxy") return
            val urls = WorkspaceWebsharePolicy.proxies(payload.getString("text"))
            if (urls.size == 1) completeWebshare(urls[0])
            else {
                proxyChooserShowing = true
                AlertDialog.Builder(this).setTitle("Pilih proxy untuk akun ini")
                    .setItems(urls.map { value -> val uri = java.net.URI(value); "${uri.host}:${uri.port}" }.toTypedArray()) { _, index -> completeWebshare(urls[index]) }
                    .setNegativeButton("Batal", null)
                    .setOnDismissListener { proxyChooserShowing = false }.show()
            }
        } catch (_: Exception) {
            status.text = "URL proxy tidak valid. Pilih Copy URL HTTP/SOCKS5, bukan username atau password saja. Maksimum 20 proxy."
        }
    }

    private fun completeWebshare(url: String) {
        val clip = ClipData.newPlainText("Proxy Webshare", url)
        clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
        runCatching { getSystemService(ClipboardManager::class.java).setPrimaryClip(clip) }
        WorkspaceWebshareBridge.complete(url)
        finish()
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
        if (webshare) WorkspaceWebshareBridge.complete(null)
        super.onDestroy()
    }
}
