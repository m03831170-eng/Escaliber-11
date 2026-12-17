package com.example.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.model.Certificate
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CertificatePdfGenerator {
    fun generateAndSharePdf(context: Context, cert: Certificate): Result<Unit> {
        return try {
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create() // A4 Landscape
            val page = pdf.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            // Deep midnight background
            val bgPaint = Paint().apply { color = Color.parseColor("#0B1220") }
            canvas.drawRect(0f, 0f, 842f, 595f, bgPaint)

            // Outer cyan frame
            val borderPaint = Paint().apply {
                style = Paint.Style.STROKE
                strokeWidth = 6f
                color = Color.parseColor("#00E5FF")
            }
            canvas.drawRoundRect(RectF(28f, 28f, 814f, 567f), 18f, 18f, borderPaint)

            // Inner emerald border
            val innerBorder = Paint().apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.parseColor("#10B981")
            }
            canvas.drawRoundRect(RectF(42f, 42f, 800f, 553f), 12f, 12f, innerBorder)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#00E5FF")
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#94A3B8")
                textSize = 15f
                textAlign = Paint.Align.CENTER
            }
            val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 36f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val certTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#10B981")
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 13f
                textAlign = Paint.Align.CENTER
            }

            canvas.drawText("CODEFORGE ACADEMY  •  أكاديمية كود فورج", 421f, 105f, titlePaint)
            canvas.drawText("CERTIFICATE OF COMPLETION  |  شهادة إتمام رسمية مجانية", 421f, 140f, subPaint)

            canvas.drawText("This certifies that / تشهد المنصة بأن المتعلّم:", 421f, 200f, subPaint)
            canvas.drawText(cert.recipientName, 421f, 255f, namePaint)

            canvas.drawLine(210f, 276f, 632f, 276f, innerBorder)

            canvas.drawText("has successfully completed / قد أتمّ بنجاح:", 421f, 320f, subPaint)
            canvas.drawText(cert.titleEn, 421f, 360f, certTitlePaint)
            canvas.drawText(cert.titleAr, 421f, 395f, certTitlePaint)

            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(
                cert.issuedAt?.toDate() ?: Date()
            )
            canvas.drawText(
                "Issued: $dateStr   |   Track: ${cert.sectionId.uppercase()}   |   Verify ID: ${cert.verificationCode}",
                421f,
                485f,
                metaPaint
            )
            canvas.drawText(
                "100% Free Bilingual Tech Education — CodeForge Platform",
                421f,
                515f,
                subPaint
            )

            pdf.finishPage(page)

            val dir = File(context.cacheDir, "certificates").apply { mkdirs() }
            val outFile = File(dir, "${cert.certId}.pdf")
            FileOutputStream(outFile).use { stream ->
                pdf.writeTo(stream)
            }
            pdf.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, cert.titleEn)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, cert.titleEn).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
