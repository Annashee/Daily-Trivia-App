package com.example.csc306_coursework

import android.content.Intent
import android.os.Bundle
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley

class CategoryActivity : AppCompatActivity() {

    private lateinit var categoryListView: ListView
    private val categoriesList = mutableListOf<Category>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category)

        // Set up the toolbar as the app bar
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Enable the back button in the toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        categoryListView = findViewById(R.id.category_list_view)

        fetchCategoriesFromApi()

        categoryListView.setOnItemClickListener { _, _, position, _ ->
            val selectedCategory = categoriesList[position]
            val intent = Intent(this, CriteriaActivity::class.java)
            intent.putExtra("CATEGORY_ID", selectedCategory.id)
            intent.putExtra("CATEGORY_NAME", selectedCategory.name)
            startActivity(intent)
        }
    }

    // Handle back button in the toolbar
    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                // Navigate back to MainActivity or HomeFragment
                val intent = Intent(this, MainActivity::class.java)  // You can change this to HomeFragment if needed
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun fetchCategoriesFromApi() {
        val url = "https://opentdb.com/api_category.php"
        val queue = Volley.newRequestQueue(this)

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, url, null,
            Response.Listener { response ->
                try {
                    val categories = response.getJSONArray("trivia_categories")
                    for (i in 0 until categories.length()) {
                        val categoryObj = categories.getJSONObject(i)
                        val name = categoryObj.getString("name")
                        val id = categoryObj.getInt("id")
                        categoriesList.add(Category(id, name))
                    }

                    val adapter = CategoryAdapter(this, categoriesList)
                    categoryListView.adapter = adapter
                } catch (e: Exception) {
                    Toast.makeText(this, "Error parsing categories", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Toast.makeText(this, "Error fetching categories", Toast.LENGTH_SHORT).show()
            })

        queue.add(jsonObjectRequest)
    }
}
