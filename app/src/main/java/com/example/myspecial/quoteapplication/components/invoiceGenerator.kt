package com.example.myspecial.quoteapplication.components

import android.graphics.pdf.PdfDocument
import android.graphics.Paint
import android.graphics.Canvas
import java.io.FileOutputStream
import com.example.myspecial.quoteapplication.RoomDatabase.CartEntity
import android.graphics.Typeface
import java.util.Date
import java.util.Locale

fun generateInvoicePdf(
    cartList: List<CartEntity>,
    totalQuantity: Int,
    totalPrice: Double,
    outputPath: String,
    name: String, // Add name parameter
    billedDate: String // Add billed date parameter
) {
    val pdfDocument = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 2).create()
    val page = pdfDocument.startPage(pageInfo)

    val canvas: Canvas = page.canvas
    val paint = Paint()
    val titlePaint = Paint().apply {
        textSize = 24f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val headerPaint = Paint().apply {
        textSize = 16f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val contentPaint = Paint().apply {
        textSize = 14f
    }

    val pageWidth = 595f
    val pageHeight = 842f
    val margin = 40f
    val lineHeight = 20f
    val columnWidths = floatArrayOf(80f, 235f, 80f, 100f) // Adjust column widths as needed

    val formattedDate = java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

    var yPos = margin

    // Invoice Title
    canvas.drawText("Invoice", pageWidth / 2f, yPos, titlePaint.apply { textAlign = Paint.Align.CENTER })
    yPos += 30f

    // Name and Billed Date
    canvas.drawText("Name: $name", margin, yPos, contentPaint)
    yPos += lineHeight
    canvas.drawText("Billed Date: $billedDate", margin, yPos, contentPaint)
    yPos += 30f

    // Table Header
    var xStart = margin
    listOf("Product ID", "Item", "Quantity", "Total").forEach { header ->
        canvas.drawText(header, xStart, yPos, headerPaint)
        xStart += columnWidths[listOf("Product ID", "Item", "Quantity", "Total").indexOf(header)]
    }
    yPos += 20f

    // Items
    cartList.groupBy { it.productId }.forEach { (productId, items) ->
        val item = items.first()
        val quantity = items.size
        val totalItemPrice = (item.price ?: 0.0) * quantity

        xStart = margin
        listOf(productId.toString(), item.name!!, quantity.toString(), "$${"%.2f".format(totalItemPrice)}").forEachIndexed { index, text ->
            canvas.drawText(text, xStart, yPos, contentPaint)
            xStart += columnWidths[index]
        }
        yPos += lineHeight
    }

    yPos += 20f

    // Totals
    canvas.drawText("Total Quantity: $totalQuantity", margin, yPos, headerPaint)
    canvas.drawText("Total: $${"%.2f".format(totalPrice)}", pageWidth - margin, yPos, headerPaint.apply { textAlign = Paint.Align.RIGHT })

    // GST (Example - customize GST calculation as needed)
    val gstPercentage = 0.18 // 18% GST (replace with your actual GST rate)
    val gstAmount = totalPrice * gstPercentage
    val totalAfterTax = totalPrice + gstAmount

    yPos += lineHeight
    canvas.drawText("Total (After GST ${gstPercentage * 100}%): $${"%.2f".format(totalAfterTax)}", pageWidth - margin, yPos, headerPaint.apply { textAlign = Paint.Align.RIGHT })


    pdfDocument.finishPage(page)

    try {
        pdfDocument.writeTo(FileOutputStream(outputPath))
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        pdfDocument.close()
    }
}

