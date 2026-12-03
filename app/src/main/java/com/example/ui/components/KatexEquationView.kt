package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.NexonBlackSurfaceVariant
import com.example.ui.theme.NexonCyanBlue
import com.example.ui.theme.NexonInkWhite
import com.example.ui.theme.NexonOutlineBlue
import org.json.JSONObject

private const val KATEX_BASE_URL = "file:///android_asset/katex/"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun KatexEquationView(
    latex: String,
    modifier: Modifier = Modifier
) {
    val cleanLatex = remember(latex) {
        latex.trim()
            .removePrefix("$$").removeSuffix("$$")
            .removePrefix("\\[").removeSuffix("\\]")
            .trim()
    }
    val readableFallback = remember(cleanLatex) { latexToReadableUnicode(cleanLatex) }
    val isInPreview = LocalInspectionMode.current

    var renderedHeightDp by remember { mutableFloatStateOf(48f) }
    var isKatexReady by remember { mutableStateOf(false) }
    var webViewFailed by remember { mutableStateOf(false) }
    var pageLoaded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NexonBlackSurfaceVariant,
        border = BorderStroke(1.dp, NexonOutlineBlue.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .semantics {
                contentDescription = "Formula: $readableFallback"
            }
    ) {
        if (isInPreview || webViewFailed) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = readableFallback,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
                    color = NexonInkWhite
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        try {
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.WRAP_CONTENT
                                )
                                setBackgroundColor(AndroidColor.TRANSPARENT)
                                isVerticalScrollBarEnabled = false
                                isHorizontalScrollBarEnabled = true
                                overScrollMode = WebView.OVER_SCROLL_NEVER

                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = false
                                    allowFileAccess = true
                                    allowContentAccess = false
                                    builtInZoomControls = false
                                    displayZoomControls = false
                                    loadWithOverviewMode = false
                                    useWideViewPort = false
                                    cacheMode = WebSettings.LOAD_NO_CACHE
                                }

                                addJavascriptInterface(
                                    object {
                                        @JavascriptInterface
                                        fun onContentMeasured(heightCssPx: Float) {
                                            if (heightCssPx > 8f && heightCssPx.isFinite()) {
                                                post {
                                                    renderedHeightDp = heightCssPx.coerceIn(40f, 440f)
                                                    isKatexReady = true
                                                }
                                            }
                                        }
                                    },
                                    "AndroidMathBridge"
                                )

                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        pageLoaded = true
                                        val currentTex = (view?.tag as? String) ?: cleanLatex
                                        view?.evaluateJavascript(
                                            "window.renderNexonLatex && window.renderNexonLatex(${JSONObject.quote(currentTex)});",
                                            null
                                        )
                                    }
                                }

                                tag = cleanLatex
                                loadDataWithBaseURL(
                                    KATEX_BASE_URL,
                                    buildKatexHtml(cleanLatex),
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        } catch (_: Throwable) {
                            webViewFailed = true
                            WebView(ctx)
                        }
                    },
                    update = { webView ->
                        val previousTex = webView.tag as? String
                        if (previousTex != cleanLatex) {
                            webView.tag = cleanLatex
                            if (pageLoaded) {
                                webView.evaluateJavascript(
                                    "window.renderNexonLatex && window.renderNexonLatex(${JSONObject.quote(cleanLatex)});",
                                    null
                                )
                            }
                        }
                    },
                    onRelease = { webView ->
                        runCatching {
                            webView.stopLoading()
                            webView.removeJavascriptInterface("AndroidMathBridge")
                            webView.destroy()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(renderedHeightDp.dp)
                        .alpha(if (isKatexReady) 1f else 0f)
                )

                if (!isKatexReady) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = readableFallback,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp
                            ),
                            color = NexonCyanBlue
                        )
                    }
                }
            }
        }
    }
}

private fun buildKatexHtml(initialLatex: String): String {
    val quotedInitial = JSONObject.quote(initialLatex)
    return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <link rel="stylesheet" href="katex.min.css" />
            <script src="katex.min.js"></script>
            <script src="mhchem.min.js"></script>
            <style>
                html, body {
                    margin: 0;
                    padding: 0;
                    background: transparent;
                    color: #F2F7FF;
                    font-family: sans-serif;
                    overflow: hidden;
                }
                #math-scroll {
                    width: 100%;
                    box-sizing: border-box;
                    overflow-x: auto;
                    overflow-y: hidden;
                    -webkit-overflow-scrolling: touch;
                    padding: 10px 14px;
                    display: flex;
                    justify-content: center;
                    align-items: center;
                }
                #math-root {
                    display: inline-block;
                    min-width: min-content;
                    text-align: center;
                }
                .katex {
                    font-size: 1.15em;
                    color: #F2F7FF;
                    line-height: 1.35;
                }
                .katex-display {
                    margin: 0.15em 0 !important;
                }
                .katex .mord.accent, .katex .mfrac .frac-line {
                    border-color: #38BDF8;
                }
            </style>
        </head>
        <body>
            <div id="math-scroll">
                <div id="math-root"></div>
            </div>
            <script>
                function notifyHeight() {
                    var scrollEl = document.getElementById('math-scroll');
                    if (!scrollEl || !window.AndroidMathBridge) return;
                    var h = Math.ceil(scrollEl.getBoundingClientRect().height);
                    if (h > 8) {
                        window.AndroidMathBridge.onContentMeasured(h + 2);
                    }
                }

                window.renderNexonLatex = function(tex) {
                    var target = document.getElementById('math-root');
                    if (!target) return;
                    if (window.katex) {
                        try {
                            window.katex.render(tex, target, {
                                displayMode: true,
                                throwOnError: false,
                                strict: false,
                                trust: false
                            });
                        } catch (e) {
                            target.textContent = tex;
                        }
                    } else {
                        target.textContent = tex;
                    }
                    // Adjust alignment left if wider than container so scrolling starts cleanly
                    var scrollEl = document.getElementById('math-scroll');
                    if (scrollEl) {
                        scrollEl.style.justifyContent =
                            target.scrollWidth > scrollEl.clientWidth - 4 ? 'flex-start' : 'center';
                    }
                    requestAnimationFrame(notifyHeight);
                    setTimeout(notifyHeight, 80);
                    if (document.fonts && document.fonts.ready) {
                        document.fonts.ready.then(notifyHeight);
                    }
                };

                if (window.ResizeObserver) {
                    var ro = new ResizeObserver(function() { notifyHeight(); });
                    var root = document.getElementById('math-scroll');
                    if (root) ro.observe(root);
                }

                window.renderNexonLatex($quotedInitial);
            </script>
        </body>
        </html>
    """.trimIndent()
}
