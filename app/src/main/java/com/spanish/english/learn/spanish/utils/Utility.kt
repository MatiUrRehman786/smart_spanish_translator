package com.spanish.english.learn.spanish.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.DialogFragment
import com.spanish.english.learn.spanish.BuildConfig
import com.spanish.english.learn.spanish.extMethod.ShowToastMessage
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.apply
import kotlin.text.isEmpty
import kotlin.text.isNotEmpty
import kotlin.text.split

object Utility {

     fun Context.prefs(): SharedPreferences = getSharedPreferences("LANGUAGE_TRANSLATOR_PREF", Context.MODE_PRIVATE)

     fun pasteTextFromClipboard(context : Context,editText: EditText) {
          val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
          if (clipboard.hasPrimaryClip()) {
               val clip: ClipData? = clipboard.primaryClip
               if (clip != null && clip.itemCount > 0) {
                    val pasteData: CharSequence = clip.getItemAt(0).coerceToText(context)
                    if (pasteData.isNotEmpty()){
                         editText.setText(pasteData)
                    }else{
                         context.ShowToastMessage("You have not copied any text")
                    }
               }else{
                    context.ShowToastMessage("You have not copied any text")
               }

          }else{
               context.ShowToastMessage("You have not copied any text")
          }
     }

     fun copyTextFromTextView(context: Context, textView: String) {
          val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
          val clip = ClipData.newPlainText("Copied Text", textView)
          clipboard.setPrimaryClip(clip)
          context.ShowToastMessage("Text copied to clipboard")
     }
     fun copyTextFromTextView(context: Context, textView: TextView) {
          val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
          val clip = ClipData.newPlainText("Copied Text", textView.text.toString()) // Getting the actual text from the TextView
          clipboard.setPrimaryClip(clip)
          context.ShowToastMessage("Text copied to clipboard")
     }


     fun shareTextFromTextView(context : Activity, text: String) {
           val shareIntent = Intent().apply {
               action = Intent.ACTION_SEND
               putExtra(Intent.EXTRA_TEXT, text)
               type = "text/plain"
          }
          context.startActivity(Intent.createChooser(shareIntent, "Share text via"))
     }



     fun saveTextAsPdf(context: Context, resultText: String, fileName: String, subDirectory: String) {
          val pdfDocument = PdfDocument()
          val paint = Paint().apply {
               textSize = 12f
          }

          // A4 page size in points (width: 595, height: 842)
          val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
          val page = pdfDocument.startPage(pageInfo)
          val canvas: Canvas = page.canvas

          // Split the text into lines
          val textLines = resultText.split("\n")
          val maxTextWidth = pageInfo.pageWidth - 20f // Padding of 10 on each side
          var yPosition = 50f

          for (line in textLines) {
               // Check if the text line exceeds the page width, and split it if necessary
               val words = line.split(" ")
               var currentLine = ""
               for (word in words) {
                    val possibleLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                    if (paint.measureText(possibleLine) > maxTextWidth) {
                         // Draw the current line and start a new one
                         canvas.drawText(currentLine, 10f, yPosition, paint)
                         currentLine = word
                         yPosition += paint.descent() - paint.ascent() + 10f // Line spacing
                    } else {
                         currentLine = possibleLine
                    }
               }
               // Draw the last line of the paragraph
               canvas.drawText(currentLine, 10f, yPosition, paint)
               yPosition += paint.descent() - paint.ascent() + 20f // Paragraph spacing
          }

          pdfDocument.finishPage(page)

          // Define the main documents directory
          val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)

          // Define the main FrenchTranslator directory
          val frenchTranslatorDir = File(documentsDir, "FrenchTranslator")

          // Create the FrenchTranslator directory if it does not exist
          if (!frenchTranslatorDir.exists()) {
               frenchTranslatorDir.mkdirs()
          }

          // Define the subdirectory inside FrenchTranslator
          val subDir = File(frenchTranslatorDir, subDirectory)

          // Create the subdirectory if it does not exist
          if (!subDir.exists()) {
               subDir.mkdirs()
          }

          // Define the PDF file in the subdirectory
          val pdfFile = File(subDir, "$fileName.pdf")

          try {
               pdfDocument.writeTo(FileOutputStream(pdfFile))
               Log.d("DEV TAG", "PDF saved to ${pdfFile.absolutePath}")
               context.ShowToastMessage("File saved successfully")
          } catch (e: IOException) {
               Log.e("DEV TAG", "Error saving PDF: ${e.message}", e)
               context.ShowToastMessage("Failed to save file")
          } finally {
               pdfDocument.close()
          }
     }

      fun hideKeyboard(view: View) {
          val imm = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
          imm.hideSoftInputFromWindow(view.windowToken, 0)
     }

      fun rateUsNow(context : Context,star : Int,dialog:DialogFragment) {
          try {

               if (star > 3) {

                    val uri: Uri = Uri.parse("market://details?id=${BuildConfig.APPLICATION_ID}")

                    val goToMarket = Intent(Intent.ACTION_VIEW, uri)

                    goToMarket.addFlags(
                         Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_NEW_DOCUMENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK
                    )
                    try {

                         context.startActivity(goToMarket)
                         dialog.dismiss()

                    } catch (e: ActivityNotFoundException) {

                         context.startActivity(
                              Intent(
                                   Intent.ACTION_VIEW,
                                   Uri.parse("http://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}")
                              )
                         )
                         dialog.dismiss()

                    }

               } else {

                    Log.d("rateValue", "Thanks for the feedback ")
                    Toast.makeText(context,"Thanks for the feedback", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()

               }
          }catch (_: Exception){

          }
     }

     fun openPDFFile(context: Context, fileName: String, subDirectory: String) {
          val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
               "FrenchTranslator/$subDirectory/$fileName")
          if (file.exists()) {
               val pdfUri: Uri = FileProvider.getUriForFile(
                    context,
                    "${BuildConfig.APPLICATION_ID}.provider",
                    file
               )

               val intent = Intent(Intent.ACTION_VIEW)
               intent.setDataAndType(pdfUri, "application/pdf")
               intent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
               if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
               } else {
                    context.ShowToastMessage("Unable to open a file")
               }
          } else {
               context.ShowToastMessage("Unable to open a file")
          }
     }

}