package dev.hy300.revival.launcher

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class AppGridAdapter(
    private val context: Context,
    private val items: List<AppEntry>,
    private val iconLoader: AppIconLoader,
) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): AppEntry = items[position]
    override fun getItemId(position: Int): Long = items[position].packageName.hashCode().toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val holder: Holder
        val root = if (convertView == null) {
            val icon = ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            val label = TextView(context).apply {
                setTextColor(tileTextColors())
                isDuplicateParentStateEnabled = true
                textSize = 12.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                gravity = Gravity.CENTER
                maxLines = 2
                includeFontPadding = false
                setPadding(dp(4), dp(4), dp(4), 0)
            }
            LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isFocusable = false
                isClickable = false
                setPadding(dp(6), dp(5), dp(6), dp(4))
                addView(icon)
                addView(label, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(30)))
                holder = Holder(icon, label)
                tag = holder
                background = tileStateBackground()
            }
        } else {
            holder = convertView.tag as Holder
            convertView
        }

        val item = getItem(position)
        holder.label.text = item.label
        holder.icon.setImageDrawable(iconLoader.load(item.packageName))
        root.contentDescription = item.label
        return root
    }

    private fun tileStateBackground() = StateListDrawable().apply {
        addState(intArrayOf(android.R.attr.state_pressed), tileBackground(true))
        addState(intArrayOf(android.R.attr.state_selected), tileBackground(true))
        addState(intArrayOf(), tileBackground(false))
    }

    private fun tileBackground(focused: Boolean) = GradientDrawable().apply {
        cornerRadius = dp(11).toFloat()
        setColor(Color.parseColor(if (focused) "#B9EAFF" else "#101C2C"))
        setStroke(dp(if (focused) 2 else 1), Color.parseColor(if (focused) "#FFFFFF" else "#263B54"))
    }

    private fun tileTextColors() = ColorStateList(
        arrayOf(
            intArrayOf(android.R.attr.state_pressed),
            intArrayOf(android.R.attr.state_selected),
            intArrayOf(),
        ),
        intArrayOf(
            Color.parseColor("#07111D"),
            Color.parseColor("#07111D"),
            Color.parseColor("#F2F7FC"),
        ),
    )

    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density + 0.5f).toInt()
    private data class Holder(val icon: ImageView, val label: TextView)
}
