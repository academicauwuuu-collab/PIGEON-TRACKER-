package com.example.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.local.entity.PigeonEntity
import com.example.data.preferences.LoftProfile
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfAndReportHelper {

    fun generateTextReportPdf(
        context: Context,
        fileName: String,
        title: String,
        loftProfile: LoftProfile,
        lines: List<String>
    ): File {
        val dir = File(context.filesDir, "reports").apply { mkdirs() }
        val file = File(dir, fileName)

        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f
        val lineHeight = 16f

        val headerPaint = Paint().apply {
            color = Color.rgb(18, 61, 40)
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint().apply {
            color = Color.rgb(77, 107, 91)
            textSize = 10.5f
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(16, 42, 29)
            textSize = 11f
        }
        val linePaint = Paint().apply {
            color = Color.rgb(201, 226, 210)
            strokeWidth = 1.5f
        }

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas: Canvas = page.canvas

        fun drawHeader(c: Canvas) {
            c.drawText(title, margin, 48f, headerPaint)
            val coords = if (loftProfile.hasGps) {
                String.format(Locale.US, "GPS: %.5f, %.5f", loftProfile.homeLat, loftProfile.homeLng)
            } else {
                "GPS: Not Set"
            }
            c.drawText(
                "${loftProfile.loftName} (tmp@${loftProfile.username}) • $coords",
                margin,
                66f,
                subPaint
            )
            val dateStr = SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault()).format(Date())
            c.drawText("Generated $dateStr • Wing Stats (Founder: Francis Campomanes)", margin, 81f, subPaint)
            c.drawLine(margin, 92f, pageWidth - margin, 92f, linePaint)
        }

        drawHeader(canvas)
        var y = 114f

        lines.forEach { rawLine ->
            val wrapped = wrapLine(rawLine, 82)
            wrapped.forEach { wLine ->
                if (y > pageHeight - 44f) {
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    drawHeader(canvas)
                    y = 114f
                }
                canvas.drawText(wLine, margin, y, bodyPaint)
                y += lineHeight
            }
        }

        document.finishPage(page)
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
        return file
    }

    fun buildPedigreeLines(
        subject: PigeonEntity,
        byRing: Map<String, PigeonEntity>,
        generations: Int
    ): List<String> {
        val out = mutableListOf<String>()
        out.add("SUBJECT: ${subject.ringNumber} — ${subject.name.ifBlank { subject.color }}")
        out.add("Sex: ${subject.sex.label} | Color: ${subject.color} | Strain: ${subject.strain.ifBlank { "—" }} | Year: ${subject.hatchYear}")
        if (subject.achievements.isNotBlank()) {
            out.add("Achievements: ${subject.achievements}")
        }
        out.add("")

        fun traverse(ring: String, role: String, depth: Int) {
            if (depth > generations || ring.isBlank()) return
            val bird = byRing[ring.uppercase()]
            val indent = "  ".repeat(depth - 1)
            val desc = if (bird != null) {
                "${bird.ringNumber} (${bird.name.ifBlank { bird.color }}, ${bird.strain.ifBlank { bird.status.label }})"
            } else {
                "$ring (External)"
            }
            out.add("$indent• $role: $desc")
            if (bird != null && depth < generations) {
                traverse(bird.sireRing, "Sire", depth + 1)
                traverse(bird.damRing, "Dam", depth + 1)
            }
        }

        if (generations >= 2) {
            traverse(subject.sireRing, "Sire (Father)", 2)
            traverse(subject.damRing, "Dam (Mother)", 2)
        }
        return out
    }

    fun printPdfFile(context: Context, jobName: String, pdfFile: File) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                val fd = destination?.fileDescriptor
                if (fd == null) {
                    callback?.onWriteFailed("Invalid print destination")
                    return
                }
                runCatching {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(fd).use { output ->
                            input.copyTo(output)
                        }
                    }
                }.onSuccess {
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure {
                    callback?.onWriteFailed(it.localizedMessage)
                }
            }
        }
        printManager.print(jobName, adapter, null)
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    private fun wrapLine(text: String, maxChars: Int): List<String> {
        if (text.length <= maxChars) return listOf(text)
        val result = mutableListOf<String>()
        var remaining = text
        while (remaining.length > maxChars) {
            val splitAt = remaining.lastIndexOf(' ', maxChars).let { if (it <= 0) maxChars else it }
            result.add(remaining.substring(0, splitAt))
            remaining = remaining.substring(splitAt).trimStart()
        }
        if (remaining.isNotEmpty()) result.add(remaining)
        return result
    }
}
