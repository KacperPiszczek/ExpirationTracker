package com.example.expirationtracker

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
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

    private lateinit var productCountText: TextView

    private var selectedCategory = ""
    private var selectedStatus = ""

    private lateinit var addProductButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val categorySpinner = findViewById<Spinner>(R.id.CategoryFilter)
        val statusSpinner = findViewById<Spinner>(R.id.StateFilter)
        addProductButton = findViewById(R.id.add_product_button)
        productCountText = findViewById(R.id.textProductCount)

        val categories = listOf(
            getString(R.string.all_categories),
            getString(R.string.category_food),
            getString(R.string.category_medicine),
            getString(R.string.category_cosmetics)
        )
        val statuses = listOf(
            getString(R.string.all_statuses),
            getString(R.string.status_valid),
            getString(R.string.status_expired),)
        selectedCategory = categories[0]
        selectedStatus = statuses[0]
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

        productAdapter = ProductAdapter(
            emptyList(),

            onProductClick = { product ->
                val expirationDate = Instant.ofEpochMilli(product.expirationDate)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()

                if (expirationDate.isBefore(LocalDate.now())) {
                    Toast.makeText(
                        this,
                        getString(R.string.expired_cannot_edit),
                        Toast.LENGTH_SHORT
                    ).show()

                } else if (product.state != ProductState.InPossession) {
                    Toast.makeText(
                        this,
                        getString(R.string.discarded_cannot_edit),
                        Toast.LENGTH_SHORT
                    ).show()

                } else {
                    val intent = Intent(this, AddEditProductActivity::class.java)
                    intent.putExtra("product_id", product.id)
                    editProductLauncher.launch(intent)
                }
            },

            onProductLongClick = { product ->
                handleProductLongPress(product)
            }
        )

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
    private fun handleProductLongPress(product: Product) {
        val expirationDate = Instant.ofEpochMilli(product.expirationDate)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        val isExpired = expirationDate.isBefore(LocalDate.now())

        if (product.state == ProductState.ThrownAway) {
            Toast.makeText(this, getString(R.string.already_thrown_away), Toast.LENGTH_SHORT).show()
            return
        }

        val title: String
        val message: String
        val positiveButton: String

        if (isExpired) {
            title = getString(R.string.mark_thrown_away_title)
            message = getString(R.string.mark_thrown_away_message, product.name)
            positiveButton = getString(R.string.mark_as_thrown_away)
        } else {
            title = getString(R.string.delete_product_title)
            message = getString(R.string.delete_product_message,product.name)
            positiveButton = getString(R.string.delete)
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(positiveButton) { _, _ ->

                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        val dao = (application as ExpirationApplication)
                            .database.productDao()

                        if (isExpired) {
                            dao.update(product.copy(state = ProductState.ThrownAway))
                        } else {
                            dao.delete(product)
                        }
                    }

                    allProducts = withContext(Dispatchers.IO) {
                        (application as ExpirationApplication)
                            .database.productDao()
                            .getAllProducts()
                    }

                    updateFilteredProducts()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun updateFilteredProducts() {
        val today = LocalDate.now()

        val filteredProducts = allProducts
            .filter { product ->
                val categoryMatches =
                    selectedCategory == getString(R.string.all_categories) ||
                            product.category.name == selectedCategory.uppercase()

                val expirationDate = Instant.ofEpochMilli(product.expirationDate)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()

                val statusMatches = when (selectedStatus) {
                    getString(R.string.status_valid) -> !expirationDate.isBefore(today)
                    getString(R.string.status_expired) -> expirationDate.isBefore(today)
                    else -> true
                }

                categoryMatches && statusMatches
            }
            .sortedBy { it.expirationDate }

        productAdapter.updateProducts(filteredProducts)
        val count = filteredProducts.size
        productCountText.text = getString(R.string.product_count,count)
    }
}