package com.mousetv.bridge

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.provider.Settings
import android.net.Uri
import android.os.Build
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private val blue = Color.rgb(18, 102, 214)
    private val navy = Color.rgb(17, 48, 91)
    private val cyan = Color.rgb(35, 184, 232)
    private val ink = Color.rgb(28, 43, 62)
    private val muted = Color.rgb(112, 128, 148)
    private val page = Color.rgb(245, 248, 252)
    private val prefs by lazy { getSharedPreferences("mouse_tv_profiles", MODE_PRIVATE) }
    private var currentPackage: String? = null
    private var currentTab = 0
    private lateinit var root: LinearLayout

    data class GameApp(val label: String, val packageName: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            window.statusBarColor = page
            window.navigationBarColor = Color.WHITE
            @Suppress("DEPRECATION")
            run {
                window.decorView.systemUiVisibility =
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
            showHome()
        } catch (error: Throwable) {
            showStartupFailure(error)
        }
    }

    private fun showStartupFailure(error: Throwable) {
        val details = buildString {
            append(error.javaClass.name)
            append("\\n")
            append(error.message ?: "Sem mensagem")
            append("\\n\\n")
            append(error.stackTraceToString())
        }
        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
            setBackgroundColor(Color.WHITE)
        }
        screen.addView(TextView(this).apply {
            text = "Mouse TV — falha ao iniciar"
            textSize = 22f
            setTextColor(Color.rgb(17, 48, 91))
            setTypeface(typeface, Typeface.BOLD)
        })
        screen.addView(TextView(this).apply {
            text = "A inicialização encontrou um erro. Toque e segure o texto abaixo para copiar o registro e enviar para correção."
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, dp(12), 0, dp(16))
        })
        screen.addView(TextView(this).apply {
            text = details
            textSize = 11f
            setTextColor(Color.BLACK)
            setTextIsSelectable(true)
            setTextIsSelectable(true)
        })
        setContentView(ScrollView(this).apply { addView(screen) })
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun background(color: Int, radius: Int = 18): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun base(title: String, subtitle: String? = null): LinearLayout {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(page)
            setPadding(dp(20), dp(18), dp(20), dp(16))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        content.addView(text(title, 27f, navy, true).apply {
            setPadding(0, dp(8), 0, dp(4))
        })
        if (subtitle != null) content.addView(text(subtitle, 14f, muted).apply {
            setPadding(0, 0, 0, dp(20))
        })
        setContentView(root)
        return content
    }

    private fun button(label: String, primary: Boolean = false, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            setTextColor(if (primary) Color.WHITE else blue)
            background = background(if (primary) blue else Color.rgb(232, 241, 253), 14)
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setOnClickListener { action() }
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(14), dp(16), dp(14))
        background = background(Color.WHITE, 18)
        elevation = dp(1).toFloat()
    }

    private fun gap(parent: LinearLayout, height: Int = 12) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun savedApps(): List<GameApp> {
        val packages = prefs.getStringSet("apps", emptySet()) ?: emptySet()
        return packages.mapNotNull { pkg ->
            try {
                val info = packageManager.getApplicationInfo(pkg, 0)
                GameApp(packageManager.getApplicationLabel(info).toString(), pkg)
            } catch (_: Exception) { null }
        }.sortedBy { it.label.lowercase() }
    }

    private fun showHome() {
        currentPackage = null
        val content = base("Mouse TV", "Seus jogos e aplicativos mapeados")
        val add = button("+  Adicionar aplicativo", true) { showAppPicker() }
        content.addView(add, LinearLayout.LayoutParams(-1, dp(52)))
        gap(content, 10)
        content.addView(button("Ativar menu flutuante") { activateFloatingMenu() },
            LinearLayout.LayoutParams(-1, dp(48)))
        gap(content, 8)
        content.addView(button("Configurar Shizuku") { configureShizuku() },
            LinearLayout.LayoutParams(-1, dp(48)))
        gap(content, 22)
        val apps = savedApps()
        content.addView(text("MEUS APLICATIVOS", 12f, muted, true))
        gap(content, 10)
        if (apps.isEmpty()) {
            val empty = card()
            empty.addView(text("Nenhum aplicativo adicionado", 17f, ink, true))
            gap(empty, 5)
            empty.addView(text("Adicione um jogo para começar a montar seu perfil de controles.", 14f, muted))
            content.addView(empty, LinearLayout.LayoutParams(-1, -2))
        } else {
            apps.forEach { app ->
                val item = card()
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                info.addView(text(app.label, 17f, ink, true))
                info.addView(text(app.packageName, 11f, muted))
                row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
                row.addView(button("Mapear") {
                    currentPackage = app.packageName
                    currentTab = 0
                    showEditor(app)
                })
                item.addView(row)
                gap(content, 10)
                content.addView(item, LinearLayout.LayoutParams(-1, -2))
            }
        }
    }

    private fun showAppPicker() {
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val matches = if (android.os.Build.VERSION.SDK_INT >= 33) {
            packageManager.queryIntentActivities(launcher, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcher, 0)
        }
        val apps = matches.mapNotNull { resolve ->
            val pkg = resolve.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == packageName) return@mapNotNull null
            GameApp(resolve.loadLabel(packageManager).toString(), pkg)
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }

        if (apps.isEmpty()) {
            Toast.makeText(this, "Nenhum aplicativo encontrado.", Toast.LENGTH_SHORT).show()
            return
        }
        val names = apps.map { it.label }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Adicionar aplicativo")
            .setItems(names) { _, which ->
                val selected = apps[which]
                val set = (prefs.getStringSet("apps", emptySet()) ?: emptySet()).toMutableSet()
                set.add(selected.packageName)
                prefs.edit().putStringSet("apps", set).apply()
                currentPackage = selected.packageName
                currentTab = 0
                showEditor(selected)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showEditor(app: GameApp) {
        val content = base(app.label, "Perfil de mapeamento")
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        val tabNames = listOf("Joystick", "Mouse/teclado", "Botões", "Layout")
        tabNames.forEachIndexed { index, name ->
            val tab = TextView(this).apply {
                text = name
                textSize = 11.5f
                gravity = Gravity.CENTER
                setPadding(dp(5), dp(12), dp(5), dp(12))
                setTextColor(if (currentTab == index) Color.WHITE else muted)
                background = background(if (currentTab == index) blue else Color.WHITE, 12)
                setOnClickListener { currentTab = index; showEditor(app) }
            }
            tabs.addView(tab, LinearLayout.LayoutParams(0, dp(44), 1f))
        }
        content.addView(tabs, LinearLayout.LayoutParams(-1, -2))
        gap(content, 18)

        val panel = card()
        when (currentTab) {
            0 -> {
                panel.addView(text("Controles de joystick", 18f, navy, true))
                gap(panel, 8)
                panel.addView(text("Configure direcional, analógicos e ações dos eixos do controle.", 14f, muted))
                gap(panel, 18)
                panel.addView(text("Nenhum joystick configurado", 14f, ink))
                gap(panel, 12)
                panel.addView(button("+  Adicionar joystick") {
                    Toast.makeText(this, "Editor de joystick: próxima etapa.", Toast.LENGTH_SHORT).show()
                })
            }
            1 -> {
                panel.addView(text("Mouse e teclado", 18f, navy, true))
                gap(panel, 8)
                panel.addView(text("Associe movimentos, cliques e teclas às ações do jogo.", 14f, muted))
                gap(panel, 18)
                panel.addView(text("Nenhuma ação configurada", 14f, ink))
                gap(panel, 12)
                panel.addView(button("+  Adicionar mapeamento") {
                    Toast.makeText(this, "Mapeamento de mouse e teclado: próxima etapa.", Toast.LENGTH_SHORT).show()
                })
            }
            2 -> {
                panel.addView(text("Botões personalizados", 18f, navy, true))
                gap(panel, 8)
                panel.addView(text("Crie botões para comandos de qualquer outro dispositivo.", 14f, muted))
                gap(panel, 18)
                panel.addView(text("Nenhum botão criado", 14f, ink))
                gap(panel, 12)
                panel.addView(button("+  Criar botão") {
                    Toast.makeText(this, "Criador de botões: próxima etapa.", Toast.LENGTH_SHORT).show()
                })
            }
            else -> {
                panel.addView(text("Layout dos controles", 18f, navy, true))
                gap(panel, 8)
                panel.addView(text("Visualize e organize a posição dos controles na tela do jogo.", 14f, muted))
                gap(panel, 18)
                panel.addView(text("Seu layout aparecerá aqui.", 14f, ink))
            }
        }
        content.addView(panel, LinearLayout.LayoutParams(-1, -2))
        gap(content, 16)
        content.addView(button("Abrir jogo", true) { launchGame(app.packageName) },
            LinearLayout.LayoutParams(-1, dp(50)))
        gap(content, 8)
        content.addView(button("Voltar aos aplicativos") { showHome() },
            LinearLayout.LayoutParams(-1, dp(48)))
    }

    private fun activateFloatingMenu() {
        if (!Settings.canDrawOverlays(this)) {
            val permission = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(permission)
            Toast.makeText(this, "Ative 'Permitir sobreposição sobre outros apps'. Depois volte e toque novamente.", Toast.LENGTH_LONG).show()
            return
        }
        try {
            startService(Intent(this, FloatingMenuService::class.java))
            Toast.makeText(this, "Menu flutuante ativado. A bolha M deve aparecer na tela.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Não foi possível iniciar o menu: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun configureShizuku() {
        if (!Shizuku.pingBinder()) {
            AlertDialog.Builder(this)
                .setTitle("Inicie o Shizuku")
                .setMessage("O serviço Shizuku não está ativo. Abra o aplicativo Shizuku, inicie-o pela Depuração sem fio ou ADB e volte aqui.")
                .setPositiveButton("Abrir Shizuku") { _, _ ->
                    val launchShizuku = packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                    if (launchShizuku != null) startActivity(launchShizuku)
                    else Toast.makeText(this, "Instale o Shizuku pela fonte oficial primeiro.", Toast.LENGTH_LONG).show()
                }
                .setNegativeButton("Fechar", null)
                .show()
            return
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Shizuku conectado e autorizado.", Toast.LENGTH_SHORT).show()
        } else {
            Shizuku.requestPermission(2001)
            Toast.makeText(this, "Aceite a autorização do Mouse TV na janela do Shizuku.", Toast.LENGTH_LONG).show()
        }
    }

    private fun launchGame(pkg: String) {
        if (!Settings.canDrawOverlays(this)) {
            activateFloatingMenu()
            return
        }
        val launch = packageManager.getLaunchIntentForPackage(pkg)
        if (launch == null) {
            Toast.makeText(this, "Não foi possível abrir este aplicativo.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            startService(Intent(this, FloatingMenuService::class.java))
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launch)
        } catch (e: Exception) {
            Toast.makeText(this, "Falha ao iniciar o menu/jogo: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
