package com.example.csc306_coursework

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import android.widget.BaseAdapter

class CategoryAdapter(
    private val context: Context,
    private val categories: List<Category>
) : BaseAdapter() {

    override fun getCount(): Int = categories.size

    override fun getItem(position: Int): Any = categories[position]

    override fun getItemId(position: Int): Long = categories[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.category_item, parent, false)

        val category = categories[position]

        val categoryName = view.findViewById<TextView>(R.id.category_name)
        val categoryCard = view.findViewById<CardView>(R.id.category_card)

        categoryName.text = category.name

        return view
    }
}

