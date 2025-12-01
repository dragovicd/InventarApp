package com.example.inventar.data

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.inventar.R
import java.io.File

class ItemAdapter(
    private var items: List<Item>,
    private val listener: OnItemActionListener
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    interface OnItemActionListener {
        fun onEdit(item: Item)
        fun onDelete(item: Item)
        fun onLongPress(item: Item)   // ⬅️ NOVO
    }

    class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val barcode: TextView = view.findViewById(R.id.txtBarcode)
        val quantity: TextView = view.findViewById(R.id.txtQuantity)
        val location: TextView = view.findViewById(R.id.txtLocation)
        val status: TextView = view.findViewById(R.id.txtStatus)
        val deviceIndex: TextView = view.findViewById(R.id.txtDeviceIndex)
        val img: ImageView = view.findViewById(R.id.imgItem)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_row, parent, false)
        return ItemViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(h: ItemViewHolder, pos: Int) {
        val item = items[pos]

        h.barcode.text = "Barkod: ${item.barcode}"
        h.quantity.text = "Količina: ${item.quantity}"
        h.location.text = "Lokacija: ${item.location ?: "-"}"
        h.status.text = "Status: ${item.status ?: "-"}"
        h.deviceIndex.text = "Index: ${item.device_index_id ?: "NEMA"}"

        val imgPath = item.image_location
        if (!imgPath.isNullOrEmpty() && File(imgPath).exists()) {
            h.img.setImageBitmap(BitmapFactory.decodeFile(imgPath))
        } else {
            h.img.setImageResource(R.drawable.bg_image_placeholder)
        }


        // ➕ DODAN LONG PRESS (3 opcije)
        h.itemView.setOnLongClickListener {
            listener.onLongPress(item)
            true
        }
    }

    fun updateList(newItems: List<Item>) {
        items = newItems
        notifyDataSetChanged()
    }
}
