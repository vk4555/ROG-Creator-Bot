package com.rog.creatorbot

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GeneratedPromo(
    val hook: String,
    val scriptLines: List<String>,
    val englishVoice: String,
    val hindiVoice: String,
    val caption: String,
    val groupPost: String,
    val source: String
)

object AiScriptEngine {
    fun generate(apiKey: String, topicIdx: Int): GeneratedPromo {
        val topics = listOf(
            "ROG HUB 120Hz FPS Lock and Zero Lag for PUBG Mobile, BGMI, and Free Fire",
            "ROG HUB 40C Auto Thermal Guard and Anti-Overheat Cooling Boost",
            "ROG HUB VIP PRO Launch Offer for Competitive Mobile Gamers",
            "ROG HUB v5.1.1 Free 30-Minute VIP PRO Trial Update"
        )
        val topic = topics.getOrElse(topicIdx) { topics[0] }
        if (apiKey.isNotBlank()) {
            try {
                val prompt = "Write a viral 15-second Instagram Reel package in Global English for Android gaming app ROG HUB (download: vk4555.github.io/ProfileLens) targeting both Indian and international gamers. Topic: $topic. Return STRICT JSON only with keys: hook (max 7 words uppercase English), lines (array of 4 short English video subtitle lines max 6 words each), en_voice (2 short punchy English spoken sentences), hi_voice (2 short punchy spoken sentences in natural Hindi/Hinglish for Indian gamers), caption (Global English Reels caption with CTA 'Comment ROG for link' and 8 global+Indian gaming hashtags), group_post (English gaming community promo with https://vk4555.github.io/ProfileLens/)."
                val body = JSONObject().put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt))))).toString()
                val conn = (URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${apiKey.trim()}").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 15000
                    readTimeout = 20000
                    doOutput = true
                }
                conn.outputStream.use { it.write(body.toByteArray()) }
                val raw = conn.inputStream.bufferedReader().readText()
                val text = JSONObject(raw).getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
                    .replace("```json", "").replace("```", "").trim()
                val j = JSONObject(text)
                val arr = j.getJSONArray("lines")
                val lines = (0 until arr.length()).map { arr.getString(it) }
                return GeneratedPromo(
                    j.getString("hook"),
                    lines.ifEmpty { listOf("120HZ MONSTER ENGINE ON", "ZERO LAG MOBILE GAMING") },
                    j.optString("en_voice", j.getString("hook")),
                    j.optString("hi_voice", "Ab 4GB aur 6GB RAM phone mein bhi chalao 120 FPS zero lag gaming!"),
                    j.getString("caption"),
                    j.getString("group_post"),
                    "GEMINI AI"
                )
            } catch (_: Exception) { }
        }
        return when (topicIdx) {
            1 -> GeneratedPromo(
                "PHONE OVERHEATING IN RANKED MATCHES?",
                listOf("42C HEAT = MASSIVE FPS DROP", "40C SMART THERMAL GUARD ON", "AUTO REFRESH + PING STABILIZER", "GET IT: vk4555.github.io/ProfileLens"),
                "Phone overheating and dropping frames mid-fight? Activate ROG HUB 40 degree Thermal Guard for stable 120 FPS gameplay. Download now from the link in bio!",
                "Kya gaming karte waqt aapka phone bhi garam hoke lag karta hai? Abhi on karo ROG HUB ka 40 degree Thermal Guard aur pao stable FPS. Link bio mein hai!",
                "Phone overheating during intense matches? Activate ROG HUB's 40°C Smart Thermal Guard + Monster Engine for stable frame rates!\n\nComment 'ROG' for the direct download link 👇\n#PUBGMobile #BGMI #FreeFire #120FPS #ROGHUB #MobileGaming #NoLag #FPSBoost",
                "🔥 ROG HUB v5.1.1 — ANTI-HEAT & 120Hz FPS BOOSTER 🔥\n• 40°C Smart Auto Thermal Guard\n• Real-Time FPS, Temp & Ping HUD\n• Free 30-Min VIP PRO Trial\n\nDownload Now:\nhttps://vk4555.github.io/ProfileLens/",
                "GLOBAL TEMPLATE"
            )
            2 -> GeneratedPromo(
                "UNLOCK PRO ESPORTS PERFORMANCE TODAY!",
                listOf("120HZ LOCK + MONSTER ENGINE", "CUSTOM PRO CROSSHAIR OVERLAY", "AUTO CALL & NOTIF BLOCKER", "LINK: vk4555.github.io/ProfileLens"),
                "Turn any Android device into an esports beast with 120Hz Lock, Pro Crosshair, and zero notification lag. Try the free 30-minute VIP trial today!",
                "Apne normal Android phone ko banao Pro Gaming Beast! 120Hz lock, custom crosshair aur zero call disturbance. Aaj hi free 30 minute VIP trial try karo!",
                "Upgrade your mobile gaming setup with 120Hz Refresh Lock, Custom Crosshair Overlay, and Zero Interruptions ⚡\n\nComment 'VIP' to get the instant download link!\n#MobileGaming #PUBGMobile #BGMI #FreeFireMax #ROGHUB #Esports #120HzGaming #Gamer",
                "⚡ ROG HUB VIP PRO — LIMITED LAUNCH OFFER ⚡\n• Monster Engine + 120Hz Refresh Lock\n• Custom Pro Crosshair Overlay\n• Zero Lag + Auto Call/Notification Blocker\n\nDownload & Try Free 30-Min VIP Trial:\nhttps://vk4555.github.io/ProfileLens/",
                "GLOBAL VIP TEMPLATE"
            )
            else -> GeneratedPromo(
                "40 FPS TO 120 FPS INSTANT BOOST!",
                listOf("ZERO LAG ON 4GB & 6GB RAM", "MONSTER ENGINE ACTIVATED", "LIVE FPS + PING + TEMP HUD", "LINK: vk4555.github.io/ProfileLens"),
                "Tired of lag on 4GB or 6GB RAM phones? Switch on ROG HUB Monster Engine for ultra-smooth 120Hz response and live FPS monitoring. Link in bio!",
                "4GB aur 6GB RAM phone mein lag se pareshan ho? ROG HUB ka Monster Engine on karo aur pao ultra-smooth 120Hz gaming aur live FPS meter. Link bio mein hai!",
                "Smooth 120Hz UI response and Zero Lag gameplay even on 4GB & 6GB RAM devices! 🚀\n\nComment 'ROG' for the direct download link 👇\n#PUBGMobile #BGMI #FreeFire #ZeroLag #120FPS #ROGHUB #MobileGaming #GamingBooster",
                "🚀 ROG HUB v5.1.1 — GLOBAL GAMING BOOSTER 🚀\n• Monster Performance Engine\n• Live Floating FPS, Temp & Ping Meter\n• Free 30-Min VIP PRO Trial\n\nDownload Now:\nhttps://vk4555.github.io/ProfileLens/",
                "GLOBAL TEMPLATE"
            )
        }
    }
}
