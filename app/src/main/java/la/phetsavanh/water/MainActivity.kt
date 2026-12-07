package la.phetsavanh.water

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.setSupportZoom(false)

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.addJavascriptInterface(AndroidBridge(this, webView), "AndroidBridge")
        webView.loadUrl("file:///android_asset/index.html")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    class AndroidBridge(private val activity: AppCompatActivity, private val webView: WebView) {

        @JavascriptInterface
        fun saveBase64File(base64Data: String, fileName: String, mimeType: String, shareAfter: Boolean) {
            try {
                val cleanBase64 = if (base64Data.contains(",")) {
                    base64Data.substringAfter(",")
                } else {
                    base64Data
                }
                val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)

                // Save to Downloads/PhetsavanhWater (Android 10+ MediaStore)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                        put(
                            MediaStore.MediaColumns.RELATIVE_PATH,
                            Environment.DIRECTORY_DOWNLOADS + "/PhetsavanhWater"
                        )
                    }
                    val uri = activity.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        activity.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    }
                } else {
                    val dir = File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                        "PhetsavanhWater"
                    )
                    if (!dir.exists()) dir.mkdirs()
                    FileOutputStream(File(dir, fileName)).use { it.write(bytes) }
                }

                // Also write to cache for FileProvider sharing
                val exportDir = File(activity.cacheDir, "exports")
                if (!exportDir.exists()) exportDir.mkdirs()
                val shareFile = File(exportDir, fileName)
                FileOutputStream(shareFile).use { it.write(bytes) }

                activity.runOnUiThread {
                    Toast.makeText(
                        activity,
                        "ບັນທຶກໄຟລ໌ແລ້ວ: Downloads/PhetsavanhWater/$fileName",
                        Toast.LENGTH_LONG
                    ).show()

                    if (shareAfter) {
                        val contentUri = FileProvider.getUriForFile(
                            activity,
                            "${activity.packageName}.fileprovider",
                            shareFile
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = mimeType
                            putExtra(Intent.EXTRA_STREAM, contentUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        activity.startActivity(Intent.createChooser(shareIntent, "ແຊຣ໌ໄຟລ໌ $fileName"))
                    }
                }
            } catch (e: Exception) {
                activity.runOnUiThread {
                    Toast.makeText(activity, "ເກີດຂໍ້ຜິດພາດ: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        @JavascriptInterface
        fun printHtmlToPdf(htmlContent: String, jobName: String) {
            activity.runOnUiThread {
                val printWebView = WebView(activity)
                printWebView.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as PrintManager
                        val adapter = printWebView.createPrintDocumentAdapter(jobName)
                        val attrs = PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build()
                        printManager.print(jobName, adapter, attrs)
                    }
                }
                printWebView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
            }
        }
        @JavascriptInterface
        fun httpRequest(urlStr: String, method: String, body: String?): String {
            return try {
                var conn = java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection
                conn.requestMethod = method
                conn.instanceFollowRedirects = (method == "GET")
                conn.connectTimeout = 20000
                conn.readTimeout = 20000
                if (method == "POST" && body != null) {
                    conn.doOutput = true
                    conn.setRequestProperty("Content-Type", "text/plain; charset=UTF-8")
                    conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                }
                var code = conn.responseCode
                if (code in 301..303) {
                    val loc = conn.getHeaderField("Location")
                    if (!loc.isNullOrEmpty()) {
                        conn.disconnect()
                        conn = java.net.URL(loc).openConnection() as java.net.HttpURLConnection
                        conn.requestMethod = "GET"
                        conn.instanceFollowRedirects = true
                        conn.connectTimeout = 20000
                        conn.readTimeout = 20000
                        code = conn.responseCode
                    }
                }
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                conn.disconnect()
                text
            } catch (e: Exception) {
                "{\"status\":\"error\",\"message\":\"${e.message?.replace("\"", "'") ?: "Network error"}\"}"
            }
        }
    }
}
