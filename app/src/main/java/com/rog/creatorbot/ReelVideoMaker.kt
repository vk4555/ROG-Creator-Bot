package com.rog.creatorbot

import android.content.*
import android.graphics.*
import android.media.*
import android.net.Uri
import android.os.*
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File

object ReelVideoMaker {
    fun renderReelMp4(ctx: Context, badge: String, hook: String, lines: List<String>, onProgress: (Int) -> Unit): Uri {
        val w = 720; val h = 1280; val fps = 30; val total = 240
        val outFile = File(ctx.cacheDir, "ROG_Reel_${System.currentTimeMillis()}.mp4")
        val fmt = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, w, h).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, 2_500_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        codec.configure(fmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val surface = codec.createInputSurface(); codec.start()
        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var track = -1; var started = false; var lastPts = -1L
        val info = MediaCodec.BufferInfo()

        fun drain(eos: Boolean) {
            if (eos) codec.signalEndOfInputStream()
            while (true) {
                val idx = codec.dequeueOutputBuffer(info, 10_000L)
                if (idx == MediaCodec.INFO_TRY_AGAIN_LATER) { if (!eos) break }
                else if (idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED && !started) { track = muxer.addTrack(codec.outputFormat); muxer.start(); started = true }
                else if (idx >= 0) {
                    val buf = codec.getOutputBuffer(idx) ?: continue
                    if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) info.size = 0
                    if (info.size > 0 && started) {
                        buf.position(info.offset); buf.limit(info.offset + info.size)
                        if (info.presentationTimeUs <= lastPts) info.presentationTimeUs = lastPts + 33_333L
                        lastPts = info.presentationTimeUs; muxer.writeSampleData(track, buf, info)
                    }
                    codec.releaseOutputBuffer(idx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                }
            }
        }

        val bg = Paint(Paint.ANTI_ALIAS_FLAG)
        val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(35, 0, 229, 255); strokeWidth = 2f }
        val card = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(215, 14, 18, 34) }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 5f }
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val safe = lines.ifEmpty { listOf("120Hz MONSTER MODE", "ZERO LAG GAMING") }

        for (i in 0 until total) {
            val c = surface.lockCanvas(null)
            val t = i / total.toFloat()
            bg.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), Color.parseColor("#060812"), Color.parseColor("#140B24"), Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)
            for (y in ((i * 4) % 60) until h step 60) c.drawLine(0f, y.toFloat(), w.toFloat(), y.toFloat(), grid)
            border.color = if (i % 30 < 15) Color.parseColor("#FF1E42") else Color.parseColor("#00E5FF")
            c.drawRoundRect(RectF(24f, 36f, w - 24f, h - 36f), 36f, 36f, border)
            tp.color = Color.parseColor("#00E5FF"); tp.textSize = 34f; c.drawText("⚡ $badge ⚡", w / 2f, 120f, tp)
            c.drawRoundRect(RectF(48f, 170f, w - 48f, 310f), 28f, 28f, card)
            tp.color = Color.parseColor("#FF1E42"); tp.textSize = 36f; drawWrap(c, hook.uppercase(), w / 2f, 232f, w - 120f, tp)
            val curFps = (42 + (78 * (t * 1.4f).coerceAtMost(1f))).toInt()
            c.drawRoundRect(RectF(80f, 360f, w - 80f, 540f), 32f, 32f, card)
            tp.color = if (curFps >= 100) Color.parseColor("#10B981") else Color.parseColor("#F59E0B"); tp.textSize = 74f; c.drawText("$curFps FPS", w / 2f, 460f, tp)
            tp.color = Color.LTGRAY; tp.textSize = 26f; c.drawText("TEMP: 32.0°C  •  PING: 18ms  •  MONSTER ON", w / 2f, 510f, tp)
            val li = ((i * safe.size) / total).coerceIn(0, safe.size - 1)
            c.drawRoundRect(RectF(48f, 600f, w - 48f, 840f), 32f, 32f, card)
            border.color = Color.parseColor("#8B5CF6"); c.drawRoundRect(RectF(48f, 600f, w - 48f, 840f), 32f, 32f, border)
            tp.color = Color.WHITE; tp.textSize = 44f; drawWrap(c, safe[li].uppercase(), w / 2f, 705f, w - 120f, tp)
            c.drawRect(48f, 900f, 48f + (w - 96f) * t, 914f, Paint().apply { color = Color.parseColor("#00E5FF") })
            c.drawRoundRect(RectF(48f, 980f, w - 48f, 1170f), 28f, 28f, card)
            tp.color = Color.parseColor("#00E5FF"); tp.textSize = 32f; c.drawText("COMMENT 'ROG' FOR DIRECT LINK", w / 2f, 1055f, tp)
            tp.color = Color.WHITE; tp.textSize = 30f; c.drawText("vk4555.github.io/ProfileLens", w / 2f, 1120f, tp)
            surface.unlockCanvasAndPost(c); drain(false)
            if (i % 12 == 0) onProgress(((i + 1) * 100) / total)
        }
        drain(true); codec.stop(); codec.release(); surface.release()
        if (started) { muxer.stop(); muxer.release() }
        onProgress(100)
        val name = "ROG_REEL_${System.currentTimeMillis()}.mp4"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val cv = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, name); put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/ROG_Creator_Bot"); put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            ctx.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, cv)?.let { uri ->
                ctx.contentResolver.openOutputStream(uri)?.use { out -> outFile.inputStream().use { it.copyTo(out) } }
                cv.clear(); cv.put(MediaStore.Video.Media.IS_PENDING, 0); ctx.contentResolver.update(uri, cv, null, null); outFile.delete(); return uri
            }
        }
        val dst = File(ctx.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: ctx.cacheDir, name)
        outFile.copyTo(dst, true); outFile.delete()
        return FileProvider.getUriForFile(ctx, "${ctx.packageName}.provider", dst)
    }
    private fun drawWrap(c: Canvas, text: String, cx: Float, sy: Float, mw: Float, p: Paint) {
        val out = mutableListOf<String>(); var cur = ""
        for (w in text.split(" ")) { val t = if (cur.isEmpty()) w else "$cur$w"; if (p.measureText(t) <= mw) cur = t else { if (cur.isNotEmpty()) out.add(cur); cur = w } }
        if (cur.isNotEmpty()) out.add(cur); var y = sy
        for (l in out.take(3)) { c.drawText(l, cx, y, p); y += p.textSize + 12f }
    }
}
