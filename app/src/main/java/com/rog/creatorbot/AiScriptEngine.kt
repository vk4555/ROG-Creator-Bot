package com.rog.creatorbot

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GeneratedPromo(val hook: String, val scriptLines: List<String>, val caption: String, val groupPost: String, val source: String)

object AiScriptEngine {
    fun generate(apiKey: String, topicIdx: Int, punjabi: Boolean): GeneratedPromo {
        val topics = listOf(
            "ROG HUB 120Hz FPS Lock & Zero Lag for BGMI / Free Fire",
            "ROG HUB 40C Auto Thermal Guard & Cooling Boost",
            "ROG HUB VIP PRO Launch Offer Rs 99/Month for Gamers",
            "ROG HUB v5.1.1 Free 30-Min VIP Trial Update"
        )
        val topic = topics.getOrElse(topicIdx) { topics[0] }
        if (apiKey.isNotBlank()) {
            try {
                val lang = if (punjabi) "Punjabi (Roman script) with gaming terms" else "Hinglish (Hindi in English letters)"
                val prompt = "Write a viral 15s Instagram Reel package in $lang for Android gaming app ROG HUB (link: vk4555.github.io/ProfileLens). Topic: $topic. Return STRICT JSON only with keys: hook (max 8 words), lines (array of 4 short subtitle lines max 7 words each), caption (Reels caption with Comment ROG for link + 8 hashtags), group_post (WhatsApp/Telegram promo with https://vk4555.github.io/ProfileLens/)."
                val body = JSONObject().put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt))))).toString()
                val conn = (URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${apiKey.trim()}").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"; setRequestProperty("Content-Type", "application/json"); connectTimeout = 15000; readTimeout = 20000; doOutput = true
                }
                conn.outputStream.use { it.write(body.toByteArray()) }
                val raw = conn.inputStream.bufferedReader().readText()
                val text = JSONObject(raw).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text").replace("```json", "").replace("```", "").trim()
                val j = JSONObject(text)
                val arr = j.getJSONArray("lines")
                val lines = (0 until arr.length()).map { arr.getString(it) }
                return GeneratedPromo(j.getString("hook"), lines.ifEmpty { listOf("120Hz MONSTER MODE ON", "ZERO LAG GAMING") }, j.getString("caption"), j.getString("group_post"), "GEMINI AI")
            } catch (_: Exception) {}
        }
        return when (topicIdx) {
            1 -> GeneratedPromo(
                if (punjabi) "PHONE HEAT HUNDA? AA TRICK DEKHO!" else "GAMING MEIN PHONE HEAT HOTA HAI?",
                listOf("42°C OVERHEAT = FRAME DROP!", "ROG HUB 40°C THERMAL GUARD", "AUTO REFRESH & PING STABILIZER", "LINK: vk4555.github.io/ProfileLens"),
                "Phone garam hoke FPS drop hota hai? ROG HUB ka 40°C Thermal Guard + Monster Mode try karo! 🔥

Comment 'ROG' for direct APK link 👇
#BGMI #FreeFire #ROGHUB #120FPS #GamingBooster #NoLag",
                "🔥 *ROG HUB v5.1.1 — ANTI-HEAT & 120Hz BOOSTER* 🔥
✅ 40°C Auto Thermal Guard
✅ Live FPS, Temp & Ping HUD
✅ Free 30-Min VIP PRO Trial

📲 Download:
https://vk4555.github.io/ProfileLens/",
                "TEMPLATE"
            )
            2 -> GeneratedPromo(
                if (punjabi) "SIRF ₹99 CH PRO GAMING SETUP!" else "₹99 MEIN PRO ESPORTS BOOSTER!",
                listOf("UNLOCK MONSTER ENGINE + 120Hz", "PRO CROSSHAIR + CALL BLOCKER", "GROUP OFFER: ₹99/MONTH ONLY", "GET IT: vk4555.github.io/ProfileLens"),
                "First 50 Gamers ke liye VIP PRO sirf ₹99/month! 120Hz Lock, Pro Crosshair aur Zero Interruptions ⚡

Comment 'VIP' for direct link!
#BGMIIndia #FreeFireMax #ROGHUB #120HzGaming",
                "⚡ *GROUP LAUNCH OFFER — ROG HUB VIP PRO* ⚡
First 50 members ke liye VIP PRO ₹150 ki jagah *₹99/Month*!
🔥 Monster Engine + 120Hz Lock
🎯 Pro Crosshair + Call Blocker

Download:
https://vk4555.github.io/ProfileLens/",
                "VIP TEMPLATE"
            )
            else -> GeneratedPromo(
                if (punjabi) "40 FPS TON SIDHA 120 FPS LOCK!" else "40 FPS SE SEEDHA 120 FPS LOCK!",
                listOf("4GB/6GB RAM MEIN BHI ZERO LAG", "ROG HUB MONSTER ENGINE ON", "LIVE FPS + PING + RAM CLEANER", "LINK: vk4555.github.io/ProfileLens"),
                "Purane 4GB/6GB RAM phone mein bhi butter-smooth 120Hz UI aur Zero Lag gameplay! 🚀

Comment 'ROG' for APK link 👇
#BGMI #FreeFire #ZeroLag #120FPS #ROGHUB #MobileGaming",
                "🚀 *NEW UPDATE: ROG HUB v5.1.1 LIVE!* 🚀
⚡ Monster Performance Engine
📊 Live Floating FPS & Temp Meter
🎁 Watch 1 Ad = 30-Min VIP PRO Trial

Download Now:
https://vk4555.github.io/ProfileLens/",
                "TEMPLATE"
            )
        }
    }
}
