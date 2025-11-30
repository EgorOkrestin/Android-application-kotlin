package com.example.myapplication

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.PaletteEntity

class PaletteAdapter(private val items: List<PaletteEntity>) :
    RecyclerView.Adapter<PaletteAdapter.PaletteViewHolder>() {

    class PaletteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.textTitle)
        val rawColors: TextView = itemView.findViewById(R.id.textColors)
        val colorsContainer: LinearLayout = itemView.findViewById(R.id.colorsContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaletteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_palette, parent, false)
        return PaletteViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaletteViewHolder, position: Int) {
        val palette = items[position]
        holder.title.text = palette.title
        holder.rawColors.text = palette.colors
        holder.colorsContainer.removeAllViews()

        val colorHexList = palette.colors.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        colorHexList.forEach { hex ->
            val colorView = View(holder.colorsContainer.context).apply {
                layoutParams = LinearLayout.LayoutParams(140, 140).apply {
                    setMargins(0, 0, 0, 0)
                }
                val parsed = runCatching { Color.parseColor("#$hex") }.getOrElse { Color.GRAY }
                setBackgroundColor(parsed)
            }
            holder.colorsContainer.addView(colorView)
        }
    }

    override fun getItemCount(): Int = items.size
}