package com.photocollage.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.photocollage.R
import com.photocollage.model.CollageLayoutTemplate
import com.photocollage.view.LayoutPreviewView

class LayoutAdapter(
    private val templates: List<CollageLayoutTemplate>,
    private val onSelect: (CollageLayoutTemplate) -> Unit
) : RecyclerView.Adapter<LayoutAdapter.VH>() {

    private var selectedPosition = -1

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val preview: LayoutPreviewView = itemView.findViewById(R.id.previewView)
        val label: TextView = itemView.findViewById(R.id.tvLayoutName)
        val selectedOverlay: View = itemView.findViewById(R.id.selectedOverlay)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_layout_preview, parent, false)
        return VH(v)
    }

    override fun getItemCount() = templates.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val tmpl = templates[position]
        holder.preview.template = tmpl
        holder.label.text = tmpl.name
        holder.selectedOverlay.visibility = if (position == selectedPosition) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            val prev = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedPosition)
            onSelect(tmpl)
        }
    }
}
