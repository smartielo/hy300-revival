package dev.hy300.revival.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewConfiguration
import android.widget.Button
import android.widget.GridView
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import java.util.concurrent.Executors

class LauncherActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var repository: AppRepository
    private lateinit var favoriteStore: FavoriteStore
    private lateinit var iconLoader: AppIconLoader
    private lateinit var favoritesRow: LinearLayout
    private lateinit var firstHeaderAction: Button
    private lateinit var appCount: TextView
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
        iconLoader = AppIconLoader(applicationContext, dp(42))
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
        iconLoader.clear()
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
            background = screenBackground()
            setPadding(dp(22), dp(10), dp(22), dp(10))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(brandView(), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        firstHeaderAction = actionButton("HDMI") {
            if (!IntegrationLauncher(this).openHdmi()) toast("Entrada HDMI não encontrada nesta variante")
        }
        addHeaderAction(header, firstHeaderAction)
        addHeaderAction(header, actionButton("Projeção") {
            if (!IntegrationLauncher(this).openProjection()) toast("Configuração de projeção indisponível")
        })
        addHeaderAction(header, actionButton("Configurações") {
            if (!IntegrationLauncher(this).openSettings()) toast("Configurações indisponíveis")
        })
        addHeaderAction(header, actionButton("Diagnóstico") {
            startActivity(Intent(this, DiagnosticsActivity::class.java))
        })
        root.addView(header, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)))

        root.addView(sectionHeader("FAVORITOS", "Segure OK para remover"))
        favoritesRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isFillViewport = true
            isFocusable = false
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
            addView(favoritesRow)
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(64)))

        val appsHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(View(this@LauncherActivity).apply {
                background = GradientDrawable().apply {
                    cornerRadius = dp(2).toFloat()
                    setColor(Color.parseColor("#59C9FF"))
                }
            }, LinearLayout.LayoutParams(dp(3), dp(14)).apply { marginEnd = dp(8) })
            addView(sectionLabel("APLICATIVOS"))
            appCount = TextView(this@LauncherActivity).apply {
                text = "—"
                textSize = 11f
                setTextColor(Color.parseColor("#C9EDFF"))
                gravity = Gravity.CENTER
                includeFontPadding = false
                background = countBackground()
                setPadding(dp(8), dp(3), dp(8), dp(3))
            }
            addView(appCount, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(22)).apply { marginStart = dp(8) })
            addView(TextView(this@LauncherActivity).apply {
                text = "Segure OK para favoritar"
                textSize = 11.5f
                setTextColor(Color.parseColor("#7890AB"))
                gravity = Gravity.END or Gravity.CENTER_VERTICAL
                includeFontPadding = false
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
            progress = ProgressBar(this@LauncherActivity).apply { isIndeterminate = true }
            addView(progress, LinearLayout.LayoutParams(dp(22), dp(22)).apply { marginStart = dp(8) })
        }
        root.addView(appsHeader, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(28)))

        empty = TextView(this).apply {
            text = "Nenhum aplicativo iniciável encontrado"
            textSize = 14f
            setTextColor(Color.parseColor("#8EA4BE"))
            gravity = Gravity.CENTER
            visibility = View.GONE
        }
        grid = GridView(this).apply {
            numColumns = 6
            horizontalSpacing = dp(8)
            verticalSpacing = dp(8)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            isFocusable = true
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            clipToPadding = false
            setPadding(0, dp(2), 0, dp(2))
            descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
            setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DPAD_UP && event.action == KeyEvent.ACTION_DOWN && selectedItemPosition in 0 until numColumns) {
                    val favorite = favoritesRow.getChildAt(0)?.takeIf { it.isFocusable }
                    (favorite ?: firstHeaderAction).requestFocus()
                    true
                } else {
                    false
                }
            }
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
                appCount.text = result.size.toString()
                empty.text = "Nenhum aplicativo iniciável encontrado"
                empty.visibility = if (result.isEmpty()) View.VISIBLE else View.GONE
                grid.adapter = AppGridAdapter(this, result, iconLoader)
                renderFavorites()
                val restoredPosition = restoredSelectionIndex(result, previousPackage, previousPosition)
                grid.post {
                    if (restoredPosition >= 0) grid.setSelection(restoredPosition)
                    if (restoreGridFocus && (firstLoad || currentFocus == null || currentFocus === grid)) grid.requestFocus()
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
                text = "Nenhum favorito ainda  •  Segure OK em um aplicativo para adicionar"
                textSize = 12.5f
                setTextColor(Color.parseColor("#8EA4BE"))
                gravity = Gravity.CENTER_VERTICAL
                includeFontPadding = false
                background = emptyFavoriteBackground()
                setPadding(dp(14), 0, dp(14), 0)
            }, LinearLayout.LayoutParams(dp(430), dp(58)))
            return
        }
        favorites.forEach { app ->
            favoritesRow.addView(favoriteCard(app), LinearLayout.LayoutParams(dp(178), dp(58)).apply { marginEnd = dp(8) })
        }
    }

    private fun favoriteCard(app: AppEntry): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        isFocusable = true
        isClickable = true
        setPadding(dp(10), dp(7), dp(10), dp(7))
        background = favoriteCardBackground(false)
        addView(ImageView(this@LauncherActivity).apply {
            setImageDrawable(iconLoader.load(app.packageName))
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = null
        }, LinearLayout.LayoutParams(dp(34), dp(34)).apply { marginEnd = dp(10) })
        addView(LinearLayout(this@LauncherActivity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(this@LauncherActivity).apply {
                text = app.label
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setTextColor(Color.parseColor("#F5FAFF"))
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
                includeFontPadding = false
            })
            addView(TextView(this@LauncherActivity).apply {
                text = "FAVORITO"
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setTextColor(Color.parseColor("#59C9FF"))
                letterSpacing = 0.1f
                includeFontPadding = false
            })
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        contentDescription = "${app.label}, favorito"
        setOnClickListener { openApp(app) }
        setOnLongClickListener { toggleFavorite(app); true }
        setOnFocusChangeListener { view, focused -> view.background = favoriteCardBackground(focused) }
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
        setTextColor(Color.parseColor("#F5FAFF"))
        textSize = 12.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        includeFontPadding = false
        minWidth = 0
        minHeight = 0
        stateListAnimator = null
        isFocusable = true
        setOnClickListener { action() }
        setOnFocusChangeListener { view, focused -> view.background = buttonBackground(focused) }
        background = buttonBackground(false)
        setPadding(dp(14), dp(6), dp(14), dp(6))
    }

    private fun buttonBackground(focused: Boolean) = GradientDrawable().apply {
        cornerRadius = dp(12).toFloat()
        setColor(Color.parseColor(if (focused) "#185477" else "#122238"))
        setStroke(dp(if (focused) 2 else 1), Color.parseColor(if (focused) "#B9EAFF" else "#2C435E"))
    }

    private fun brandView() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        addView(TextView(this@LauncherActivity).apply {
            text = "HY"
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(Color.parseColor("#07111D"))
            gravity = Gravity.CENTER
            background = brandMarkBackground()
            includeFontPadding = false
        }, LinearLayout.LayoutParams(dp(42), dp(38)).apply { marginEnd = dp(10) })
        addView(LinearLayout(this@LauncherActivity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(this@LauncherActivity).apply {
                text = "HY300 REVIVAL"
                textSize = 17f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setTextColor(Color.parseColor("#F5FAFF"))
                letterSpacing = 0.08f
                includeFontPadding = false
            })
            addView(TextView(this@LauncherActivity).apply {
                text = "SEUS APPS  •  SEM COMPLICAÇÃO"
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setTextColor(Color.parseColor("#7890AB"))
                letterSpacing = 0.12f
                includeFontPadding = false
            })
        })
    }

    private fun addHeaderAction(parent: LinearLayout, button: Button) {
        parent.addView(button, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)).apply { marginStart = dp(6) })
    }

    private fun sectionHeader(title: String, hint: String) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        addView(View(this@LauncherActivity).apply {
            background = GradientDrawable().apply {
                cornerRadius = dp(2).toFloat()
                setColor(Color.parseColor("#59C9FF"))
            }
        }, LinearLayout.LayoutParams(dp(3), dp(14)).apply { marginEnd = dp(8) })
        addView(sectionLabel(title))
        addView(TextView(this@LauncherActivity).apply {
            text = hint
            textSize = 11.5f
            setTextColor(Color.parseColor("#7890AB"))
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            includeFontPadding = false
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
    }.also { it.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(28)) }

    private fun sectionLabel(value: String) = TextView(this).apply {
        text = value
        textSize = 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setTextColor(Color.parseColor("#DCEBFA"))
        letterSpacing = 0.08f
        includeFontPadding = false
    }

    private fun screenBackground() = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.parseColor("#050A12"), Color.parseColor("#0B1A2B")),
    )

    private fun brandMarkBackground() = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.parseColor("#B9EAFF"), Color.parseColor("#59C9FF")),
    ).apply { cornerRadius = dp(12).toFloat() }

    private fun countBackground() = GradientDrawable().apply {
        cornerRadius = dp(11).toFloat()
        setColor(Color.parseColor("#123850"))
        setStroke(dp(1), Color.parseColor("#25617F"))
    }

    private fun emptyFavoriteBackground() = GradientDrawable().apply {
        cornerRadius = dp(10).toFloat()
        setColor(Color.parseColor("#0E1A2A"))
        setStroke(dp(1), Color.parseColor("#263A52"))
    }

    private fun favoriteCardBackground(focused: Boolean) = GradientDrawable().apply {
        cornerRadius = dp(12).toFloat()
        setColor(Color.parseColor(if (focused) "#1A526F" else "#0F1D2E"))
        setStroke(dp(if (focused) 2 else 1), Color.parseColor(if (focused) "#B9EAFF" else "#294159"))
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
