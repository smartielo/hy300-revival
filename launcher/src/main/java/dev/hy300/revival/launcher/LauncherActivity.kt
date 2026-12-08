package dev.hy300.revival.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewConfiguration
import android.widget.Button
import android.widget.GridView
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import java.util.concurrent.Executors

class LauncherActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var repository: AppRepository
    private lateinit var favoriteStore: FavoriteStore
    private lateinit var favoritesRow: LinearLayout
    private lateinit var appsTitle: TextView
    private lateinit var grid: GridView
    private lateinit var progress: ProgressBar
    private lateinit var empty: TextView
    private var apps: List<AppEntry> = emptyList()
    private var loading = false
    private var reloadPending = false
    private val inputHandler = Handler(Looper.getMainLooper())
    private var pressedView: View? = null
    private var longPressHandled = false
    private val longPressAction = Runnable {
        longPressHandled = performPressedLongClick()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = AppRepository(applicationContext)
        favoriteStore = FavoriteStore(this)
        setContentView(buildUi())
        hideSystemUi()
    }

    override fun onResume() {
        super.onResume()
        hideSystemUi()
        loadApps()
    }

    override fun onDestroy() {
        inputHandler.removeCallbacks(longPressAction)
        executor.shutdownNow()
        super.onDestroy()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (!event.isActivationKey()) return super.dispatchKeyEvent(event)
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) {
                    pressedView = currentFocus
                    longPressHandled = false
                    inputHandler.postDelayed(longPressAction, ViewConfiguration.getLongPressTimeout().toLong())
                } else {
                    if (event.isLongPress && !longPressHandled) {
                        inputHandler.removeCallbacks(longPressAction)
                        longPressHandled = performPressedLongClick()
                    }
                }
                return true
            }
            KeyEvent.ACTION_UP -> {
                inputHandler.removeCallbacks(longPressAction)
                if (!longPressHandled) performPressedClick()
                pressedView = null
                longPressHandled = false
                return true
            }
            else -> {
                inputHandler.removeCallbacks(longPressAction)
                pressedView = null
                longPressHandled = false
                return true
            }
        }
    }

    @Deprecated("A tela HOME não deve fechar com Voltar")
    override fun onBackPressed() = Unit

    private fun buildUi(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#080D18"))
            setPadding(dp(28), dp(18), dp(28), dp(18))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(TextView(this).apply {
            text = "HY300 REVIVAL"
            textSize = 25f
            setTextColor(Color.WHITE)
            letterSpacing = 0.12f
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(actionButton("HDMI") {
            if (!IntegrationLauncher(this).openHdmi()) toast("Entrada HDMI não encontrada nesta variante")
        })
        header.addView(actionButton("Projeção") {
            if (!IntegrationLauncher(this).openProjection()) toast("Configuração de projeção indisponível")
        })
        header.addView(actionButton("Configurações") {
            if (!IntegrationLauncher(this).openSettings()) toast("Configurações indisponíveis")
        })
        header.addView(actionButton("Diagnóstico") {
            startActivity(Intent(this, DiagnosticsActivity::class.java))
        })
        root.addView(header)

        root.addView(sectionTitle("Favoritos — segure OK para remover"))
        favoritesRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(favoritesRow)
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(94)))

        val appsHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            appsTitle = sectionTitle("Aplicativos — segure OK para favoritar")
            addView(appsTitle, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            progress = ProgressBar(this@LauncherActivity).apply { isIndeterminate = true }
            addView(progress, LinearLayout.LayoutParams(dp(32), dp(32)))
        }
        root.addView(appsHeader)

        empty = TextView(this).apply {
            text = "Nenhum aplicativo iniciável encontrado"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            visibility = View.GONE
        }
        grid = GridView(this).apply {
            numColumns = 6
            horizontalSpacing = dp(10)
            verticalSpacing = dp(10)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            isFocusable = true
            descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
            setOnItemClickListener { _, _, position, _ -> openApp(apps[position]) }
            setOnItemLongClickListener { _, _, position, _ ->
                toggleFavorite(apps[position])
                true
            }
        }
        val content = android.widget.FrameLayout(this).apply {
            addView(grid, android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
            addView(empty, android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        }
        root.addView(content, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        return root
    }

    private fun loadApps() {
        if (loading) {
            reloadPending = true
            return
        }
        val firstLoad = grid.adapter == null
        val previousPosition = grid.selectedItemPosition.coerceAtLeast(0)
        val previousPackage = apps.getOrNull(previousPosition)?.packageName
        val restoreGridFocus = firstLoad || currentFocus === grid
        loading = true
        progress.visibility = if (firstLoad) View.VISIBLE else View.GONE
        executor.execute {
            val loadResult = runCatching(repository::launchableApps)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                loading = false
                progress.visibility = View.GONE
                val runAgain = reloadPending
                reloadPending = false
                val result = loadResult.getOrNull()
                if (result == null) {
                    if (firstLoad) {
                        empty.text = "Não foi possível carregar os aplicativos"
                        empty.visibility = View.VISIBLE
                    }
                    if (runAgain) loadApps()
                    return@runOnUiThread
                }
                if (!firstLoad && result == apps) {
                    renderFavorites()
                    if (runAgain) loadApps()
                    return@runOnUiThread
                }
                apps = result
                appsTitle.text = "Aplicativos (${result.size}) — segure OK para favoritar"
                empty.text = "Nenhum aplicativo iniciável encontrado"
                empty.visibility = if (result.isEmpty()) View.VISIBLE else View.GONE
                grid.adapter = AppGridAdapter(this, result)
                renderFavorites()
                val restoredPosition = restoredSelectionIndex(result, previousPackage, previousPosition)
                grid.post {
                    if (restoredPosition >= 0) grid.setSelection(restoredPosition)
                    if (restoreGridFocus && (currentFocus == null || currentFocus === grid)) grid.requestFocus()
                }
                if (runAgain) loadApps()
            }
        }
    }

    private fun renderFavorites() {
        favoritesRow.removeAllViews()
        val selected = favoriteStore.packages()
        val favorites = apps.filter { it.packageName in selected }
        if (favorites.isEmpty()) {
            favoritesRow.addView(TextView(this).apply {
                text = "Segure OK em um aplicativo para adicioná-lo aqui."
                textSize = 14f
                setTextColor(Color.parseColor("#9EACC2"))
                gravity = Gravity.CENTER_VERTICAL
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(80)))
            return
        }
        favorites.forEach { app ->
            favoritesRow.addView(favoriteButton(app), LinearLayout.LayoutParams(dp(160), dp(80)).apply { marginEnd = dp(10) })
        }
    }

    private fun favoriteButton(app: AppEntry): Button = actionButton(app.label) { openApp(app) }.apply {
        maxLines = 2
        val icon = runCatching { packageManager.getApplicationIcon(app.packageName) }.getOrNull()
        icon?.setBounds(0, 0, dp(28), dp(28))
        setCompoundDrawables(
            null,
            icon,
            null,
            null,
        )
        setOnLongClickListener { toggleFavorite(app); true }
    }

    private fun openApp(app: AppEntry) {
        if (!repository.launch(app.packageName)) toast("Não foi possível abrir ${app.label}")
    }

    private fun toggleFavorite(app: AppEntry) {
        val added = favoriteStore.toggle(app.packageName)
        renderFavorites()
        toast(if (added) "${app.label} adicionado aos favoritos" else "${app.label} removido dos favoritos")
    }

    private fun actionButton(label: String, action: () -> Unit): Button = Button(this).apply {
        text = label
        isAllCaps = false
        setTextColor(Color.WHITE)
        textSize = 14f
        isFocusable = true
        setOnClickListener { action() }
        setOnFocusChangeListener { view, focused -> view.background = buttonBackground(focused) }
        background = buttonBackground(false)
        setPadding(dp(16), dp(8), dp(16), dp(8))
    }

    private fun buttonBackground(focused: Boolean) = GradientDrawable().apply {
        cornerRadius = dp(8).toFloat()
        setColor(Color.parseColor(if (focused) "#285D8F" else "#17253A"))
        setStroke(dp(if (focused) 3 else 1), Color.parseColor(if (focused) "#B8DEFF" else "#38506D"))
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 15f
        setTextColor(Color.parseColor("#B7C7DD"))
        setPadding(0, dp(12), 0, dp(6))
    }

    @Suppress("DEPRECATION")
    private fun hideSystemUi() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun performPressedClick(): Boolean {
        val view = pressedView ?: return false
        if (view !== grid) return view.performClick()
        val position = grid.selectedItemPosition
        if (position !in apps.indices) return false
        return grid.performItemClick(grid.getChildAt(position - grid.firstVisiblePosition), position, grid.adapter.getItemId(position))
    }

    private fun performPressedLongClick(): Boolean {
        val view = pressedView ?: return false
        if (view !== grid) return view.performLongClick()
        val position = grid.selectedItemPosition
        if (position !in apps.indices) return false
        toggleFavorite(apps[position])
        return true
    }

    private fun KeyEvent.isActivationKey(): Boolean = keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
        keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER ||
        keyCode == KeyEvent.KEYCODE_BUTTON_A
}
