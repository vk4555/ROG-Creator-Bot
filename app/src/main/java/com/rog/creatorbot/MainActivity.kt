package com.rog.creatorbot

import android.app.Activity
import android.content.*
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.text.InputType
import android.view.*
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
    private var tts: TextToSpeech? = null
    private var lastPromo = AiScriptEngine.generate("", 0, "vk4555.github.io/ProfileLens", true)
    private var lastUri: Uri? = null
    private var hindiVoice = false
    private var themeIdx = 0
    private val accents = listOf("#FF1E42", "#00E5FF", "#10B981")
    private val themeNames = listOf("THEME: CYBER CRIMSON", "THEME: NEON CYAN", "THEME: MATRIX EMERALD")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pr = getSharedPreferences("rog_studio_v2", Context.MODE_PRIVATE)
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts?.language = Locale.US }

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#060914")); setPadding(dp(14), dp(14), dp(14), dp(12)) }
        val hdr = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; background = card("#0C1329", "#00E5FF", 16); setPadding(dp(14), dp(12), dp(14), dp(12)) }
        val logoIcon = ImageView(this).apply { setImageResource(R.mipmap.ic_launcher); layoutParams = LinearLayout.LayoutParams(dp(42), dp(42)).apply { rightMargin = dp(10) } }
        val titleCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        titleCol.addView(TextView(this).apply { text = "ROG AI CREATOR STUDIO"; textSize = 15f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE) })
        titleCol.addView(TextView(this).apply { text = "v2.0 PRO • GLOBAL REEL & BOT ENGINE"; textSize = 10f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.parseColor("#00E5FF")) })
        val modeBadge = TextView(this).apply { text = "USER"; textSize = 10f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.parseColor("#00E5FF")); background = pill("#13223F", 8); setPadding(dp(8), dp(4), dp(8), dp(4)) }
        hdr.addView(logoIcon); hdr.addView(titleCol); hdr.addView(modeBadge); root.addView(hdr)
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) } }
        val t1 = tabBtn("SCRIPT", true); val t2 = tabBtn("STUDIO", false); val t3 = tabBtn("PUBLISH", false); val t4 = tabBtn("ADMIN", false)
        listOf(t1, t2, t3, t4).forEachIndexed { i, b -> b.layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f).apply { if (i > 0) leftMargin = dp(5) }; tabs.addView(b) }
        root.addView(tabs)

        val scroll = ScrollView(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(10) } }
        val pages = FrameLayout(this); scroll.addView(pages); root.addView(scroll)

        val p1 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val apiIn = inp("Gemini API Key (Optional - Offline Pro Active)", pr.getString("gkey", "") ?: "")
        val spin = Spinner(this).apply { background = card("#0F1733", "#334155", 12); adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Topic 1: 120Hz Lock & Zero Lag", "Topic 2: 40C Auto Thermal Guard", "Topic 3: VIP PRO Esports Offer", "Topic 4: v5.1.1 + 30-Min VIP Trial")) }
        val genB = actionBtn("GENERATE GLOBAL VIRAL SCRIPT + POST", "#FF1E42")
        val scrBox = inp("Video Overlay Lines", lastPromo.hook + "\n" + lastPromo.scriptLines.joinToString("\n"), 4)
        val capBox = inp("Global Instagram Caption", lastPromo.caption, 3)
        val cpCap = actionBtn("COPY INSTA CAPTION", "#0284C7")
        val grpBox = inp("6,500+ Community Promo Post", lastPromo.groupPost, 3)
        val cpGrp = actionBtn("COPY COMMUNITY POST", "#10B981")
        listOf(sec("AI Engine & Topic"), apiIn, spin, genB, sec("9:16 Video Overlay Text"), scrBox, sec("Instagram Caption"), capBox, cpCap, sec("Gaming Group Promo"), grpBox, cpGrp).forEach { p1.addView(it); p1.addView(sp(6)) }

        val p2 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val badgeIn = inp("Top Video Badge", pr.getString("badge", "ROG HUB v5.1.1") ?: "ROG HUB v5.1.1")
        val themeB = actionBtn(themeNames[0], "#1E293B")
        val prevCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = card("#091024", "#00E5FF", 14); setPadding(dp(14), dp(14), dp(14), dp(14)) }
        val prevTxt = TextView(this).apply { text = "LIVE 9:16 CANVAS PREVIEW\n\nHOOK: ${lastPromo.hook}\nFPS: 120 FPS LOCK | TEMP: 32.0C"; textSize = 12f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE); gravity = Gravity.CENTER }
        prevCard.addView(prevTxt)
        val renB = actionBtn("RENDER 9:16 REEL MP4 VIDEO", "#FF1E42")
        val progT = TextView(this).apply { text = "Ready to export 720x1280 9:16 MP4 to Gallery"; setTextColor(Color.parseColor("#00E5FF")); textSize = 11f; gravity = Gravity.CENTER }
        val vLangB = actionBtn("VOICE: ENGLISH (TAP FOR HINDI)", "#1E293B")
        val ttsB = actionBtn("PREVIEW AI VOICEOVER (TTS)", "#8B5CF6")
        val igB = actionBtn("OPEN INSTA REELS + AUTO-COPY CAPTION", "#10B981")
        listOf(sec("Branding & Theme"), badgeIn, themeB, prevCard, renB, progT, sec("Dual Voiceover & Share"), vLangB, ttsB, igB).forEach { p2.addView(it); p2.addView(sp(6)) }
        val p3 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val idIn = inp("Instagram Business User ID", pr.getString("igid", "") ?: "")
        val tokIn = inp("Instagram Graph Access Token", pr.getString("igtok", "") ?: "")
        val urlIn = inp("Public MP4 Video URL (https://...)", "")
        val pubB = actionBtn("AUTO-PUBLISH REEL VIA GRAPH API", "#FF1E42")
        val logT = TextView(this).apply { text = "> Connect Instagram Business ID & Graph Token above for hands-free Reels publishing, or use STUDIO tab for 1-tap sharing."; setTextColor(Color.LTGRAY); textSize = 11f; background = card("#0C1329", "#334155", 12); setPadding(dp(12), dp(12), dp(12), dp(12)) }
        listOf(sec("Instagram Graph API"), idIn, tokIn, urlIn, pubB, logT).forEach { p3.addView(it); p3.addView(sp(6)) }

        val p4 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val lockBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = card("#0E152E", "#FF1E42", 14); setPadding(dp(16), dp(22), dp(16), dp(22)) }
        lockBox.addView(TextView(this).apply { text = "RESTRICTED ADMIN CONSOLE"; textSize = 14f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.parseColor("#FF1E42")); gravity = Gravity.CENTER })
        lockBox.addView(TextView(this).apply { text = "Enter Master Password to unlock advanced controls"; textSize = 11f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER; setPadding(0, dp(4), 0, dp(12)) })
        val passIn = EditText(this).apply { hint = "Master Password"; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE); inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD; gravity = Gravity.CENTER; background = card("#162040", "#334155", 10); setPadding(dp(12), dp(12), dp(12), dp(12)) }
        val unlockB = actionBtn("UNLOCK ADMIN PANEL", "#FF1E42")
        lockBox.addView(passIn); lockBox.addView(sp(8)); lockBox.addView(unlockB)

        val admBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val admLink = inp("Master Download URL", pr.getString("link", "vk4555.github.io/ProfileLens") ?: "vk4555.github.io/ProfileLens")
        val admBadge = inp("Default Video Top Badge", pr.getString("badge", "ROG HUB v5.1.1") ?: "ROG HUB v5.1.1")
        val admCta = inp("Video Bottom CTA Text", pr.getString("cta", "COMMENT 'ROG' FOR DIRECT LINK") ?: "COMMENT 'ROG' FOR DIRECT LINK")
        val tagToggle = CheckBox(this).apply { text = "Auto-Inject Global + Indian Hashtags"; setTextColor(Color.WHITE); isChecked = pr.getBoolean("tags", true) }
        val saveAdm = actionBtn("SAVE MASTER CONFIGURATION", "#10B981")
        val statTxt = TextView(this).apply { text = "STUDIO ANALYTICS:\n- Reels Rendered: ${pr.getInt("v_cnt", 0)}\n- Captions/Posts Copied: ${pr.getInt("c_cnt", 0)}\n- Launcher Icon: Custom ROG Vector Active"; setTextColor(Color.parseColor("#00E5FF")); textSize = 11f; background = card("#0C1329", "#00E5FF", 12); setPadding(dp(12), dp(12), dp(12), dp(12)) }
        val rstStat = actionBtn("RESET ANALYTICS COUNTERS", "#334155")
        listOf(sec("Master Links & Video Watermark"), admLink, admBadge, admCta, tagToggle, saveAdm, sec("Live Diagnostics"), statTxt, rstStat).forEach { admBox.addView(it); admBox.addView(sp(6)) }
        p4.addView(lockBox); p4.addView(admBox)
        pages.addView(p1); pages.addView(p2); pages.addView(p3); pages.addView(p4)
        fun showTab(i: Int) {
            p1.visibility = if (i == 0) View.VISIBLE else View.GONE; p2.visibility = if (i == 1) View.VISIBLE else View.GONE; p3.visibility = if (i == 2) View.VISIBLE else View.GONE; p4.visibility = if (i == 3) View.VISIBLE else View.GONE
            t1.background = pill(if (i == 0) "#FF1E42" else "#162038", 10); t2.background = pill(if (i == 1) "#FF1E42" else "#162038", 10); t3.background = pill(if (i == 2) "#FF1E42" else "#162038", 10); t4.background = pill(if (i == 3) "#FF1E42" else "#162038", 10)
        }
        t1.setOnClickListener { showTab(0) }; t2.setOnClickListener { showTab(1) }; t3.setOnClickListener { showTab(2) }; t4.setOnClickListener { showTab(3) }

        unlockB.setOnClickListener {
            if (passIn.text.toString().trim() == "PUBGBOSS") {
                lockBox.visibility = View.GONE; admBox.visibility = View.VISIBLE
                modeBadge.text = "ADMIN"; modeBadge.setTextColor(Color.parseColor("#FF1E42"))
                Toast.makeText(this, "Admin Console Unlocked!", Toast.LENGTH_SHORT).show()
            } else Toast.makeText(this, "Wrong Password!", Toast.LENGTH_SHORT).show()
        }
        saveAdm.setOnClickListener {
            pr.edit().putString("link", admLink.text.toString().trim()).putString("badge", admBadge.text.toString().trim()).putString("cta", admCta.text.toString().trim()).putBoolean("tags", tagToggle.isChecked).apply()
            badgeIn.setText(admBadge.text.toString().trim())
            Toast.makeText(this, "Admin Config Saved!", Toast.LENGTH_SHORT).show()
        }
        rstStat.setOnClickListener { pr.edit().putInt("v_cnt", 0).putInt("c_cnt", 0).apply(); statTxt.text = "STUDIO ANALYTICS:\n- Reels Rendered: 0\n- Captions/Posts Copied: 0\n- Launcher Icon: Custom ROG Vector Active" }

        themeB.setOnClickListener { themeIdx = (themeIdx + 1) % accents.size; themeB.text = themeNames[themeIdx]; prevCard.background = card("#091024", accents[themeIdx], 14) }
        vLangB.setOnClickListener { hindiVoice = !hindiVoice; vLangB.text = if (hindiVoice) "VOICE: HINDI (TAP FOR ENGLISH)" else "VOICE: ENGLISH (TAP FOR HINDI)" }
        ttsB.setOnClickListener { tts?.language = if (hindiVoice) Locale("hi", "IN") else Locale.US; tts?.speak(if (hindiVoice) lastPromo.hindiVoice else lastPromo.englishVoice, TextToSpeech.QUEUE_FLUSH, null, "tts") }

        genB.setOnClickListener {
            val k = apiIn.text.toString().trim(); pr.edit().putString("gkey", k).apply(); genB.isEnabled = false; genB.text = "GENERATING..."
            Thread {
                val r = AiScriptEngine.generate(k, spin.selectedItemPosition, pr.getString("link", "vk4555.github.io/ProfileLens") ?: "vk4555.github.io/ProfileLens", pr.getBoolean("tags", true))
                runOnUiThread {
                    lastPromo = r; scrBox.setText(r.hook + "\n" + r.scriptLines.joinToString("\n")); capBox.setText(r.caption); grpBox.setText(r.groupPost)
                    prevTxt.text = "LIVE 9:16 CANVAS PREVIEW\n\nHOOK: ${r.hook}\n${r.scriptLines.firstOrNull() ?: ""}"
                    genB.isEnabled = true; genB.text = "GENERATE (${r.source})"
                }
            }.start()
        }
        cpCap.setOnClickListener { copy("Caption", capBox.text.toString()); pr.edit().putInt("c_cnt", pr.getInt("c_cnt", 0) + 1).apply() }
        cpGrp.setOnClickListener { copy("Group Post", grpBox.text.toString()); pr.edit().putInt("c_cnt", pr.getInt("c_cnt", 0) + 1).apply() }
        renB.setOnClickListener {
            val ls = scrBox.text.toString().lines().map { it.trim() }.filter { it.isNotEmpty() }; renB.isEnabled = false
            Thread {
                try {
                    val u = ReelVideoMaker.renderReelMp4(this, badgeIn.text.toString(), ls.firstOrNull() ?: lastPromo.hook, if (ls.size > 1) ls.drop(1) else lastPromo.scriptLines, pr.getString("cta", "COMMENT 'ROG' FOR DIRECT LINK") ?: "COMMENT 'ROG' FOR DIRECT LINK", pr.getString("link", "vk4555.github.io/ProfileLens") ?: "vk4555.github.io/ProfileLens", accents[themeIdx]) { p -> runOnUiThread { progT.text = "Rendering 9:16 Video: $p%" } }
                    lastUri = u; val vc = pr.getInt("v_cnt", 0) + 1; pr.edit().putInt("v_cnt", vc).apply()
                    runOnUiThread { renB.isEnabled = true; progT.text = "Saved to Movies/ROG_Creator_Bot!"; statTxt.text = "STUDIO ANALYTICS:\n- Reels Rendered: $vc\n- Captions/Posts Copied: ${pr.getInt("c_cnt", 0)}\n- Launcher Icon: Custom ROG Vector Active" }
                } catch (e: Exception) { runOnUiThread { renB.isEnabled = true; progT.text = "Error: ${e.message}" } }
            }.start()
        }
        igB.setOnClickListener { lastUri?.let { InstaUploader.shareToInstagramReels(this, it, capBox.text.toString()) } ?: Toast.makeText(this, "Render Video First!", Toast.LENGTH_SHORT).show() }
        pubB.setOnClickListener {
            val id = idIn.text.toString().trim(); val tk = tokIn.text.toString().trim(); val u = urlIn.text.toString().trim(); pr.edit().putString("igid", id).putString("igtok", tk).apply()
            if (id.isEmpty() || tk.isEmpty() || u.isEmpty()) { logT.text = "> Enter ID, Token & Public MP4 URL"; return@setOnClickListener }
            pubB.isEnabled = false; Thread { InstaUploader.publishViaGraphApi(id, tk, u, capBox.text.toString()) { m -> runOnUiThread { logT.text = "> $m" } }; runOnUiThread { pubB.isEnabled = true } }.start()
        }
        setContentView(root)
    }
    private fun copy(l: String, t: String) { (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText(l, t)); Toast.makeText(this, "$l Copied!", Toast.LENGTH_SHORT).show() }
    private fun tabBtn(l: String, active: Boolean) = TextView(this).apply { text = l; textSize = 11f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE); gravity = Gravity.CENTER; background = pill(if (active) "#FF1E42" else "#162038", 10) }
    private fun actionBtn(l: String, hex: String) = TextView(this).apply { text = l; textSize = 12f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE); gravity = Gravity.CENTER; background = pill(hex, 12); setPadding(dp(12), dp(12), dp(12), dp(12)) }
    private fun inp(h: String, init: String, lines: Int = 1) = EditText(this).apply { hint = h; setText(init); setHintTextColor(Color.GRAY); setTextColor(Color.WHITE); textSize = 13f; minLines = lines; background = card("#0C1329", "#334155", 12); setPadding(dp(12), dp(10), dp(12), dp(10)) }
    private fun sec(t: String) = TextView(this).apply { text = t.uppercase(); textSize = 10f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.parseColor("#00E5FF")); setPadding(dp(2), dp(4), 0, 0) }
    private fun pill(h: String, r: Int) = GradientDrawable().apply { setColor(Color.parseColor(h)); cornerRadius = dp(r).toFloat() }
    private fun card(f: String, s: String, r: Int) = GradientDrawable().apply { setColor(Color.parseColor(f)); setStroke(2, Color.parseColor(s)); cornerRadius = dp(r).toFloat() }
    private fun sp(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(-1, dp(h)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onDestroy() { tts?.shutdown(); super.onDestroy() }
}
