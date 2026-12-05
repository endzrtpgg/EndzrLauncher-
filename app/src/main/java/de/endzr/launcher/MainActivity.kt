package de.endzr.launcher

import android.app.Activity
import android.os.Bundle
import android.view.WindowInsets
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 13, 22)
    private val panel = Color.rgb(22, 28, 43)
    private val muted = Color.rgb(157, 169, 190)
    private val accent = Color.rgb(112, 93, 255)
    private lateinit var content: LinearLayout

    companion object {
        init { try { System.loadLibrary("endzr_rust") } catch (_: Throwable) {} }
    }
    private external fun rustStatus(): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = Color.rgb(5, 7, 12)
        window.decorView.setOnApplyWindowInsetsListener { view, insets ->
            val top = if (android.os.Build.VERSION.SDK_INT >= 30) insets.getInsets(WindowInsets.Type.statusBars()).top else insets.systemWindowInsetTop
            val bottom = if (android.os.Build.VERSION.SDK_INT >= 30) insets.getInsets(WindowInsets.Type.navigationBars()).bottom else insets.systemWindowInsetBottom
            view.setPadding(0, top, 0, bottom)
            insets
        }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(14), dp(22), dp(12))
        }
        header.addView(ImageView(this).apply {
            setImageResource(R.drawable.endzr_logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }, LinearLayout.LayoutParams(dp(54), dp(54)).apply { rightMargin = dp(13) })
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(TextView(this).apply {
            text = "ENDZR"; textSize = 29f; letterSpacing = .13f
            setTypeface(null, Typeface.BOLD); setTextColor(Color.WHITE)
        })
        brand.addView(TextView(this).apply {
            text = "MINECRAFT JAVA  •  ANDROID"; textSize = 10f; letterSpacing = .12f; setTextColor(muted)
        })
        header.addView(brand)
        root.addView(header)
        val scroll = ScrollView(this).apply { isFillViewport = true }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(4), dp(18), dp(22)) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(dp(4), dp(9), dp(4), dp(9)); setBackgroundColor(Color.rgb(15, 19, 30))
        }
        listOf("Start", "Mods", "Modpacks", "Dateien", "Controls", "Mehr").forEach { label ->
            nav.addView(TextView(this).apply {
                text = label; gravity = Gravity.CENTER; textSize = 10f
                setTextColor(Color.WHITE); setPadding(dp(3), dp(12), dp(3), dp(12))
                setOnClickListener { if (label == "Mehr") showMore() else showPage(label) }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(nav)
        setContentView(root)
        showPage("Start")
    }

    private fun showPage(page: String) {
        content.removeAllViews()
        when (page) {
            "Start" -> home()
            "Mods" -> browser("mod", "Mods", "Suche nach Minecraft-Mods")
            "Modpacks" -> browser("modpack", "Modpacks", "Finde dein nächstes Modpack")
            "Texturepacks" -> browser("resourcepack", "Texturepacks", "Ressourcenpakete entdecken")
            "Shader" -> browser("shader", "Shader", "Shader-Pakete entdecken")
            "Konto" -> account()
            "Einstellungen" -> settings()
            else -> content.addView(info("Dieser Bereich wird gerade aufgebaut."))
        }
    }

    private fun home() {
        title("Dein Minecraft. Dein Endzr.")
        val hero = card()
        hero.addView(label("DEIN JAVA-ABENTEUER", 10f, Color.rgb(184, 176, 255)))
        hero.addView(label("Alles an einem Ort.", 25f, Color.WHITE, true))
        hero.addView(label("Entdecke Mods, Modpacks, Texturepacks und Shader für Minecraft Java.", 13f, muted))
        content.addView(hero)
        section("ENTDECKEN")
        feature("Mods", "Erweitere dein Spiel mit Mods") { showPage("Mods") }
        feature("Modpacks", "Viele Mods als fertiges Paket") { showPage("Modpacks") }
        feature("Texturepacks", "Verändere den Look deiner Welt") { showPage("Texturepacks") }
        feature("Shader", "Neue Licht- und Grafikeffekte") { showPage("Shader") }
        section("DEIN LAUNCHER")
        val versionCard = card()
        versionCard.addView(label("SPIELVERSIONEN", 10f, muted))
        val versionStatus = label("Minecraft-Versionen werden geladen …", 14f, Color.WHITE)
        versionCard.addView(versionStatus)
        content.addView(versionCard)
        loadVersionCount(versionStatus)
        content.addView(label("Microsoft-Anmeldung und Minecraft-Spielstart werden als nächste Funktionen ergänzt.", 12f, Color.rgb(235, 196, 103)))
    }

    private fun browser(type: String, heading: String, subtitle: String) {
        title(heading)
        content.addView(label(subtitle, 13f, muted))
        val search = EditText(this).apply {
            hint = "Suchbegriff eingeben …"; textSize = 14f; isSingleLine = true
            setTextColor(Color.WHITE); setHintTextColor(muted); setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(panel, 12)
        }
        content.addView(search)
        val button = Button(this).apply {
            text = "Auf Modrinth suchen"; isAllCaps = false; textSize = 14f; setTextColor(Color.WHITE)
            background = rounded(accent, 12)
        }
        content.addView(button, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(10) })
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(14), 0, 0) }
        content.addView(results)
        results.addView(info("Die Suche nutzt Modrinth. Gib einen Begriff ein und starte die Suche."))
        button.setOnClickListener {
            val term = search.text.toString().trim()
            if (term.isEmpty()) Toast.makeText(this, "Bitte gib einen Suchbegriff ein.", Toast.LENGTH_SHORT).show()
            else {
                results.removeAllViews()
                results.addView(info("Suche auf Modrinth …"))
                searchModrinth(type, term, results)
            }
        }
    }

    private fun searchModrinth(type: String, query: String, target: LinearLayout) {
        thread {
            try {
                val q = URLEncoder.encode(query, "UTF-8")
                val facets = URLEncoder.encode("""[["project_type:$type"]]""", "UTF-8")
                val url = URL("https://api.modrinth.com/v2/search?query=$q&facets=$facets&limit=20")
                val raw = url.openConnection().apply {
                    connectTimeout = 12000; readTimeout = 12000
                    setRequestProperty("User-Agent", "EndzrLauncher/0.2.0 (Android)")
                }.getInputStream().bufferedReader().use { it.readText() }
                val hits = JSONObject(raw).getJSONArray("hits")
                runOnUiThread {
                    target.removeAllViews()
                    if (hits.length() == 0) target.addView(info("Keine Ergebnisse gefunden."))
                    for (i in 0 until hits.length()) {
                        val item = hits.getJSONObject(i)
                        val c = card()
                        c.addView(label(item.optString("title", "Unbenanntes Projekt"), 16f, Color.WHITE, true))
                        c.addView(label(item.optString("description", ""), 12f, muted))
                        c.addView(label("Modrinth • " + item.optInt("downloads") + " Downloads", 10f, Color.rgb(184, 176, 255)))
                        target.addView(c)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    target.removeAllViews()
                    target.addView(info("Suche fehlgeschlagen: " + (e.message ?: "Verbindung prüfen")))
                }
            }
        }
    }

    private fun showMore() {
        content.removeAllViews()
        title("Mehr entdecken")
        feature("Texturepacks", "Ressourcenpakete suchen") { showPage("Texturepacks") }
        feature("Shader", "Shader-Pakete suchen") { showPage("Shader") }
        feature("Konto", "Kontostatus und Anmeldung") { showPage("Konto") }
        feature("Einstellungen", "Launcher-Informationen") { showPage("Einstellungen") }
    }

    private fun account() {
        title("Konto")
        val c = card()
        c.addView(label("MICROSOFT-KONTO", 10f, Color.rgb(184, 176, 255)))
        c.addView(label("Noch nicht angemeldet", 20f, Color.WHITE, true))
        c.addView(label("Die sichere Microsoft-Anmeldung ist noch nicht eingebaut. Bitte gib hier keine Zugangsdaten ein.", 13f, muted))
        content.addView(c)
    }

    private fun settings() {
        title("Einstellungen")
        val c = card()
        c.addView(label("ENDZR LAUNCHER", 10f, Color.rgb(184, 176, 255)))
        c.addView(label("Version 0.2.0 • Android", 17f, Color.WHITE, true))
        c.addView(label("Modrinth-Suche ist verfügbar. Installieren von Inhalten, Microsoft-Login und Minecraft-Spielstart folgen noch.", 13f, muted))
        content.addView(c)
        val rust = try { rustStatus() } catch (_: Throwable) { "nicht verfügbar" }
        content.addView(info("Rust-Kern: $rust"))
    }

    private fun feature(name: String, description: String, click: () -> Unit) {
        val c = card()
        c.orientation = LinearLayout.HORIZONTAL
        c.gravity = Gravity.CENTER_VERTICAL
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(label(name, 16f, Color.WHITE, true))
        texts.addView(label(description, 12f, muted))
        c.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        c.addView(label("›", 28f, Color.rgb(184, 176, 255)))
        c.setOnClickListener { click() }
        content.addView(c)
    }

    private fun title(value: String) {
        content.addView(label(value, 25f, Color.WHITE, true).apply { setPadding(dp(2), dp(8), 0, dp(14)) })
    }
    private fun section(value: String) {
        content.addView(label(value, 10f, muted, true).apply {
            letterSpacing = .14f; setPadding(dp(3), dp(20), 0, dp(9))
        })
    }
    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(15), dp(16), dp(15))
        background = rounded(panel, 16)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
    }
    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(3))
        }
    private fun info(value: String) = label(value, 12f, muted).apply { setPadding(dp(4), dp(10), dp(4), dp(10)) }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun loadVersionCount(target: TextView) {
        thread {
            try {
                val raw = URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")
                    .openConnection().apply { connectTimeout = 10000; readTimeout = 10000 }
                    .getInputStream().bufferedReader().use { it.readText() }
                val versions = JSONObject(raw).getJSONArray("versions")
                var releases = 0
                for (i in 0 until versions.length()) if (versions.getJSONObject(i).optString("type") == "release") releases++
                runOnUiThread { target.text = "$releases offizielle Release-Versionen verfügbar." }
            } catch (_: Exception) {
                runOnUiThread { target.text = "Versionsliste derzeit nicht erreichbar." }
            }
        }
    }
}
