package com.rog.creatorbot

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GeneratedPromo(val hook: String, val scriptLines: List<String>, val englishVoice: String, val hindiVoice: String, val caption: String, val groupPost: String, val source: String)

object AiScriptEngine {
    fun generate(apiKey: String, topicIdx: Int, customLink: String, addTags: Boolean): GeneratedPromo {
        val link = customLink.ifBlank { "vk4555.github.io/ProfileLens" }
        val tags = if (addTags) "\n\nComment 'ROG' for direct download link\n#PUBGMobile #BGMI #FreeFire #120FPS #ROGHUB #MobileGaming #NoLag #FPSBoost" else "\n\nComment 'ROG' for direct link: $link"
        val topics = listOf("ROG HUB 120Hz FPS Lock & Zero Lag", "ROG HUB 40C Auto Thermal Guard", "ROG HUB VIP PRO Esports Offer", "ROG HUB v5.1.1 Free 30-Min VIP Trial")
        val topic = topics.getOrElse(topicIdx) { topics[0] }
        var failTag = "GLOBAL STUDIO"
        val k = apiKey.trim()
        if (k.isNotBlank()) {
            try {
                val prompt = "Write a viral 15s Instagram Reel package in Global English for Android gaming app ROG HUB (link: $link). Topic: $topic. Return STRICT JSON only with keys: hook (max 7 words uppercase), lines (array of 4 short uppercase English subtitle lines max 6 words each), en_voice (2 short English spoken sentences), hi_voice (2 short Hindi/Hinglish spoken sentences), caption (English Reels caption), group_post (English community promo with $link)."
                val content = JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                val body = JSONObject().put("contents", JSONArray().put(content)).toString()
                val endpoint = if (k.startsWith("AQ.")) {
                    "https://aiplatform.googleapis.com/v1/publishers/google/models/gemini-2.5-flash:generateContent?key=$k"
                } else {
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$k"
                }
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 15000
                    readTimeout = 20000
                    doOutput = true
                }
                conn.outputStream.use { it.write(body.toByteArray()) }
                val code = conn.responseCode
                if (code !in 200..299) {
                    failTag = "API ERR $code"
                    throw RuntimeException("HTTP $code")
                }
                val raw = conn.inputStream.bufferedReader().readText()
                val text = JSONObject(raw).getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
                    .replace("```json", "").replace("```", "").trim()
                val j = JSONObject(text)
                val arr = j.getJSONArray("lines")
                val lines = (0 until arr.length()).map { arr.getString(it) }
                return GeneratedPromo(
                    j.getString("hook"),
                    lines.ifEmpty { listOf("120HZ MONSTER ENGINE ON", "ZERO LAG GAMING") },
                    j.optString("en_voice", j.getString("hook")),
                    j.optString("hi_voice", "Ab 4GB aur 6GB RAM phone mein bhi chalao 120 FPS zero lag gaming!"),
                    j.getString("caption") + tags,
                    j.getString("group_post"),
                    "GEMINI AI"
                )
            } catch (_: Exception) { }
        }
        return when (topicIdx) {
            1 -> GeneratedPromo("PHONE OVERHEATING IN RANKED?", listOf("42C HEAT = MASSIVE FPS DROP", "40C SMART THERMAL GUARD ON", "AUTO REFRESH + PING STABILIZER", "GET IT: $link"), "Phone overheating and dropping frames mid-fight? Activate ROG HUB 40 degree Thermal Guard for stable 120 FPS gameplay. Link in bio!", "Gaming karte waqt phone garam hoke lag karta hai? Abhi on karo ROG HUB ka 40 degree Thermal Guard aur pao stable FPS. Link bio mein hai!", "Phone overheating during intense matches? Activate ROG HUB's 40C Smart Thermal Guard + Monster Engine for stable frame rates!$tags", "ROG HUB v5.1.1 - ANTI-HEAT & 120Hz BOOSTER\n- 40C Smart Auto Thermal Guard\n- Real-Time FPS, Temp & Ping HUD\n- Free 30-Min VIP PRO Trial\n\nDownload Now:\n$link", failTag)
            2 -> GeneratedPromo("UNLOCK PRO ESPORTS PERFORMANCE!", listOf("120HZ LOCK + MONSTER ENGINE", "CUSTOM PRO CROSSHAIR OVERLAY", "AUTO CALL & NOTIF BLOCKER", "LINK: $link"), "Turn any Android phone into an esports beast with 120Hz Lock, Pro Crosshair, and zero notification lag. Try the free 30-minute VIP trial today!", "Apne normal Android phone ko banao Pro Gaming Beast! 120Hz lock, custom crosshair aur zero call disturbance. Aaj hi free 30 minute VIP trial try karo!", "Upgrade your mobile gaming setup with 120Hz Refresh Lock, Custom Crosshair Overlay, and Zero Interruptions!$tags", "ROG HUB VIP PRO - LIMITED LAUNCH OFFER\n- Monster Engine + 120Hz Refresh Lock\n- Custom Pro Crosshair Overlay\n- Zero Lag + Auto Call/Notification Blocker\n\nDownload:\n$link", failTag)
            else -> GeneratedPromo("40 FPS TO 120 FPS INSTANT BOOST!", listOf("ZERO LAG ON 4GB & 6GB RAM", "MONSTER ENGINE ACTIVATED", "LIVE FPS + PING + TEMP HUD", "LINK: $link"), "Tired of lag on 4GB or 6GB RAM phones? Switch on ROG HUB Monster Engine for ultra-smooth 120Hz response and live FPS monitoring. Link in bio!", "4GB aur 6GB RAM phone mein lag se pareshan ho? ROG HUB ka Monster Engine on karo aur pao ultra-smooth 120Hz gaming aur live FPS meter. Link bio mein hai!", "Smooth 120Hz UI response and Zero Lag gameplay even on 4GB & 6GB RAM devices!$tags", "ROG HUB v5.1.1 - GLOBAL GAMING BOOSTER\n- Monster Performance Engine\n- Live Floating FPS, Temp & Ping Meter\n- Free 30-Min VIP PRO Trial\n\nDownload Now:\n$link", failTag)
        }
    }
}
