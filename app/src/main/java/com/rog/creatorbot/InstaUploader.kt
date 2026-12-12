package com.rog.creatorbot

import android.content.*
import android.net.Uri
import org.json.JSONObject
import java.net.*

object InstaUploader {
    fun shareToInstagramReels(ctx: Context, videoUri: Uri, caption: String) {
        (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("ROG", caption))
        val ig = Intent("com.instagram.share.ADD_TO_REEL").apply {
            setDataAndType(videoUri, "video/mp4"); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK); setPackage("com.instagram.android")
        }
        try { ctx.startActivity(ig) } catch (_: Exception) {
            val s = Intent(Intent.ACTION_SEND).apply { type = "video/mp4"; putExtra(Intent.EXTRA_STREAM, videoUri); putExtra(Intent.EXTRA_TEXT, caption); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            ctx.startActivity(Intent.createChooser(s, "Share Reel").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
    fun publishViaGraphApi(igId: String, token: String, videoUrl: String, caption: String, onLog: (String) -> Unit) {
        try {
            onLog("1/3 Creating Reels container...")
            val c1 = (URL("https://graph.facebook.com/v21.0/${igId.trim()}/media").openConnection() as HttpURLConnection).apply { requestMethod = "POST"; doOutput = true }
            c1.outputStream.use { it.write("media_type=REELS&video_url=${URLEncoder.encode(videoUrl.trim(), "UTF-8")}&caption=${URLEncoder.encode(caption, "UTF-8")}&access_token=${URLEncoder.encode(token.trim(), "UTF-8")}".toByteArray()) }
            val cid = JSONObject(c1.inputStream.bufferedReader().readText()).getString("id")
            for (i in 1..12) {
                Thread.sleep(5000)
                val st = JSONObject(URL("https://graph.facebook.com/v21.0/$cid?fields=status_code&access_token=${URLEncoder.encode(token.trim(), "UTF-8")}").readText()).optString("status_code", "WAIT")
                onLog("Processing ($i/12): $st"); if (st == "FINISHED") break; if (st == "ERROR") throw Exception("Video rejected")
            }
            onLog("3/3 Publishing Reel...")
            val c2 = (URL("https://graph.facebook.com/v21.0/${igId.trim()}/media_publish").openConnection() as HttpURLConnection).apply { requestMethod = "POST"; doOutput = true }
            c2.outputStream.use { it.write("creation_id=$cid&access_token=${URLEncoder.encode(token.trim(), "UTF-8")}".toByteArray()) }
            onLog("LIVE! Reel ID: ${JSONObject(c2.inputStream.bufferedReader().readText()).optString("id")}")
        } catch (e: Exception) { onLog("ERROR: ${e.message}") }
    }
}
