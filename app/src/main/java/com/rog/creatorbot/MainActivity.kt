package com.rog.creatorbot

import android.app.Activity
import android.content.*
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.*
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
    private var tts: TextToSpeech? = null
    private var lastPromo = AiScriptEngine.generate("", 0)
    private var lastUri: Uri? = null
    private var hindiVoice = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pr = getSharedPreferences("rog_bot", Context.MODE_PRIVATE)
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts?.language = Locale.US }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#060812")); setPadding(dp(14), dp(16), dp(14), dp(14)) }
        val hdr = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = card("#10162B", "#00E5FF"); setPadding(dp(14), dp(12), dp(14), dp(12)) }
        hdr.addView(TextView(this).apply { text = "ROG AI CREATOR BOT v1.1 • GLOBAL"; textSize = 17f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE) })
        hdr.addView(TextView(this).apply { text = "100% ENGLISH TEXT • EN/HI VOICE • INSTA AUTO-POST"; textSize = 11f; setTextColor(Color.parseColor("#00E5FF")) })
        root.addView(hdr)
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) } }
        val t1 = btn("1. AI SCRIPT", "#FF1E42"); val t2 = btn("2. REEL MAKER", "#1E293B"); val t3 = btn("3. AUTO POST", "#1E293B")
        listOf(t1, t2, t3).forEachIndexed { i, b -> b.layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f).apply { if (i > 0) leftMargin = dp(6) }; tabs.addView(b) }
        root.addView(tabs)
        val scroll = ScrollView(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(10) } }
        val pages = FrameLayout(this); scroll.addView(pages); root.addView(scroll)

        val p1 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val apiIn = inp("Gemini API Key (Optional)", pr.getString("gkey", "") ?: "")
        val spin = Spinner(this).apply { background = card("#131A33", "#334155"); adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Topic 1: 120Hz Lock & Zero Lag", "Topic 2: 40C Thermal Guard", "Topic 3: VIP PRO Global Offer", "Topic 4: v5.1.1 + 30M VIP Trial")) }
        val genB = btn("GENERATE GLOBAL ENGLISH SCRIPT + POST", "#FF1E42")
        val scrBox = inp("English Video Overlay Text", lastPromo.hook + "\n" + lastPromo.scriptLines.joinToString("\n"), 4)
        val capBox = inp("Global Instagram Caption", lastPromo.caption, 3)
        val grpBox = inp("Community Promo Post", lastPromo.groupPost, 3)
        val cpCap = btn("COPY INSTA CAPTION", "#0284C7"); val cpGrp = btn("COPY GROUP POST", "#10B981")
        listOf(apiIn, spin, genB, scrBox, capBox, cpCap, grpBox, cpGrp).forEach { p1.addView(it); p1.addView(sp()) }

        val p2 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val badgeIn = inp("Top Video Badge", "ROG HUB v5.1.1")
        val renB = btn("GENERATE 9:16 REEL MP4 VIDEO", "#FF1E42")
        val progT = TextView(this).apply { text = "Status: Ready to render 720x1280 9:16 MP4"; setTextColor(Color.parseColor("#00E5FF")); setPadding(0, dp(8), 0, dp(8)) }
        val vLangB = btn("VOICEOVER: ENGLISH (TAP FOR HINDI)", "#1E293B")
        val ttsB = btn("LISTEN AI VOICEOVER (TTS)", "#8B5CF6")
        val igB = btn("OPEN INSTA REELS + AUTO-COPY CAPTION", "#10B981")
        listOf(badgeIn, renB, progT, vLangB, ttsB, igB).forEach { p2.addView(it); p2.addView(sp()) }

        val p3 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val idIn = inp("Instagram Business User ID", pr.getString("igid", "") ?: "")
        val tokIn = inp("Instagram Graph Access Token", pr.getString("igtok", "") ?: "")
        val urlIn = inp("Public MP4 Video URL (https://...)", "")
        val pubB = btn("AUTO-PUBLISH REEL VIA GRAPH API", "#FF1E42")
        val logT = TextView(this).apply { text = "> Connect your new Business IG ID & Token above, or use Tab 2 for instant Reels sharing."; setTextColor(Color.LTGRAY); background = card("#0D1326", "#334155"); setPadding(dp(12), dp(12), dp(12), dp(12)) }
        listOf(idIn, tokIn, urlIn, pubB, logT).forEach { p3.addView(it); p3.addView(sp()) }

        pages.addView(p1); pages.addView(p2); pages.addView(p3)
        fun show(i: Int) {
            p1.visibility = if (i == 0) View.VISIBLE else View.GONE; p2.visibility = if (i == 1) View.VISIBLE else View.GONE; p3.visibility = if (i == 2) View.VISIBLE else View.GONE
            t1.background = pill(if (i == 0) "#FF1E42" else "#1E293B"); t2.background = pill(if (i == 1) "#FF1E42" else "#1E293B"); t3.background = pill(if (i == 2) "#FF1E42" else "#1E293B")
        }
        t1.setOnClickListener { show(0) }; t2.setOnClickListener { show(1) }; t3.setOnClickListener { show(2) }
        vLangB.setOnClickListener { hindiVoice = !hindiVoice; vLangB.text = if (hindiVoice) "VOICEOVER: HINDI (TAP FOR ENGLISH)" else "VOICEOVER: ENGLISH (TAP FOR HINDI)" }
        genB.setOnClickListener {
            val k = apiIn.text.toString().trim(); pr.edit().putString("gkey", k).apply(); genB.isEnabled = false; genB.text = "GENERATING..."
            Thread { val r = AiScriptEngine.generate(k, spin.selectedItemPosition); runOnUiThread { lastPromo = r; scrBox.setText(r.hook + "\n" + r.scriptLines.joinToString("\n")); capBox.setText(r.caption); grpBox.setText(r.groupPost); genB.isEnabled = true; genB.text = "GENERATE (" + r.source + ")" } }.start()
        }
        cpCap.setOnClickListener { copy("Caption", capBox.text.toString()) }; cpGrp.setOnClickListener { copy("Group Post", grpBox.text.toString()) }
        renB.setOnClickListener {
            val ls = scrBox.text.toString().lines().map { it.trim() }.filter { it.isNotEmpty() }; renB.isEnabled = false
            Thread {
                try {
                    val u = ReelVideoMaker.renderReelMp4(this, badgeIn.text.toString(), ls.firstOrNull() ?: lastPromo.hook, if (ls.size > 1) ls.drop(1) else lastPromo.scriptLines) { p -> runOnUiThread { progT.text = "Rendering 9:16 MP4: $p%" } }
                    lastUri = u; runOnUiThread { renB.isEnabled = true; progT.text = "Saved to Movies/ROG_Creator_Bot!" }
                } catch (e: Exception) { runOnUiThread { renB.isEnabled = true; progT.text = "Error: ${e.message}" } }
            }.start()
        }
        ttsB.setOnClickListener {
            tts?.language = if (hindiVoice) Locale("hi", "IN") else Locale.US
            val speech = if (hindiVoice) lastPromo.hindiVoice else lastPromo.englishVoice
            tts?.speak(speech, TextToSpeech.QUEUE_FLUSH, null, "tts")
        }
        igB.setOnClickListener { val u = lastUri; if (u != null) InstaUploader.shareToInstagramReels(this, u, capBox.text.toString()) else Toast.makeText(this, "Generate Video First!", Toast.LENGTH_SHORT).show() }
        pubB.setOnClickListener {
            val id = idIn.text.toString().trim(); val tk = tokIn.text.toString().trim(); val u = urlIn.text.toString().trim(); pr.edit().putString("igid", id).putString("igtok", tk).apply()
            if (id.isEmpty() || tk.isEmpty() || u.isEmpty()) { logT.text = "> Enter ID, Token & Public URL"; return@setOnClickListener }
            pubB.isEnabled = false; Thread { InstaUploader.publishViaGraphApi(id, tk, u, capBox.text.toString()) { m -> runOnUiThread { logT.text = "> $m" } }; runOnUiThread { pubB.isEnabled = true } }.start()
        }
        setContentView(root)
    }
    private fun copy(l: String, t: String) { (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText(l, t)); Toast.makeText(this, "$l Copied!", Toast.LENGTH_SHORT).show() }
    private fun btn(l: String, h: String) = TextView(this).apply { text = l; textSize = 12f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE); gravity = Gravity.CENTER; background = pill(h); setPadding(dp(10), dp(12), dp(10), dp(12)) }
    private fun inp(h: String, init: String, lines: Int = 1) = EditText(this).apply { hint = h; setText(init); setHintTextColor(Color.GRAY); setTextColor(Color.WHITE); textSize = 13f; minLines = lines; background = card("#10162B", "#334155"); setPadding(dp(12), dp(10), dp(12), dp(10)) }
    private fun pill(h: String) = GradientDrawable().apply { setColor(Color.parseColor(h)); cornerRadius = dp(12).toFloat() }
    private fun card(f: String, s: String) = GradientDrawable().apply { setColor(Color.parseColor(f)); setStroke(2, Color.parseColor(s)); cornerRadius = dp(12).toFloat() }
    private fun sp() = View(this).apply { layoutParams = LinearLayout.LayoutParams(-1, dp(8)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onDestroy() { tts?.shutdown(); super.onDestroy() }
}
