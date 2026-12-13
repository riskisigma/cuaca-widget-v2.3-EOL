package id.cuaca.widget

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import java.util.Random

/** Menggambar latar widget (gradasi langit + hiasan awan, matahari, bulan, hujan, dll) langsung ke Bitmap. */
object WidgetArt {

    private fun paint() = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun grad(k: String, day: Boolean): IntArray = when {
        k == "storm" -> intArrayOf(Color.parseColor("#232B3E"), Color.parseColor("#4A5670"))
        k == "rain" -> intArrayOf(Color.parseColor("#3C4D67"), Color.parseColor("#6F829A"))
        k == "snow" -> intArrayOf(Color.parseColor("#7F93AD"), Color.parseColor("#C7D3E0"))
        k == "fog" -> intArrayOf(Color.parseColor("#8896A4"), Color.parseColor("#BAC3CB"))
        k == "cloud" -> if (day) intArrayOf(Color.parseColor("#5C7190"), Color.parseColor("#9AAABE"))
        else intArrayOf(Color.parseColor("#262F44"), Color.parseColor("#4B566C"))
        k == "part" -> intArrayOf(Color.parseColor("#3A78C4"), Color.parseColor("#8EBFE8"))
        k == "partn" -> intArrayOf(Color.parseColor("#121C42"), Color.parseColor("#3A4B7E"))
        !day -> intArrayOf(Color.parseColor("#0D1736"), Color.parseColor("#2A3C6E"))
        else -> intArrayOf(Color.parseColor("#2F7FD8"), Color.parseColor("#7EC0F0"))
    }

    private fun glow(c: Canvas, cx: Float, cy: Float, r: Float, col: Int, a: Float) {
        val p = paint()
        val clear = col and 0x00FFFFFF
        val start = clear or ((255 * a).toInt() shl 24)
        p.shader = RadialGradient(cx, cy, r, start, clear, Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, r, p)
    }

