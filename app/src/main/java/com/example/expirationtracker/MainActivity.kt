package com.example.expirationtracker

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.expirationtracker.adapters.ProductAdapter
import com.example.expirationtracker.data.SampleDataInitializer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val categorySpinner = findViewById<Spinner>(R.id.CategoryFilter)
        val statusSpinner = findViewById<Spinner>(R.id.StateFilter)

        val categories = listOf("All categories", "Food", "Medicine", "Cosmetics")
        val statuses = listOf("All statuses", "Valid", "Expired")

        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        categoryAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        categorySpinner.adapter = categoryAdapter

        val statusAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            statuses
        )

        statusAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        statusSpinner.adapter = statusAdapter

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recyclerView = findViewById<RecyclerView>(R.id.ProductList)

        recyclerView.layoutManager = LinearLayoutManager(this)

        productAdapter = ProductAdapter(emptyList())
        recyclerView.adapter = productAdapter

        val database = (application as ExpirationApplication).database

        lifecycleScope.launch {
            val products = withContext(Dispatchers.IO) {
                SampleDataInitializer(database).initialize()
                database.productDao().getAllProducts()
            }

            productAdapter.updateProducts(products)
        }
    }
}