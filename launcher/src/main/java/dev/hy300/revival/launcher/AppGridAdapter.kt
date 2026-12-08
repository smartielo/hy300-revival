package dev.hy300.revival.launcher

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class AppGridAdapter(
    private val context: Context,
    private var items: List<AppEntry>,
    private val onClick: (AppEntry) -> Unit,
    private val onLongClick: (AppEntry) -> Unit,
) : BaseAdapter() {

    fun replace(newItems: List<AppEntry>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): AppEntry = items[position]
    override fun getItemId(position: Int): Long = items[position].packageName.hashCode().toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val holder: Holder
        val root = if (convertView == null) {
            val icon = ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(54), dp(54))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            val label = TextView(context).apply {
                setTextColor(Color.WHITE)
                textSize = 14f
                gravity = Gravity.CENTER
                maxLines = 2
                setPadding(dp(4), dp(6), dp(4), 0)
            }
            LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isFocusable = true
                isClickable = true
                setPadding(dp(8), dp(10), dp(8), dp(8))
                addView(icon)
                addView(label, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)))
                holder = Holder(icon, label)
                tag = holder
                setOnFocusChangeListener { view, focused ->
                    view.background = tileBackground(focused)
                    view.scaleX = if (focused) 1.05f else 1f
                    view.scaleY = if (focused) 1.05f else 1f
                }
            }
        } else {
            holder = convertView.tag as Holder
            convertView
        }

        val item = getItem(position)
        holder.label.text = item.label
        holder.icon.setImageDrawable(runCatching { context.packageManager.getApplicationIcon(item.packageName) }.getOrNull())
        root.background = tileBackground(root.hasFocus())
        root.contentDescription = item.label
        root.setOnClickListener { onClick(item) }
        root.setOnLongClickListener { onLongClick(item); true }
        return root
    }

    private fun tileBackground(focused: Boolean) = GradientDrawable().apply {
        cornerRadius = dp(10).toFloat()
        setColor(Color.parseColor(if (focused) "#23466D" else "#151F31"))
        setStroke(dp(if (focused) 3 else 1), Color.parseColor(if (focused) "#9DD1FF" else "#34445D"))
    }

    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density + 0.5f).toInt()
    private data class Holder(val icon: ImageView, val label: TextView)
}
