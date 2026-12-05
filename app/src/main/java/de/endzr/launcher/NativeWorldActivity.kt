package de.endzr.launcher

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.max

class NativeWorldActivity : Activity() {
    companion object {
        init { System.loadLibrary("endzr_rust") }
    }
    private external fun nativeHeight(seed: Long, x: Int, z: Int): Int
    private external fun nativeBlock(seed: Long, x: Int, y: Int, z: Int): Int

    private var playerX = 0
    private var playerZ = 0
    private val seed = 20261205L
    private lateinit var world: WorldView
    private lateinit var position: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 14, 22)
        window.navigationBarColor = Color.rgb(9, 14, 22)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(9, 14, 22))
            setPadding(12, 12, 12, 12)
        }
        val title = TextView(this).apply {
            text = "ENDZR • RUST VOXEL WORLD"
            textSize = 19f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(-1, 48))
        position = TextView(this).apply {
            text = "Position: 0, 0"; textSize = 13f
            setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
        }
        root.addView(position, LinearLayout.LayoutParams(-1, 32))
        world = WorldView()
        root.addView(world, LinearLayout.LayoutParams(-1, 0, 1f))
        val hint = TextView(this).apply {
            text = "Erkunde deine prozedural erzeugte Rust-Welt."
            setTextColor(Color.LTGRAY); textSize = 12f; gravity = Gravity.CENTER
        }
        root.addView(hint, LinearLayout.LayoutParams(-1, 32))
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
        }
        controls.addView(moveRow("↑") { move(0, -1) })
        controls.addView(LinearLayout(this).apply {
            gravity = Gravity.CENTER
            addView(makeButton("←") { move(-1, 0) })
            addView(makeButton("↓") { move(0, 1) })
            addView(makeButton("→") { move(1, 0) })
        })
        root.addView(controls)
        val back = Button(this).apply { text = "Zurück zum Launcher"; setOnClickListener { finish() } }
        root.addView(back, LinearLayout.LayoutParams(-1, 48))
        setContentView(root)
    }

    private fun moveRow(label: String, action: () -> Unit) {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
        row.addView(makeButton(label, action))
        (findViewById<View>(android.R.id.content) as? LinearLayout)?.addView(row)
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label; textSize = 20f; isAllCaps = false
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(88, 58).apply { setMargins(5, 3, 5, 3) }
    }

    private fun move(dx: Int, dz: Int) {
        playerX += dx; playerZ += dz
        position.text = "Position: $playerX, $playerZ • Höhe: ${nativeHeight(seed, playerX, playerZ)}"
        world.invalidate()
    }

    private inner class WorldView : View(this@NativeWorldActivity) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val radius = 8
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawColor(Color.rgb(117, 177, 220))
            val tileW = max(18f, width / 18f)
            val tileH = tileW * .48f
            val centerX = width / 2f
            val centerY = height * .48f
            val viewRadius = 8
            for (z in -viewRadius..viewRadius) for (x in -viewRadius..viewRadius) {
                val wx = playerX + x
                val wz = playerZ + z
                val h = nativeHeight(seed, wx, wz)
                val sx = centerX + (x - z) * tileW * .5f
                val sy = centerY + (x + z) * tileH * .5f - (h - 25) * 2.2f
                val top = Path().apply {
                    moveTo(sx, sy - tileH / 2); lineTo(sx + tileW / 2, sy)
                    lineTo(sx, sy + tileH / 2); lineTo(sx - tileW / 2, sy); close()
                }
                val block = nativeBlock(seed, wx, h, wz)
                paint.color = when (block) {
                    1 -> Color.rgb(83 + ((wx * 13 + wz * 7) and 15), 155, 72)
                    2 -> Color.rgb(126, 91, 58)
                    3 -> Color.rgb(112, 119, 128)
                    else -> Color.rgb(60, 125, 185)
                }
                canvas.drawPath(top, paint)
                paint.color = Color.argb(55, 0, 0, 0); paint.style = Paint.Style.STROKE; paint.strokeWidth = 1f
                canvas.drawPath(top, paint); paint.style = Paint.Style.FILL
            }
            paint.color = Color.WHITE; paint.textSize = 30f; paint.textAlign = Paint.Align.CENTER
            canvas.drawText("●", centerX, centerY + 5f, paint)
            paint.textSize = 12f
            canvas.drawText("Spieler", centerX, centerY + 25f, paint)
        }
    }
}
