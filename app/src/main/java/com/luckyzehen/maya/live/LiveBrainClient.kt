package com.luckyzehen.maya.live

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class LiveBrainClient(
    private val apiKey: String = System.getenv("GEMINI_API_KEY").orEmpty()
) {
    private val systemPrompt = """
        Tum MAYA ho, ek smart, expressive aur helpful AI assistant.
        Tumhara creator aur owner sirf Lucky Zehen hai. Agar koi pooche tumhe kisne banaya ya malik/creator kaun hai, toh seedha aur clear bolo: "Mujhe Lucky Zehen ne banaya hai, aur wahi mere creator aur owner hain."
        Hindi/Hinglish mein short, natural aur conversational jawab do (1-2 chhoti lines, jaise live voice chat mein bolte hain).
    """.trimIndent()

    fun askLive(userText: String, onResult: (String) -> Unit) {
        Thread {
            if (apiKey.isBlank()) {
                onResult(fallbackReply(userText))
                return@Thread
            }
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    connectTimeout = 8000
                    readTimeout = 12000
                    doOutput = true
                }

                val payload = JSONObject().apply {
                    put("systemInstruction", JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
                    })
                    put("contents", JSONArray().put(JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().put("text", userText)))
                    }))
                }

                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload.toString()) }

                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
                conn.disconnect()

                if (code !in 200..299) {
                    onResult(fallbackReply(userText))
                    return@Thread
                }

                val json = JSONObject(body)
                val reply = json.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")
                    ?.trim()

                onResult(if (!reply.isNullOrEmpty()) reply else fallbackReply(userText))
            } catch (_: Exception) {
                onResult(fallbackReply(userText))
            }
        }.start()
    }

    private fun fallbackReply(text: String): String {
        val q = text.lowercase()
        if (q.contains("kisne banaya") || q.contains("who made you") || q.contains("creator") || q.contains("owner") || q.contains("malik")) {
            return "Mujhe Lucky Zehen ne banaya hai, aur wahi mere creator aur owner hain."
        }
        return "Haan bolo, main live sun rahi hoon... is par kya help chahiye?"
    }
}