    private fun cloud(c: Canvas, cx: Float, cy: Float, sz: Float, top: Int, bot: Int, alpha: Float, blur: Float) {
        val path = Path()
        path.addCircle(cx - sz * 0.32f, cy + sz * 0.06f, sz * 0.2f, Path.Direction.CW)
        path.addCircle(cx - sz * 0.04f, cy - sz * 0.08f, sz * 0.28f, Path.Direction.CW)
        path.addCircle(cx + sz * 0.3f, cy + sz * 0.04f, sz * 0.22f, Path.Direction.CW)
        path.addRoundRect(RectF(cx - sz * 0.5f, cy + sz * 0.02f, cx + sz * 0.5f, cy + sz * 0.26f), sz * 0.13f, sz * 0.13f, Path.Direction.CW)
        val q = paint()
        q.shader = LinearGradient(0f, cy - sz * 0.36f, 0f, cy + sz * 0.26f, top, bot, Shader.TileMode.CLAMP)
        q.alpha = (alpha * 255).toInt()
        if (blur > 0f) q.maskFilter = BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL)
        c.drawPath(path, q)
    }

    private fun sun(c: Canvas, cx: Float, cy: Float, r: Float) {
        glow(c, cx, cy, r * 3.4f, Color.parseColor("#FFE9A8"), 0.55f)
        glow(c, cx, cy, r * 1.9f, Color.parseColor("#FFD24A"), 0.6f)
        val p = paint()
        p.shader = RadialGradient(cx - r * 0.3f, cy - r * 0.3f, r * 1.2f, Color.parseColor("#FFFBE3"), Color.parseColor("#FF9A1F"), Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, r, p)
        val ray = paint()
        ray.color = Color.parseColor("#FFD24A")
        ray.alpha = 150
        ray.strokeWidth = r * 0.14f
        ray.strokeCap = Paint.Cap.ROUND
        for (i in 0 until 12) {
            val a = Math.toRadians(i * 30.0)
            val x1 = cx + Math.cos(a).toFloat() * r * 1.35f
            val y1 = cy + Math.sin(a).toFloat() * r * 1.35f
            val x2 = cx + Math.cos(a).toFloat() * r * 1.75f
            val y2 = cy + Math.sin(a).toFloat() * r * 1.75f
            c.drawLine(x1, y1, x2, y2, ray)
        }
    }

    private fun moon(c: Canvas, cx: Float, cy: Float, r: Float) {
        glow(c, cx, cy, r * 3.2f, Color.parseColor("#AFC2FF"), 0.35f)
        val a = Path()
        a.addCircle(cx, cy, r, Path.Direction.CW)
        val b = Path()
        b.addCircle(cx + r * 0.55f, cy - r * 0.25f, r * 0.9f, Path.Direction.CW)
        a.op(b, Path.Op.DIFFERENCE)
        val p = paint()
        p.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, Color.parseColor("#FFFEF5"), Color.parseColor("#B9C6E6"), Shader.TileMode.CLAMP)
        c.drawPath(a, p)
    }

    private fun stars(c: Canvas, w: Int, h: Int, n: Int, seed: Long) {
        val r = Random(seed)
        val p = paint()
        for (i in 0 until n) {
            val x = r.nextFloat() * w
            val y = r.nextFloat() * h * 0.7f
            val s = 0.8f + r.nextFloat() * 2.2f
            p.color = Color.WHITE
            p.alpha = 90 + r.nextInt(150)
            c.drawCircle(x, y, s * h / 280f, p)
        }
    }

    private fun rain(c: Canvas, w: Int, h: Int, x0: Float, n: Int, seed: Long) {
        val r = Random(seed)
        val p = paint()
        p.color = Color.parseColor("#D6E6FF")
        p.strokeCap = Paint.Cap.ROUND
        val u = h / 280f
        for (i in 0 until n) {
            val x = x0 + r.nextFloat() * (w - x0)
            val y = h * 0.35f + r.nextFloat() * h * 0.62f
            val len = (14f + r.nextFloat() * 22f) * u
            p.alpha = 50 + r.nextInt(110)
            p.strokeWidth = (1.6f + r.nextFloat() * 1.6f) * u
            c.drawLine(x, y, x - len * 0.28f, y + len, p)
        }
    }

    private fun flakes(c: Canvas, w: Int, h: Int, x0: Float, n: Int, seed: Long) {
        val r = Random(seed)
        val p = paint()
        val u = h / 280f
        for (i in 0 until n) {
            p.color = Color.WHITE
            p.alpha = 120 + r.nextInt(130)
            c.drawCircle(x0 + r.nextFloat() * (w - x0), h * 0.3f + r.nextFloat() * h * 0.68f, (2f + r.nextFloat() * 4f) * u, p)
        }
    }

    private fun bolt(c: Canvas, cx: Float, cy: Float, s: Float) {
        glow(c, cx, cy, s * 1.6f, Color.parseColor("#FFD24A"), 0.45f)
        val path = Path()
        path.moveTo(cx + s * 0.12f, cy - s * 0.5f)
        path.lineTo(cx - s * 0.34f, cy + s * 0.08f)
        path.lineTo(cx - s * 0.02f, cy + s * 0.08f)
        path.lineTo(cx - s * 0.14f, cy + s * 0.52f)
        path.lineTo(cx + s * 0.36f, cy - s * 0.1f)
        path.lineTo(cx + s * 0.04f, cy - s * 0.1f)
        path.close()
        val p = paint()
        p.shader = LinearGradient(0f, cy - s * 0.5f, 0f, cy + s * 0.5f, Color.parseColor("#FFF6A8"), Color.parseColor("#FF9D00"), Shader.TileMode.CLAMP)
        c.drawPath(path, p)
    }

    private fun fogBands(c: Canvas, w: Int, h: Int) {
        val p = paint()
        p.color = Color.WHITE
        p.maskFilter = BlurMaskFilter(h * 0.04f, BlurMaskFilter.Blur.NORMAL)
        for (i in 0 until 4) {
            p.alpha = 70 - i * 10
            val y = h * (0.25f + i * 0.17f)
            c.drawRoundRect(RectF(w * (0.25f + 0.05f * i), y, w * 1.05f, y + h * 0.07f), h * 0.04f, h * 0.04f, p)
        }
    }

    /** [w] x [h] px, [radius] = sudut membulat dalam px. */
    fun render(w: Int, h: Int, kind: String, day: Boolean, radius: Float, small: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val W = w.toFloat()
        val H = h.toFloat()
        val g = grad(kind, day)
        val bgp = paint()
        bgp.shader = LinearGradient(0f, 0f, 0f, H, g[0], g[1], Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, W, H, bgp)

        val white = Color.WHITE
        val soft = Color.parseColor("#E3EBF5")
        val grey = Color.parseColor("#B5C1D2")
        val dark = Color.parseColor("#7C8AA2")
        val storm = Color.parseColor("#5C6880")
        val unit = if (small) W * 0.62f else H
        // posisi hiasan: widget lebar -> kanan; widget kotak -> pojok kanan atas
        val ax = if (small) W * 0.8f else W * 0.78f
        val ay = if (small) H * 0.2f else H * 0.3f
        val big = unit * 0.6f

        when (kind) {
            "sun" -> {
                sun(c, ax, ay, unit * 0.15f)
                cloud(c, W * 0.84f, H * 0.92f, big * 0.9f, white, soft, 0.28f, unit * 0.04f)
            }
            "part" -> {
                sun(c, ax - unit * 0.1f, ay - unit * 0.04f, unit * 0.13f)
                cloud(c, ax + unit * 0.04f, ay + unit * 0.14f, big, white, soft, 0.97f, 0f)
                cloud(c, W * 0.5f, H * 0.96f, big * 0.8f, white, soft, 0.22f, unit * 0.04f)
            }
            "cloud" -> {
                cloud(c, ax + unit * 0.12f, ay - unit * 0.06f, big * 0.8f, soft, grey, 0.7f, unit * 0.012f)
                cloud(c, ax - unit * 0.04f, ay + unit * 0.1f, big, white, soft, 0.96f, 0f)
                cloud(c, W * 0.5f, H * 0.98f, big * 0.8f, white, soft, 0.18f, unit * 0.04f)
            }
            "rain" -> {
                cloud(c, ax + unit * 0.1f, ay - unit * 0.04f, big * 0.75f, grey, dark, 0.65f, unit * 0.012f)
                rain(c, W.toInt(), H.toInt(), W * 0.45f, if (small) 16 else 26, 7)
                cloud(c, ax - unit * 0.03f, ay + unit * 0.08f, big, grey, dark, 0.97f, 0f)
            }
            "storm" -> {
                cloud(c, ax + unit * 0.1f, ay - unit * 0.04f, big * 0.75f, dark, storm, 0.7f, unit * 0.012f)
                rain(c, W.toInt(), H.toInt(), W * 0.45f, if (small) 10 else 16, 11)
                cloud(c, ax - unit * 0.03f, ay + unit * 0.08f, big, dark, storm, 0.98f, 0f)
                bolt(c, ax - unit * 0.02f, ay + unit * 0.42f, unit * 0.34f)
            }
            "snow" -> {
                cloud(c, ax - unit * 0.02f, ay + unit * 0.04f, big, white, soft, 0.95f, 0f)
                flakes(c, W.toInt(), H.toInt(), W * 0.42f, if (small) 18 else 30, 5)
            }
            "fog" -> {
                cloud(c, ax, ay, big * 0.9f, white, soft, 0.55f, unit * 0.01f)
                fogBands(c, w, h)
            }
            "moon" -> {
                stars(c, w, h, if (small) 18 else 30, 3)
                moon(c, ax, ay, unit * 0.14f)
            }
            "partn" -> {
                stars(c, w, h, if (small) 12 else 20, 4)
                moon(c, ax - unit * 0.1f, ay - unit * 0.04f, unit * 0.12f)
                cloud(c, ax + unit * 0.04f, ay + unit * 0.14f, big, Color.parseColor("#C9D3EA"), Color.parseColor("#7C89A8"), 0.95f, 0f)
            }
            else -> {
                sun(c, ax, ay, unit * 0.15f)
            }
        }

        // kilau halus di sisi atas + pinggir tipis
        val gl = paint()
        gl.shader = LinearGradient(0f, 0f, 0f, H * 0.5f, Color.argb(46, 255, 255, 255), Color.argb(0, 255, 255, 255), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, W, H * 0.5f, gl)
        // bayangan bawah agar teks putih terbaca
        val sh = paint()
        sh.shader = LinearGradient(0f, H * 0.45f, 0f, H, Color.argb(0, 0, 0, 0), Color.argb(58, 0, 0, 0), Shader.TileMode.CLAMP)
        c.drawRect(0f, H * 0.45f, W, H, sh)

        // potong sudut membulat (tepi halus)
        val outside = Path()
        outside.addRoundRect(RectF(0f, 0f, W, H), radius, radius, Path.Direction.CW)
        outside.fillType = Path.FillType.INVERSE_WINDING
        val clear = paint()
        clear.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        c.drawPath(outside, clear)

        val edge = paint()
        edge.style = Paint.Style.STROKE
        edge.strokeWidth = 2f
        edge.color = Color.argb(70, 255, 255, 255)
        c.drawRoundRect(RectF(1f, 1f, W - 1f, H - 1f), radius, radius, edge)
        return bmp
    }
}
