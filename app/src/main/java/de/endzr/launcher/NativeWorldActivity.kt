package de.endzr.launcher

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import kotlin.math.max
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class NativeWorldActivity : Activity() {
    companion object { init { System.loadLibrary("endzr_rust") }; private const val PORT = 28745 }
    private external fun nativeHeight(seed: Long, x: Int, z: Int): Int
    private external fun nativeBlock(seed: Long, x: Int, y: Int, z: Int): Int
    private var playerX = 0
    private var playerZ = 0
    private val seed = 20261205L
    private val playerId = UUID.randomUUID().toString().take(8)
    private lateinit var world: WorldView
    private lateinit var position: TextView
    private lateinit var status: TextView
    private val others = ConcurrentHashMap<String, Pair<Int, Int>>()
    private val peers = ConcurrentHashMap<String, Pair<InetAddress, Int>>()
    @Volatile private var socket: DatagramSocket? = null
    @Volatile private var host: InetAddress? = null
    @Volatile private var hosting = false
    @Volatile private var connected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9,14,22)
        window.navigationBarColor = Color.rgb(9,14,22)
        val root = LinearLayout(this).apply { orientation = 1; gravity = Gravity.CENTER; setBackgroundColor(Color.rgb(9,14,22)); setPadding(12,12,12,12) }
        root.addView(TextView(this).apply { text="ENDZR • RUST VOXEL WORLD"; textSize=19f; setTextColor(Color.WHITE); gravity=Gravity.CENTER }, LinearLayout.LayoutParams(-1,42))
        position = TextView(this).apply { text="Position: 0, 0"; setTextColor(Color.LTGRAY); gravity=Gravity.CENTER }
        root.addView(position, LinearLayout.LayoutParams(-1,28))
        val net = LinearLayout(this).apply { orientation=1; setPadding(8,4,8,4); setBackgroundColor(Color.rgb(22,30,45)) }
        status = TextView(this).apply { text="Multiplayer: offline • beide Geräte im selben WLAN"; textSize=11f; setTextColor(Color.LTGRAY); gravity=Gravity.CENTER }
        net.addView(status)
        net.addView(Button(this).apply { text="Welt hosten"; isAllCaps=false; setOnClickListener { startHost() } }, LinearLayout.LayoutParams(-1,42))
        val join = LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        val ip = EditText(this).apply { hint="Host-IP (z. B. 192.168.1.20)"; setSingleLine(true); setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY) }
        join.addView(ip, LinearLayout.LayoutParams(0,48,1f))
        join.addView(Button(this).apply { text="Beitreten"; isAllCaps=false; setOnClickListener { joinHost(ip.text.toString().trim()) } })
        net.addView(join); root.addView(net)
        world = WorldView()
        root.addView(world, LinearLayout.LayoutParams(-1,0,1f))
        root.addView(TextView(this).apply { text="Bewege dich: Position wird über WLAN geteilt."; textSize=11f; setTextColor(Color.LTGRAY); gravity=Gravity.CENTER }, LinearLayout.LayoutParams(-1,26))
        val controls=LinearLayout(this).apply { orientation=1; gravity=Gravity.CENTER }
        controls.addView(moveRow("↑") { move(0,-1) })
        controls.addView(LinearLayout(this).apply { gravity=Gravity.CENTER; addView(makeButton("←"){move(-1,0)}); addView(makeButton("↓"){move(0,1)}); addView(makeButton("→"){move(1,0)}) })
        root.addView(controls)
        root.addView(Button(this).apply { text="Zurück zum Launcher"; setOnClickListener { finish() } }, LinearLayout.LayoutParams(-1,44))
        setContentView(root)
    }

    private fun startHost() {
        if (socket != null) return
        Thread {
            try {
                val s=DatagramSocket(PORT); s.soTimeout=700; socket=s; hosting=true
                runOnUiThread { status.text="Host aktiv • UDP $PORT • WLAN-IP teilen" }
                val buf=ByteArray(512)
                while (!s.isClosed && hosting) try {
                    val p=DatagramPacket(buf,buf.size); s.receive(p)
                    val a=String(p.data,p.offset,p.length,Charsets.UTF_8).split("|")
                    if (a.size>=4 && (a[0]=="JOIN" || a[0]=="POS")) {
                        val id=a[1]; val x=a[2].toIntOrNull() ?: continue; val z=a[3].toIntOrNull() ?: continue
                        peers[p.address.hostAddress+":"+p.port]=Pair(p.address,p.port)
                        if (a[0]=="POS") others[id]=Pair(x,z)
                        send(s,p.address,p.port,"PLAYER|"+playerId+"|"+playerX+"|"+playerZ)
                        for ((oid,op) in others) send(s,p.address,p.port,"PLAYER|"+oid+"|"+op.first+"|"+op.second)
                        if (a[0]=="POS") broadcast(s,"PLAYER|"+id+"|"+x+"|"+z)
                        runOnUiThread { status.text="Host aktiv • "+peers.size+" Gerät(e)"; world.invalidate() }
                    }
                } catch (_:SocketTimeoutException) {}
            } catch(e:Exception) { runOnUiThread { status.text="Host-Fehler: "+(e.message ?: "Port belegt") }; stopNetwork() }
        }.start()
    }

    private fun joinHost(value:String) {
        if(value.isBlank()){ Toast.makeText(this,"Host-IP eingeben.",Toast.LENGTH_SHORT).show(); return }
        Thread {
            try {
                val address=InetAddress.getByName(value); val s=DatagramSocket(); s.soTimeout=1200
                socket=s; host=address; connected=true
                send(s,address,PORT,"JOIN|"+playerId+"|"+playerX+"|"+playerZ)
                runOnUiThread { status.text="Verbinde mit "+value+" …" }
                val buf=ByteArray(512)
                while(!s.isClosed && connected) try {
                    val p=DatagramPacket(buf,buf.size); s.receive(p)
                    val a=String(p.data,p.offset,p.length,Charsets.UTF_8).split("|")
                    if(a.size>=4 && a[0]=="PLAYER") {
                        val x=a[2].toIntOrNull() ?: continue; val z=a[3].toIntOrNull() ?: continue
                        if(a[1]!=playerId) others[a[1]]=Pair(x,z)
                        runOnUiThread { status.text="Verbunden • Spieler: "+(others.size+1); world.invalidate() }
                    }
                } catch(_:SocketTimeoutException) { send(s,address,PORT,"JOIN|"+playerId+"|"+playerX+"|"+playerZ) }
            } catch(e:Exception) { runOnUiThread { status.text="Verbindung fehlgeschlagen: "+(e.message ?: "IP prüfen") }; stopNetwork() }
        }.start()
    }

    private fun send(s:DatagramSocket,address:InetAddress,port:Int,msg:String) {
        try { val b=msg.toByteArray(Charsets.UTF_8); s.send(DatagramPacket(b,b.size,address,port)) } catch(_:Exception) {}
    }
    private fun broadcast(s:DatagramSocket,msg:String) { for(v in peers.values) send(s,v.first,v.second,msg) }
    private fun syncPosition() {
        if(hosting) socket?.let { broadcast(it,"PLAYER|"+playerId+"|"+playerX+"|"+playerZ) }
        else if(connected) { val a=host; val s=socket; if(a!=null && s!=null) send(s,a,PORT,"POS|"+playerId+"|"+playerX+"|"+playerZ) }
    }
    private fun stopNetwork() {
        hosting=false; connected=false; socket?.close(); socket=null
        peers.clear(); others.clear()
    }
    override fun onDestroy() { stopNetwork(); super.onDestroy() }

    private fun moveRow(label:String, action:()->Unit)=LinearLayout(this).apply { gravity=Gravity.CENTER; addView(makeButton(label,action)) }
    private fun makeButton(label:String,action:()->Unit)=Button(this).apply {
        text=label; textSize=20f; isAllCaps=false; setOnClickListener { action() }
        layoutParams=LinearLayout.LayoutParams(88,54).apply { setMargins(5,2,5,2) }
    }
    private fun move(dx:Int,dz:Int) {
        playerX+=dx; playerZ+=dz
        position.text="Position: "+playerX+", "+playerZ+" • Höhe: "+nativeHeight(seed,playerX,playerZ)
        syncPosition(); world.invalidate()
    }

    private inner class WorldView:View(this@NativeWorldActivity) {
        private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas:Canvas) {
            super.onDraw(canvas); canvas.drawColor(Color.rgb(117,177,220))
            val tw=max(18f,width/18f); val th=tw*.48f; val cx=width/2f; val cy=height*.48f
            for(z in -8..8) for(x in -8..8) {
                val wx=playerX+x; val wz=playerZ+z; val h=nativeHeight(seed,wx,wz)
                val sx=cx+(x-z)*tw*.5f; val sy=cy+(x+z)*th*.5f-(h-25)*2.2f
                val path=Path().apply { moveTo(sx,sy-th/2); lineTo(sx+tw/2,sy); lineTo(sx,sy+th/2); lineTo(sx-tw/2,sy); close() }
                paint.color=when(nativeBlock(seed,wx,h,wz)){1->Color.rgb(83+((wx*13+wz*7) and 15),155,72);2->Color.rgb(126,91,58);3->Color.rgb(112,119,128);else->Color.rgb(60,125,185)}
                canvas.drawPath(path,paint)
                paint.color=Color.argb(55,0,0,0); paint.style=Paint.Style.STROKE; canvas.drawPath(path,paint); paint.style=Paint.Style.FILL
            }
            paint.textAlign=Paint.Align.CENTER
            for((id,p) in others) {
                val dx=p.first-playerX; val dz=p.second-playerZ
                if(kotlin.math.abs(dx)<=8 && kotlin.math.abs(dz)<=8) {
                    val h=nativeHeight(seed,p.first,p.second); val sx=cx+(dx-dz)*tw*.5f; val sy=cy+(dx+dz)*th*.5f-(h-25)*2.2f
                    paint.color=Color.rgb(255,215,75); canvas.drawCircle(sx,sy,9f,paint)
                    paint.color=Color.BLACK; paint.textSize=10f; canvas.drawText(id,sx,sy-13f,paint)
                }
            }
            paint.color=Color.WHITE; paint.textSize=30f; canvas.drawText("●",cx,cy+5f,paint)
            paint.textSize=11f; canvas.drawText("Du",cx,cy+24f,paint)
        }
    }
}
