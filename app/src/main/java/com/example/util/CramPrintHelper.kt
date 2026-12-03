package com.example.util

import android.content.Context
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintManager
import android.text.TextUtils
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.model.Lesson

/**
 * Safely renders a lesson's Night-Exam Cram Sheet ("جزوه شب آزمون") into an offline HTML document
 * and hands it to Android PrintManager for PDF export or printing.
 *
 * Security hardening:
 * - javaScriptEnabled = false
 * - allowFileAccess = false
 * - allowContentAccess = false
 * - All dynamic text is HTML-encoded via TextUtils.htmlEncode()
 * - WebView is explicitly destroyed once the print adapter finishes
 */
object CramPrintHelper {

    fun printNightExamSheet(context: Context, lesson: Lesson) {
        val html = buildPrintableHtml(lesson)
        val webView = WebView(context).apply {
            settings.javaScriptEnabled = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            @Suppress("DEPRECATION")
            settings.allowFileAccessFromFileURLs = false
            @Suppress("DEPRECATION")
            settings.allowUniversalAccessFromFileURLs = false
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager == null) {
                    view.destroy()
                    return
                }
                val jobName = "ParsiBan_${lesson.numberLabel}"
                val delegate = view.createPrintDocumentAdapter(jobName)
                val safeAdapter = object : PrintDocumentAdapter() {
                    override fun onStart() = delegate.onStart()

                    override fun onLayout(
                        oldAttributes: PrintAttributes?,
                        newAttributes: PrintAttributes,
                        cancellationSignal: CancellationSignal?,
                        callback: LayoutResultCallback,
                        extras: Bundle?
                    ) = delegate.onLayout(oldAttributes, newAttributes, cancellationSignal, callback, extras)

                    override fun onWrite(
                        pages: Array<out PageRange>?,
                        destination: ParcelFileDescriptor?,
                        cancellationSignal: CancellationSignal?,
                        callback: WriteResultCallback
                    ) = delegate.onWrite(pages, destination, cancellationSignal, callback)

                    override fun onFinish() {
                        try {
                            delegate.onFinish()
                        } finally {
                            view.destroy()
                        }
                    }
                }
                printManager.print(
                    jobName,
                    safeAdapter,
                    PrintAttributes.Builder().build()
                )
            }
        }

        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun enc(s: String): String = TextUtils.htmlEncode(s)

    private fun buildPrintableHtml(lesson: Lesson): String {
        val sheet = lesson.nightExamSheet
        return buildString {
            append("<!DOCTYPE html><html dir='rtl' lang='fa'><head><meta charset='UTF-8'>")
            append("<style>body{font-family:sans-serif;padding:24px;color:#231710;line-height:1.7;}")
            append("h1{color:#5D3A24;border-bottom:2px solid #C87D4B;padding-bottom:8px;}")
            append("h2{color:#7B341E;margin-top:18px;} .trap{background:#FDECEC;padding:10px;border-radius:8px;}</style>")
            append("</head><body>")
            append("<h1>جزوه شب آزمون پارسی‌بان — ${enc(lesson.numberLabel)}: ${enc(lesson.title)}</h1>")
            append("<p><strong>منبع:</strong> ${enc(lesson.sourceBook)} | <strong>پدیدآورنده:</strong> ${enc(lesson.authorName)}</p>")
            append("<h2>خلاصه مفهومی</h2><p>${enc(sheet.conceptualSummary)}</p>")
            append("<h2>نکات قلمرو زبانی</h2><ul>")
            sheet.keyZabaniPoints.forEach { append("<li>${enc(it)}</li>") }
            append("</ul><h2>نکات قلمرو ادبی</h2><ul>")
            sheet.keyAdabiPoints.forEach { append("<li>${enc(it)}</li>") }
            append("</ul><h2>نکات قلمرو فکری</h2><ul>")
            sheet.keyFekriPoints.forEach { append("<li>${enc(it)}</li>") }
            append("</ul><div class='trap'><h2>دام‌های تستی</h2><ul>")
            sheet.examTraps.forEach { append("<li>${enc(it)}</li>") }
            append("</ul></div></body></html>")
        }
    }
}
