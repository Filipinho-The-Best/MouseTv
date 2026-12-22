package com.mousetv.bridge

import android.app.Service
import android.content.Intent
import android.content.ComponentName
import android.content.ServiceConnection
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.os.Binder
import android.os.Parcel
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import rikka.shizuku.Shizuku
import kotlin.concurrent.thread

class FloatingMenuService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private var expanded = false
    private var selectedTab = 0
    private val blue = Color.rgb(18, 102, 214)
    private val navy = Color.rgb(17, 48, 91)

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showBubble()
    }

    private fun params(width: Int, height: Int, gravity: Int = Gravity.TOP or Gravity.START): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            width, height,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { this.gravity = gravity; x = 18; y = 220 }
    }

    private fun bg(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = radius.toFloat() }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(18, 13, 18, 13)
        }

    private fun showBubble() {
        if (bubble != null) return
        val b = label("M", 18f, Color.WHITE, true).apply { background = bg(blue, 100) }
        val p = params(58, 58)
        var sx = 0f; var sy = 0f; var ox = 0; var oy = 0
        b.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = e.rawX; sy = e.rawY; ox = p.x; oy = p.y; true }
                MotionEvent.ACTION_MOVE -> { p.x = ox + (e.rawX - sx).toInt(); p.y = oy + (e.rawY - sy).toInt(); wm.updateViewLayout(b, p); true }
                MotionEvent.ACTION_UP -> { if (kotlin.math.abs(e.rawX-sx) < 10 && kotlin.math.abs(e.rawY-sy) < 10) togglePanel(); true }
                else -> true
            }
        }
        wm.addView(b, p); bubble = b
    }

    private fun togglePanel() {
        if (expanded) { panel?.let { wm.removeView(it) }; panel = null; expanded = false; return }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            background = bg(Color.rgb(248, 250, 255), 26)
            elevation = 16f
        }
        val head = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        head.addView(label("MOUSE TV", 15f, navy, true), LinearLayout.LayoutParams(0, -2, 1f))
        head.addView(label("×", 22f, blue, true).apply { setOnClickListener { togglePanel() } })
        box.addView(head)
        val names = listOf("Joystick", "Mouse/teclado", "Botões", "Layout")
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        names.forEachIndexed { i, name ->
            tabs.addView(label(name, 10f, if (i == selectedTab) Color.WHITE else navy, i == selectedTab).apply {
                background = bg(if (i == selectedTab) blue else Color.WHITE, 14)
                setOnClickListener { selectedTab = i; togglePanel(); togglePanel() }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        box.addView(tabs)
        val descriptions = listOf(
            "Configure o direcional e os analógicos.",
            "Associe teclas e movimentos do mouse.",
            "Crie botões virtuais para ações do jogo.",
            "Organize e salve as posições na tela."
        )
        box.addView(label(descriptions[selectedTab], 13f, navy))
        box.addView(label("Adicionar ponto de toque", 13f, Color.WHITE, true).apply {
            background = bg(blue, 16)
            setOnClickListener { Toast.makeText(this@FloatingMenuService, "Editor de pontos será conectado ao injetor na próxima etapa.", Toast.LENGTH_LONG).show() }
        })
        box.addView(label("Testar Shizuku", 13f, blue, true).apply {
            background = bg(Color.WHITE, 16)
            setOnClickListener { injectTestTap() }
        })
        box.addView(label("Ocultar menu", 12f, navy).apply { setOnClickListener { togglePanel() } })
        val p = params(dp(330), WindowManager.LayoutParams.WRAP_CONTENT)
        p.x = dp(12); p.y = dp(150)
        wm.addView(box, p); panel = box; expanded = true
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun injectTestTap() {
        if (Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Autorize o Mouse TV no Shizuku.", Toast.LENGTH_SHORT).show()
            return
        }
        val args = Shizuku.UserServiceArgs(ComponentName(this, ShizukuCommandService::class.java))
            .daemon(false)
            .tag("mouse-tv-command")
            .version(1)
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                thread {
                    var success = false
                    try {
                        val data = Parcel.obtain()
                        val reply = Parcel.obtain()
                        try {
                            data.writeString("input tap ${resources.displayMetrics.widthPixels / 2} ${resources.displayMetrics.heightPixels / 2}")
                            service?.transact(IBinder.FIRST_CALL_TRANSACTION, data, reply, 0)
                            reply.readException()
                            success = reply.readInt() == 0
                        } finally {
                            data.recycle()
                            reply.recycle()
                        }
                    } catch (_: Exception) {
                        success = false
                    } finally {
                        try { Shizuku.unbindUserService(args, this, true) } catch (_: Exception) {}
                    }
                    android.os.Handler(mainLooper).post {
                        Toast.makeText(this@FloatingMenuService, if (success) "Toque de teste enviado." else "Falha ao injetar toque pelo Shizuku.", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onServiceDisconnected(name: ComponentName?) {}
        }
        try {
            Shizuku.bindUserService(args, connection)
            Toast.makeText(this, "Conectando ao serviço Shizuku…", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Não foi possível conectar ao Shizuku.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null; bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}


/** Executa comandos no processo privilegiado do Shizuku (UID shell/ADB). */
class ShizukuCommandService : Binder() {
    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
        if (code != IBinder.FIRST_CALL_TRANSACTION) return super.onTransact(code, data, reply, flags)
        val command = data.readString() ?: return false
        return try {
            val process = ProcessBuilder("sh", "-c", command).redirectErrorStream(true).start()
            process.inputStream.use { it.copyTo(java.io.ByteArrayOutputStream()) }
            val exitCode = process.waitFor()
            reply?.writeNoException()
            reply?.writeInt(exitCode)
            true
        } catch (e: Exception) {
            reply?.writeException(e)
            true
        }
    }
}
