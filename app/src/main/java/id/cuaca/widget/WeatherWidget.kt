package id.cuaca.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/** Widget layar utama 4x2: suhu, kondisi, kota pertama dari aplikasi, dengan latar bergambar sesuai cuaca. */
open class WeatherWidget : AppWidgetProvider() {

    data class Wx(val temp: Int, val code: Int, val day: Boolean, val hi: Int, val lo: Int, val city: String)

    protected open val small: Boolean get() = false

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        val isSmall = small
        Thread {
            try {
                val data = try { fetch(context) } catch (e: Exception) { loadCache(context) }
                for (id in ids) {
                    manager.updateAppWidget(id, build(context, manager, id, data, isSmall))
                }
            } catch (e: Exception) {
                // abaikan, widget tetap menampilkan tampilan sebelumnya
            } finally {
                pending.finish()
            }
        }.start()
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, newOptions: Bundle) {
        onUpdate(context, manager, intArrayOf(id))
    }

    companion object {
        fun refreshAll(ctx: Context) {
            val m = AppWidgetManager.getInstance(ctx)
            val classes = listOf(WeatherWidget::class.java, WeatherWidgetSmall::class.java)
            for (cls in classes) {
                val ids = m.getAppWidgetIds(ComponentName(ctx, cls))
                if (ids.isNotEmpty()) {
                    val i = Intent(ctx, cls)
                        .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    ctx.sendBroadcast(i)
                }
            }
        }

        private fun settings(ctx: Context): JSONObject {
            val sp = ctx.getSharedPreferences("cuaca", Context.MODE_PRIVATE)
            return try { JSONObject(sp.getString("settings", null) ?: "{}") } catch (e: Exception) { JSONObject() }
        }

        private fun lang(ctx: Context): String {
            val l = settings(ctx).optString("lang", "")
            val ok = listOf("id", "en", "ms", "es", "zh", "ja")
            if (ok.contains(l)) return l
            val sys = Locale.getDefault().language
            return if (ok.contains(sys)) sys else "en"
        }

        private fun fetch(ctx: Context): Wx {
            val sp = ctx.getSharedPreferences("cuaca", Context.MODE_PRIVATE)
            val s = settings(ctx)
            val cities = s.optJSONArray("cities")
            if (cities == null || cities.length() == 0) throw IllegalStateException("no city")
            val c = cities.getJSONObject(0)
            val unit = s.optString("unit", "C")
            val lat = c.getDouble("lat")
            val lon = c.getDouble("lon")
            val url = URL(
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                    "&current=temperature_2m,weather_code,is_day" +
                    "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1"
            )
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            val body = try { conn.inputStream.bufferedReader().use { it.readText() } } finally { conn.disconnect() }
            val j = JSONObject(body)
            val cur = j.getJSONObject("current")
            val d = j.getJSONObject("daily")
            fun conv(v: Double): Int = Math.round(if (unit == "F") v * 9 / 5 + 32 else v).toInt()
            val rawName = c.optString("name")
            val name = if (rawName == "Lokasi saya") myLoc(lang(ctx)) else rawName.substringBefore(',')
            val w = Wx(
                conv(cur.getDouble("temperature_2m")),
                cur.getInt("weather_code"),
                cur.getInt("is_day") == 1,
                conv(d.getJSONArray("temperature_2m_max").getDouble(0)),
                conv(d.getJSONArray("temperature_2m_min").getDouble(0)),
                name
            )
            sp.edit().putString(
                "last",
                JSONObject().put("t", w.temp).put("c", w.code).put("d", w.day).put("h", w.hi).put("l", w.lo).put("n", w.city).toString()
            ).apply()
            return w
        }

        private fun loadCache(ctx: Context): Wx? {
            val raw = ctx.getSharedPreferences("cuaca", Context.MODE_PRIVATE).getString("last", null) ?: return null
            return try {
                val o = JSONObject(raw)
                Wx(o.getInt("t"), o.getInt("c"), o.getBoolean("d"), o.getInt("h"), o.getInt("l"), o.getString("n"))
            } catch (e: Exception) { null }
        }

        private fun kind(c: Int, day: Boolean): String = when {
            c == 0 -> if (day) "sun" else "moon"
            c == 1 || c == 2 -> if (day) "part" else "partn"
            c == 3 -> "cloud"
            c == 45 || c == 48 -> "fog"
            c in 51..57 || c in 61..67 || c in 80..82 -> "rain"
            c in 71..77 || c == 85 || c == 86 -> "snow"
            else -> "storm"
        }

        private val LABELS = mapOf(
            "id" to arrayOf("Cerah", "Cerah berawan", "Berawan sebagian", "Mendung", "Berkabut", "Gerimis", "Hujan ringan", "Hujan sedang", "Hujan lebat", "Salju", "Hujan lokal", "Hujan deras", "Badai petir"),
            "en" to arrayOf("Clear", "Mostly clear", "Partly cloudy", "Overcast", "Foggy", "Drizzle", "Light rain", "Moderate rain", "Heavy rain", "Snow", "Showers", "Heavy showers", "Thunderstorm"),
            "ms" to arrayOf("Cerah", "Cerah berawan", "Separa berawan", "Mendung", "Berkabus", "Renyai-renyai", "Hujan ringan", "Hujan sederhana", "Hujan lebat", "Salji", "Hujan kawasan", "Hujan lebat", "Ribut petir"),
            "es" to arrayOf("Despejado", "Mayormente despejado", "Parcialmente nublado", "Nublado", "Niebla", "Llovizna", "Lluvia ligera", "Lluvia moderada", "Lluvia intensa", "Nieve", "Chubascos", "Chubascos fuertes", "Tormenta"),
            "zh" to arrayOf("晴", "大致晴朗", "多云", "阴", "雾", "毛毛雨", "小雨", "中雨", "大雨", "雪", "阵雨", "强阵雨", "雷暴"),
            "ja" to arrayOf("快晴", "晴れ時々曇り", "一部曇り", "曇り", "霧", "霧雨", "弱い雨", "雨", "強い雨", "雪", "にわか雨", "激しいにわか雨", "雷雨")
        )

        private val OPEN = mapOf(
            "id" to "Buka aplikasi", "en" to "Open the app", "ms" to "Buka aplikasi",
            "es" to "Abre la app", "zh" to "请打开应用", "ja" to "アプリを開く"
        )

        private fun myLoc(l: String) = when (l) {
            "id", "ms" -> "Lokasi saya"; "es" -> "Mi ubicación"; "zh" -> "我的位置"; "ja" -> "現在地"; else -> "My location"
        }

        private fun labelIdx(c: Int): Int = when {
            c == 0 -> 0
            c == 1 -> 1
            c == 2 -> 2
            c == 3 -> 3
            c == 45 || c == 48 -> 4
            c in 51..57 -> 5
            c == 61 || c == 66 -> 6
            c == 63 || c == 67 -> 7
            c == 65 -> 8
            c in 71..77 || c == 85 || c == 86 -> 9
            c == 80 || c == 81 -> 10
            c == 82 -> 11
            else -> 12
        }

        private fun build(ctx: Context, m: AppWidgetManager, id: Int, w: Wx?, small: Boolean): RemoteViews {
            val v = RemoteViews(ctx.packageName, if (small) R.layout.widget_small else R.layout.widget_weather)
            val lg = lang(ctx)
            val dens = ctx.resources.displayMetrics.density
            val o = m.getAppWidgetOptions(id)
            var wdp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            var hdp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            if (wdp <= 0) wdp = if (small) 110 else 250
            if (hdp <= 0) hdp = 110
            var wpx = (wdp * dens).toInt()
            var hpx = (hdp * dens).toInt()
            val maxSide = 560
            val sc = maxSide.toFloat() / Math.max(wpx, hpx).toFloat()
            if (sc < 1f) {
                wpx = (wpx * sc).toInt()
                hpx = (hpx * sc).toInt()
            }
            wpx = Math.max(wpx, 120)
            hpx = Math.max(hpx, 120)
            val radius = Math.min(wpx, hpx) * 0.2f

            if (w != null) {
                val k = kind(w.code, w.day)
                val labels = LABELS[lg] ?: LABELS["en"]!!
                v.setImageViewBitmap(R.id.bg, WidgetArt.render(wpx, hpx, k, w.day, radius, small))
                v.setTextViewText(R.id.temp, "${w.temp}°")
                v.setTextViewText(R.id.cond, labels[labelIdx(w.code)])
                v.setTextViewText(R.id.city, w.city)
                v.setTextViewText(R.id.hl, "${w.hi}° / ${w.lo}°")
            } else {
                v.setImageViewBitmap(R.id.bg, WidgetArt.render(wpx, hpx, "part", true, radius, small))
                v.setTextViewText(R.id.temp, "--°")
                v.setTextViewText(R.id.cond, OPEN[lg] ?: "Open the app")
                v.setTextViewText(R.id.city, "")
                v.setTextViewText(R.id.hl, "")
            }
            val pi = PendingIntent.getActivity(
                ctx, 0, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            v.setOnClickPendingIntent(R.id.root, pi)
            return v
        }
    }
}

/** Widget 2x2: versi kotak dari widget cuaca. */
class WeatherWidgetSmall : WeatherWidget() {
    override val small: Boolean get() = true
}
