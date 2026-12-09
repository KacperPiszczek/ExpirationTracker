package com.example.expirationtracker

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.expirationtracker.adapters.ProductAdapter
import com.example.expirationtracker.data.SampleDataInitializer
import com.example.expirationtracker.database.Product
import com.example.expirationtracker.models.ProductState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class MainActivity : AppCompatActivity() {

    private lateinit var productAdapter: ProductAdapter

    private var allProducts: List<Product> = emptyList()

    private var selectedCategory = "All categories"
    private var selectedStatus = "All statuses"

    private lateinit var addProductButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val categorySpinner = findViewById<Spinner>(R.id.CategoryFilter)
        val statusSpinner = findViewById<Spinner>(R.id.StateFilter)
        addProductButton = findViewById(R.id.add_product_button)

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

        categorySpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedCategory = categories[position]
                    updateFilteredProducts()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        statusSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedStatus = statuses[position]
                    updateFilteredProducts()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recyclerView = findViewById<RecyclerView>(R.id.ProductList)

        recyclerView.layoutManager = LinearLayoutManager(this)

        val database = (application as ExpirationApplication).database

        val editProductLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {
                lifecycleScope.launch {
                    allProducts = withContext(Dispatchers.IO) {
                        database.productDao().getAllProducts()
                    }

                    updateFilteredProducts()
                }
            }
        }

        productAdapter = ProductAdapter(emptyList()) { product ->

            val expirationDate = Instant.ofEpochMilli(product.expirationDate)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()

            if (expirationDate.isBefore(LocalDate.now())) {
                Toast.makeText(
                    this,
                    "Expired products cannot be edited",
                    Toast.LENGTH_SHORT
                ).show()

            } else if (product.state != ProductState.InPossession) {
                Toast.makeText(
                    this,
                    "Discarded products cannot be edited",
                    Toast.LENGTH_SHORT
                ).show()

            } else {
                val intent = Intent(this, AddEditProductActivity::class.java)
                intent.putExtra("product_id", product.id)
                editProductLauncher.launch(intent)
            }
        }
        recyclerView.adapter = productAdapter
        addProductButton.setOnClickListener {
            val intent = Intent(this, AddEditProductActivity::class.java)
            editProductLauncher.launch(intent)
        }
        lifecycleScope.launch {
            val products = withContext(Dispatchers.IO) {
                SampleDataInitializer(database).initialize()
                database.productDao().getAllProducts()
            }

            allProducts = products
            updateFilteredProducts()
        }
    }

    private fun updateFilteredProducts() {
        val today = LocalDate.now()

        val filteredProducts = allProducts
            .filter { product ->
                val categoryMatches =
                    selectedCategory == "All categories" ||
                            product.category.name == selectedCategory.uppercase()

                val expirationDate = Instant.ofEpochMilli(product.expirationDate)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()

                val statusMatches = when (selectedStatus) {
                    "Valid" -> !expirationDate.isBefore(today)
                    "Expired" -> expirationDate.isBefore(today)
                    else -> true
                }

                categoryMatches && statusMatches
            }
            .sortedBy { it.expirationDate }

        productAdapter.updateProducts(filteredProducts)
    }
}