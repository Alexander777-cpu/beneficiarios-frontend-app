package pe.upeu.beneficiarios.platform

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import androidx.core.content.FileProvider
import pe.upeu.beneficiarios.domain.model.BeneficiarioCertificado
import pe.upeu.beneficiarios.domain.repository.CompartidorCertificado
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Calendar

class CompartidorCertificadoAndroid(private val context: Context) : CompartidorCertificado {

    override fun compartirCertificado(certificado: BeneficiarioCertificado) {
        val pdfFile = generarPdfCertificado(certificado) ?: return

        // GUARDAR COPIA EN DESCARGAS
        guardarEnDescargas(pdfFile)

        // ABRIR DIÁLOGO NATIVO DE IMPRESIÓN O FALLBACK
        imprimirOFallback(pdfFile, certificado)
    }

    private fun generarPdfCertificado(certificado: BeneficiarioCertificado): File? {
        return try {
            val resId = context.resources.getIdentifier("plantilla_certificado", "raw", context.packageName)
            if (resId == 0) {
                return generarPdfVacio(certificado)
            }

            val tempTemplateFile = File(context.cacheDir, "plantilla_temp.pdf")
            context.resources.openRawResource(resId).use { input ->
                FileOutputStream(tempTemplateFile).use { output ->
                    input.copyTo(output)
                }
            }

            val pfd = ParcelFileDescriptor.open(tempTemplateFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val pdfRenderer = PdfRenderer(pfd)
            val page = pdfRenderer.openPage(0)

            val bgBitmap = Bitmap.createBitmap(1754, 1240, Bitmap.Config.ARGB_8888)
            page.render(bgBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
            page.close()
            pdfRenderer.close()
            pfd.close()

            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(1754, 1240, 1).create()
            val newPage = pdfDocument.startPage(pageInfo)
            val canvas = newPage.canvas

            // FONDO PLANTILLA
            canvas.drawBitmap(bgBitmap, 0f, 0f, null)

            val centroX = 1754 / 2f

            // 1. NOMBRE COMPLETO (#003B71, Serif Bold, 52f, y = 492f CENTRADO SOBRE LA LÍNEA)
            val paintNombre = Paint().apply {
                color = Color.parseColor("#003B71")
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 52f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            val nombreCompleto = "${certificado.nombres} ${certificado.apellidoPaterno} ${certificado.apellidoMaterno}".uppercase()
            canvas.drawText(nombreCompleto, centroX, 492f, paintNombre)

            // 2. TALLER (#1A1C1E, Sans Serif, 24f, y = 885f)
            val paintTexto = Paint().apply {
                color = Color.parseColor("#1A1C1E")
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 24f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            val textoTaller = "Por su participación y aprobación en el Taller: ${certificado.tallerNombre ?: "Asignado"}"
            canvas.drawText(textoTaller, centroX, 885f, paintTexto)

            // 3. PROYECTO, FACULTAD Y ASISTENCIAS (#1A1C1E, 24f, y = 925f)
            val textoDetalles = "Proyecto: ${certificado.proyectoNombre ?: "UPeU"} | ${certificado.facultadNombre ?: "Facultad"} | Asistencias: ${certificado.totalAsistencias}"
            canvas.drawText(textoDetalles, centroX, 925f, paintTexto)

            // 4. FECHA ACTUAL EN ESPAÑOL (Color.DKGRAY, 22f, y = 965f)
            val paintFecha = Paint().apply {
                color = Color.DKGRAY
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 22f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            val fechaTexto = "Juliaca, ${obtenerFechaActualEspanol()}"
            canvas.drawText(fechaTexto, centroX, 965f, paintFecha)

            pdfDocument.finishPage(newPage)

            val cacheDir = File(context.cacheDir, "certificados").apply { mkdirs() }
            val nombreLimpio = certificado.nombres.replace(" ", "_")
            val pdfFileInCache = File(cacheDir, "Certificado_${nombreLimpio}_${certificado.id}.pdf")

            FileOutputStream(pdfFileInCache).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()
            pdfFileInCache
        } catch (e: Exception) {
            e.printStackTrace()
            generarPdfVacio(certificado)
        }
    }

    private fun generarPdfVacio(certificado: BeneficiarioCertificado): File? {
        return try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(1754, 1240, 1).create()
            val newPage = pdfDocument.startPage(pageInfo)
            val canvas = newPage.canvas

            canvas.drawColor(Color.WHITE)

            val paintTitulo = Paint().apply {
                color = Color.parseColor("#003B71")
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 50f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText("UNIVERSIDAD PERUANA UNIÓN", 1754 / 2f, 200f, paintTitulo)
            canvas.drawText("CONSTANCIA DE PARTICIPACIÓN", 1754 / 2f, 280f, paintTitulo)

            val paintNombre = Paint().apply {
                color = Color.parseColor("#003B71")
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 52f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            val nombreCompleto = "${certificado.nombres} ${certificado.apellidoPaterno} ${certificado.apellidoMaterno}".uppercase()
            canvas.drawText(nombreCompleto, 1754 / 2f, 492f, paintNombre)

            val paintTexto = Paint().apply {
                color = Color.parseColor("#1A1C1E")
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 24f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText("Taller: ${certificado.tallerNombre ?: "Asignado"}", 1754 / 2f, 885f, paintTexto)
            canvas.drawText("Proyecto: ${certificado.proyectoNombre ?: "UPeU"} | Asistencias: ${certificado.totalAsistencias}", 1754 / 2f, 925f, paintTexto)

            pdfDocument.finishPage(newPage)

            val cacheDir = File(context.cacheDir, "certificados").apply { mkdirs() }
            val pdfFileInCache = File(cacheDir, "Certificado_${certificado.id}.pdf")
            FileOutputStream(pdfFileInCache).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()
            pdfFileInCache
        } catch (e: Exception) {
            null
        }
    }

    private fun guardarEnDescargas(file: File) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Certificados_UPeU")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                uri?.let { destUri ->
                    context.contentResolver.openOutputStream(destUri)?.use { out ->
                        file.inputStream().copyTo(out)
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Certificados_UPeU").apply { mkdirs() }
                val destFile = File(downloadsDir, file.name)
                file.copyTo(destFile, overwrite = true)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun imprimirOFallback(file: File, certificado: BeneficiarioCertificado) {
        val activity = AndroidActivityHolder.current
        if (activity != null) {
            try {
                val printManager = activity.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val jobName = "Certificado_${certificado.nombres}"
                printManager.print(
                    jobName,
                    PdfPrintDocumentAdapter(file),
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
                        .build()
                )
                return
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // FALLBACK A COMPARTIR MEDIANTE FILEPROVIDER INTENT
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir Certificado UPeU").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun obtenerFechaActualEspanol(): String {
        val calendar = Calendar.getInstance()
        val dia = calendar.get(Calendar.DAY_OF_MONTH)
        val mesNum = calendar.get(Calendar.MONTH)
        val anio = calendar.get(Calendar.YEAR)
        val meses = arrayOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")
        val mesNombre = meses.getOrElse(mesNum) { "noviembre" }
        return "$dia de $mesNombre de $anio"
    }
}

class PdfPrintDocumentAdapter(private val file: File) : PrintDocumentAdapter() {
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
        val info = PrintDocumentInfo.Builder(file.name)
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(1)
            .build()
        callback?.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback?
    ) {
        try {
            FileInputStream(file).use { input ->
                FileOutputStream(destination?.fileDescriptor).use { output ->
                    input.copyTo(output)
                }
            }
            callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
            callback?.onWriteFailed(e.message)
        }
    }
}
