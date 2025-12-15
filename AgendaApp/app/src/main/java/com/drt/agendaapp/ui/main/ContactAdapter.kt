package com.drt.agendaapp.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.drt.agendaapp.R
import com.drt.agendaapp.model.Contact

class ContactAdapter(
    contacts: List<Contact>,
    private val onClick: (Contact) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_CONTACT = 1
    }

    private val fullList = contacts.toMutableList()
    private val items = mutableListOf<Any>()

    init {
        prepareItems(fullList)
    }

    private fun prepareItems(list: List<Contact>) {
        items.clear()
        val sorted = list.sortedBy { it.name.orEmpty() }
        var currentLetter: Char? = null

        for (contact in sorted) {
            val first = contact.name.orEmpty().firstOrNull()?.uppercaseChar() ?: '#'
            if (first != currentLetter) {
                currentLetter = first
                items.add(currentLetter)
            }
            items.add(contact)
        }
    }

    fun filter(query: String) {
        val filtered = if (query.isEmpty()) fullList else {
            fullList.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.email.contains(query, ignoreCase = true)
            }
        }
        prepareItems(filtered)
        notifyDataSetChanged()
    }

    fun updateList(list: List<Contact>) {
        fullList.clear()
        fullList.addAll(list)
        prepareItems(fullList)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int =
        if (items[position] is Char) TYPE_HEADER else TYPE_CONTACT

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_header, parent, false)
            HeaderViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_contact, parent, false)
            ContactViewHolder(view)
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is HeaderViewHolder) {
            holder.txtHeader.text = (items[position] as Char).toString()
        } else if (holder is ContactViewHolder) {
            val contact = items[position] as Contact
            holder.txtName.text = contact.name.orEmpty()
            holder.txtEmail.text = contact.email.orEmpty()

            // 🔹 Tomar la primera imagen si existe
            val imageUrl = contact.images?.firstOrNull()?.url

            Glide.with(holder.imgContact.context)
                .load(imageUrl) // la URL completa ya viene del backend
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .placeholder(R.drawable.ic_person_placeholder)
                .error(R.drawable.ic_person_placeholder)
                .circleCrop()
                .into(holder.imgContact)

            holder.itemView.setOnClickListener { onClick(contact) }
        }
    }

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtHeader: TextView = view.findViewById(R.id.txtHeader)
    }

    class ContactViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtName)
        val txtEmail: TextView = view.findViewById(R.id.txtEmail)
        val imgContact: ImageView = view.findViewById(R.id.imgContact)
    }
}
