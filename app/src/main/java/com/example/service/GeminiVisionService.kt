package com.example.service

import android.graphics.Bitmap
import android.util.Base64
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

object GeminiVisionService {
    private const val API_KEY = BuildConfig.GEMINI_API_KEY
    private const val URL_STRING = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="

    fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    suspend fun verifyPaymentScreenshot(bitmap: Bitmap): Boolean = withContext(Dispatchers.IO) {
        val base64Image = bitmapToBase64(bitmap)
        val prompt = "You are a payment verification assistant. Look at this screenshot. Is it a valid payment receipt, does it show a successful transaction of exactly ₹49? Answer with only 'TRUE' if all conditions are met, otherwise answer 'FALSE'."

        val jsonRequest = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                        put(JSONObject().apply {
                            put("inlineData", JSONObject().apply {
                                put("mimeType", "image/jpeg")
                                put("data", base64Image)
                            })
                        })
                    })
                })
            })
            // optional: system instruction and configs can be added here
        }

        try {
            val url = URL("\$URL_STRING\$API_KEY")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true

            connection.outputStream.use { os ->
                val input = jsonRequest.toString().toByteArray(Charsets.UTF_8)
                os.write(input, 0, input.size)
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val inputStream: InputStream = connection.inputStream
                val responseString = inputStream.bufferedReader().use { it.readText() }
                
                val responseJson = JSONObject(responseString)
                val textResponse = responseJson
                    .optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text", "") ?: ""

                textResponse.trim().equals("TRUE", ignoreCase = true)
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
