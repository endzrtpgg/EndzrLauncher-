package de.endzr.launcher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.*
import org.json.JSONObject
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var versions: Spinner

    companion object {
        init { try { System.loadLibrary("endzr_rust") } catch (_: Throwable) {} }
    }
    private external fun rustStatus(): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(Color.rgb(13, 17, 25))
        }
        root.addView(TextView(this).apply { text = "ENDZR"; textSize = 32f; setTextColor(Color.WHITE) })
        root.addView(TextView(this).apply { text = "MINECRAFT JAVA • ANDROID"; textSize = 12f; setTextColor(Color.LTGRAY) })
        root.addView(TextView(this).apply { text = "Spielversion"; textSize = 16f; setTextColor(Color.WHITE) })
        versions = Spinner(this)
        root.addView(versions)
        status = TextView(this).apply { textSize = 14f; setTextColor(Color.LTGRAY) }
        root.addView(status)
        root.addView(Button(this).apply { text = "Versionen laden"; setOnClickListener { loadVersions() } })
        root.addView(Button(this).apply { text = "Minecraft starten"; isEnabled = false })
        root.addView(TextView(this).apply {
            text = "Rust: " + try { rustStatus() } catch (_: Throwable) { "JNI noch nicht geladen" }
            textSize = 13f; setTextColor(Color.LTGRAY)
        })
        root.addView(TextView(this).apply {
            text = "Der Minecraft-Spielstart ist noch nicht implementiert."
            textSize = 13f; setTextColor(Color.YELLOW)
        })
        setContentView(root)
        loadVersions()
    }

    private fun loadVersions() {
        status.text = "Lade offizielles Versionsmanifest …"
        thread {
            try {
                val json = URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")
                    .openConnection().apply { connectTimeout = 10000; readTimeout = 10000 }
                    .getInputStream().bufferedReader().use { it.readText() }
                val array = JSONObject(json).getJSONArray("versions")
                val releases = mutableListOf<String>()
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    if (item.optString("type") == "release") releases.add(item.optString("id"))
                }
                runOnUiThread {
                    versions.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, releases)
                    status.text = "${releases.size} Release-Versionen gefunden."
                }
            } catch (e: Exception) {
                runOnUiThread { status.text = "Fehler beim Laden: ${e.message}" }
            }
        }
    }
}
