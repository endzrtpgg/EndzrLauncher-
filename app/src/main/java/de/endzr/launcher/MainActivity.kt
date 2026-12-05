package de.endzr.launcher

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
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
    private var currentPage = "Start"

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
        currentPage = page
        content.removeAllViews()
        when (page) {
            "Start" -> home()
            "Mods" -> browser("mod", "Mods", "Suche nach Minecraft-Mods")
            "Modpacks" -> browser("modpack", "Modpacks", "Finde dein nächstes Modpack")
            "Texturepacks" -> browser("resourcepack", "Texturepacks", "Ressourcenpakete entdecken")
            "Shader" -> browser("shader", "Shader", "Shader-Pakete entdecken")
            "Konto" -> account()
            "Einstellungen" -> settings()
            "Dateien" -> filesPage()
            "Controls" -> controlsPage()
            "Maus" -> mousePage()
            else -> content.addView(info("Dieser Bereich wird gerade aufgebaut."))
        }
    }

    private fun home() {
        title("Dein Minecraft. Dein Endzr.")
        val hero = card()
        hero.background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(70, 42, 145), Color.rgb(29, 34, 65))).apply { cornerRadius = dp(22).toFloat() }
        hero.addView(label("ENDZR  /  JAVA LAUNCHER", 10f, Color.rgb(220, 207, 255)))
        hero.addView(label("Dein nächstes Abenteuer.", 27f, Color.WHITE, true))
        hero.addView(label("Mods entdecken. Profile verwalten. Deine Instanz vorbereiten.", 13f, Color.rgb(222, 220, 242)))
        content.addView(hero)
        section("ENTDECKEN")
        feature("Mods", "Erweitere dein Spiel mit Mods") { showPage("Mods") }
        feature("Modpacks", "Viele Mods als fertiges Paket") { showPage("Modpacks") }
        feature("Texturepacks", "Verändere den Look deiner Welt") { showPage("Texturepacks") }
        feature("Shader", "Neue Licht- und Grafikeffekte") { showPage("Shader") }
        section("DEIN LAUNCHER")
        val versionCard = card()
        versionCard.addView(label("SPIELVERSION AUSWÄHLEN", 10f, muted))
        val versionStatus = label("Offizielle Versionen werden geladen …", 12f, muted)
        versionCard.addView(versionStatus)
        val versionSpinner = Spinner(this)
        versionCard.addView(versionSpinner, LinearLayout.LayoutParams(-1, dp(50)))
        content.addView(versionCard)
        loadVersionList(versionSpinner, versionStatus)
        val play = Button(this).apply {
            text = "MINECRAFT STARTEN"; isAllCaps = false; textSize = 15f
            setTextColor(Color.WHITE); background = rounded(Color.rgb(75, 65, 110), 14)
            isEnabled = false
        }
        content.addView(play, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(12) })
        content.addView(info("Spielstart ist noch gesperrt: Microsoft-Konto, Java-Laufzeit und Minecraft-Client fehlen noch."))
        feature("Endzr Rust-Welt spielen", "Eigene Voxel-Welt direkt auf Android erkunden") { startActivity(Intent(this, NativeWorldActivity::class.java)) }
        feature("Maus & Zeiger", "Größe und Sichtbarkeit einstellen") { showPage("Maus") }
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
                        val get = Button(this).apply {
                            text = if (type == "modpack") "Modpack herunterladen" else "Herunterladen"
                            isAllCaps = false
                            setTextColor(Color.WHITE)
                            background = rounded(accent, 10)
                            setOnClickListener { downloadLatest(type, item.optString("project_id"), item.optString("title", "download"), target) }
                        }
                        c.addView(get, LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(8) })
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
        feature("Dateien", "Instanzen, Mods, Shader und Texturepacks") { showPage("Dateien") }
        feature("Mojo Controls", "Dein Mojo-JSON-Profil importieren") { showPage("Controls") }
    }


    private fun instanceRoot(): File {
        val root = File(getExternalFilesDir(null), "Endzr/instances/default")
        listOf("mods", "resourcepacks", "shaderpacks", "config", "saves").forEach { File(root, it).mkdirs() }
        return root
    }

    private fun downloadLatest(type: String, projectId: String, projectName: String, target: LinearLayout) {
        if (projectId.isBlank()) return
        val status = info("Lade Version für " + projectName + " …")
        target.addView(status)
        thread {
            try {
                val versionsUrl = URL("https://api.modrinth.com/v2/project/" + projectId + "/version")
                val raw = versionsUrl.openConnection().apply {
                    connectTimeout = 15000; readTimeout = 20000
                    setRequestProperty("User-Agent", "EndzrLauncher/0.3.0")
                }.getInputStream().bufferedReader().use { it.readText() }
                val versions = org.json.JSONArray(raw)
                if (versions.length() == 0) throw Exception("Keine veröffentlichte Version gefunden")
                val version = versions.getJSONObject(0)
                val files = version.getJSONArray("files")
                var chosen: JSONObject? = null
                for (i in 0 until files.length()) {
                    val f = files.getJSONObject(i)
                    if (f.optBoolean("primary")) { chosen = f; break }
                }
                if (chosen == null && files.length() > 0) chosen = files.getJSONObject(0)
                val file = chosen ?: throw Exception("Keine Download-Datei vorhanden")
                val fileUrl = file.getString("url")
                val filename = file.optString("filename", projectId + ".jar")
                val root = instanceRoot()
                val folder = when (type) {
                    "mod" -> File(root, "mods")
                    "resourcepack" -> File(root, "resourcepacks")
                    "shader" -> File(root, "shaderpacks")
                    "modpack" -> File(File(getExternalFilesDir(null), "Endzr/downloads"), "modpacks")
                    else -> File(root, "mods")
                }
                folder.mkdirs()
                val output = File(folder, filename)
                URL(fileUrl).openConnection().apply {
                    connectTimeout = 15000; readTimeout = 60000
                    setRequestProperty("User-Agent", "EndzrLauncher/0.3.0")
                }.getInputStream().use { input ->
                    FileOutputStream(output).use { out -> input.copyTo(out) }
                }
                runOnUiThread {
                    status.text = "Gespeichert: " + output.name + "\n" + output.absolutePath
                    Toast.makeText(this, "Download abgeschlossen", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread { status.text = "Download fehlgeschlagen: " + (e.message ?: "Verbindung prüfen") }
            }
        }
    }

    private fun filesPage() {
        title("Dateien & Instanzen")
        val root = instanceRoot()
        val endzr = File(getExternalFilesDir(null), "Endzr")
        content.addView(info("Endzr speichert Dateien in seinem eigenen, von Android verwalteten Bereich."))
        content.addView(label(endzr.absolutePath, 10f, muted))
        feature("Instanz: default", "Minecraft-Dateien und Einstellungen") { showFolder(root) }
        listOf("mods", "resourcepacks", "shaderpacks", "config", "saves").forEach { name ->
            feature(name, (File(root, name).listFiles()?.size ?: 0).toString() + " Dateien") { showFolder(File(root, name)) }
        }
        feature("Heruntergeladene Modpacks", "MRPACK-Dateien ansehen") {
            showFolder(File(File(getExternalFilesDir(null), "Endzr/downloads"), "modpacks"))
        }
        feature("Mojo-Controls", "JSON-Datei importieren") { showPage("Controls") }
    }

    private fun showFolder(folder: File) {
        content.removeAllViews()
        title(folder.name)
        content.addView(label(folder.absolutePath, 10f, muted))
        val entries = folder.listFiles()?.sortedBy { it.name } ?: emptyList()
        if (entries.isEmpty()) content.addView(info("Dieser Ordner ist leer."))
        entries.forEach { entry ->
            feature((if (entry.isDirectory) "📁 " else "📄 ") + entry.name, if (entry.isDirectory) "Ordner öffnen" else entry.length().toString() + " Bytes") {
                if (entry.isDirectory) showFolder(entry)
                else Toast.makeText(this, entry.absolutePath, Toast.LENGTH_LONG).show()
            }
        }
        feature("Zurück zu Dateien", "Ordnerübersicht") { showPage("Dateien") }
    }

    private fun controlsPage() {
        title("Mojo Controls")
        content.addView(info("Importiere dein Mojo-JSON-Profil. Endzr erkennt mControlDataList und mJoystickDataList und bewahrt die Datei auf."))
        val importButton = Button(this).apply {
            text = "Mojo-Profil importieren"; isAllCaps = false
            setTextColor(Color.WHITE); background = rounded(accent, 12)
            setOnClickListener {
                val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE); type = "application/json"
                }
                startActivityForResult(pick, 4102)
            }
        }
        content.addView(importButton, LinearLayout.LayoutParams(-1, dp(48)))
        val saved = File(filesDir, "controls/active-mojo.json")
        if (saved.exists()) {
            try {
                val json = JSONObject(saved.readText())
                val count = json.optJSONArray("mControlDataList")?.length() ?: 0
                val sticks = json.optJSONArray("mJoystickDataList")?.length() ?: 0
                val box = card()
                box.addView(label("AKTIVES PROFIL", 10f, Color.rgb(184, 176, 255)))
                box.addView(label("Mojo • Version " + json.optInt("version"), 18f, Color.WHITE, true))
                box.addView(label(count.toString() + " Controls • " + sticks.toString() + " Joysticks", 13f, muted))
                content.addView(box)
            } catch (_: Exception) { content.addView(info("Profil konnte nicht gelesen werden.")) }
        } else content.addView(info("Noch kein Mojo-Profil importiert."))
        content.addView(info("Die Datei wird importiert und erkannt. Das Live-Overlay und die Weitergabe von Touch-Eingaben an Minecraft fehlen noch."))
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 4102 && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            try {
                val raw = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                val json = JSONObject(raw)
                if (!json.has("mControlDataList")) {
                    Toast.makeText(this, "Keine erkannte Mojo-JSON-Datei.", Toast.LENGTH_LONG).show()
                    return
                }
                val dir = File(filesDir, "controls").apply { mkdirs() }
                File(dir, "active-mojo.json").writeText(raw)
                Toast.makeText(this, "Mojo-Profil importiert", Toast.LENGTH_SHORT).show()
                showPage("Controls")
            } catch (e: Exception) {
                Toast.makeText(this, "Import fehlgeschlagen: " + (e.message ?: "Datei prüfen"), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun mousePage() {
        title("Maus & Zeiger")
        content.addView(info("Stelle die Größe des Endzr-Mauszeigers ein. 0 blendet die Vorschau aus, 100 ist die größte Größe."))
        val prefs = getSharedPreferences("endzr_settings", MODE_PRIVATE)
        val current = prefs.getInt("mouse_size", 50)
        val panelCard = card()
        panelCard.addView(label("ZEIGERGRÖSSE", 10f, Color.rgb(184, 176, 255)))
        val value = label("$current / 100", 23f, Color.WHITE, true)
        panelCard.addView(value)
        val preview = TextView(this).apply {
            text = "➤"
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            textSize = current.coerceAtLeast(0) * 0.55f + 8f
            visibility = if (current == 0) android.view.View.INVISIBLE else android.view.View.VISIBLE
            background = rounded(Color.rgb(55, 45, 93), 16)
        }
        panelCard.addView(preview, LinearLayout.LayoutParams(-1, dp(100)).apply { topMargin = dp(8); bottomMargin = dp(10) })
        val slider = SeekBar(this).apply {
            max = 100
            progress = current
            progressTintList = android.content.res.ColorStateList.valueOf(Color.rgb(166, 139, 255))
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
        }
        panelCard.addView(slider)
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                value.text = "$progress / 100"
                preview.textSize = progress * 0.55f + 8f
                preview.visibility = if (progress == 0) android.view.View.INVISIBLE else android.view.View.VISIBLE
                if (fromUser) prefs.edit().putInt("mouse_size", progress).apply()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        content.addView(panelCard)
        content.addView(info("Die Einstellung wird gespeichert. Sie steuert derzeit die Launcher-Vorschau; ein Zeiger im Minecraft-Spiel benötigt noch die Eingabe-Integration."))
    }

    private fun account() {
        title("Microsoft-Konto")
        val c = card()
        c.addView(label("MICROSOFT-AUTHENTIFIZIERUNG", 10f, Color.rgb(184, 176, 255)))
        c.addView(label("Noch nicht verbunden", 20f, Color.WHITE, true))
        c.addView(label("Dein Microsoft-Konto wird hier später über das offizielle Microsoft-Anmeldefenster verbunden. Endzr fragt niemals nach deinem Microsoft-Passwort.", 13f, muted))
        c.addView(label("STATUS: CLIENT-ID FEHLT", 12f, Color.rgb(235, 196, 103)))
        content.addView(c)

        val flow = card()
        flow.addView(label("SO FUNKTIONIERT DIE ANMELDUNG", 10f, Color.rgb(184, 176, 255)))
        flow.addView(label("1. Microsoft-Anmeldung im Browser öffnen", 14f, Color.WHITE, true))
        flow.addView(label("2. Sicher zur Endzr-App zurückkehren", 12f, muted))
        flow.addView(label("3. Microsoft-, Xbox- und Minecraft-Token austauschen", 12f, muted))
        flow.addView(label("4. Sitzung verschlüsselt speichern und später erneuern", 12f, muted))
        content.addView(flow)

        val note = card()
        note.addView(label("WARUM IST DER BUTTON NOCH NICHT AKTIV?", 10f, Color.rgb(184, 176, 255)))
        note.addView(label("Mojo nutzt eine eigene öffentliche OAuth-Client-ID. Diese einfach für Endzr zu übernehmen wäre nicht verlässlich. Endzr braucht eine eigene, dafür zugelassene Client-ID und eine passende Rückleitungsadresse. Erst dann kann die Anmeldung sicher aktiviert werden.", 13f, muted))
        val source = TextView(this).apply {
            text = "Mojo-Anmeldecode ansehen"
            textSize = 13f
            setTextColor(Color.rgb(184, 176, 255))
            setPadding(0, dp(10), 0, dp(2))
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/MojoLauncher/MojoLauncher/tree/v3_openjdk/app_mojo/src/main/java/git/artdeell/mojo")))
            }
        }
        note.addView(source)
        content.addView(note)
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
        feature("Maus & Zeiger", "Größe 0–100") { showPage("Maus") }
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

    private fun loadVersionList(spinner: Spinner, target: TextView) {
        thread {
            try {
                val raw = URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")
                    .openConnection().apply { connectTimeout = 12000; readTimeout = 12000 }
                    .getInputStream().bufferedReader().use { it.readText() }
                val versions = JSONObject(raw).getJSONArray("versions")
                val releases = ArrayList<String>()
                for (i in 0 until versions.length()) {
                    val item = versions.getJSONObject(i)
                    if (item.optString("type") == "release") releases.add(item.optString("id"))
                }
                runOnUiThread {
                    if (releases.isEmpty()) {
                        target.text = "Keine Release-Versionen gefunden."
                        return@runOnUiThread
                    }
                    val prefs = getSharedPreferences("endzr_settings", MODE_PRIVATE)
                    val saved = prefs.getString("minecraft_version", releases.first()) ?: releases.first()
                    val selected = if (releases.contains(saved)) saved else releases.first()
                    val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, releases)
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinner.adapter = adapter
                    spinner.setSelection(releases.indexOf(selected))
                    spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                            prefs.edit().putString("minecraft_version", releases[position]).apply()
                            target.text = "Ausgewählt: ${releases[position]} • ${releases.size} Release-Versionen"
                        }
                        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { target.text = "Versionsliste konnte nicht geladen werden: ${e.message ?: "Verbindung prüfen"}" }
            }
        }
    }
}
