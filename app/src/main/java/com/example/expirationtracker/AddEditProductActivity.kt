package com.example.expirationtracker

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.expirationtracker.database.Product
import com.example.expirationtracker.models.ProductCategory
import com.example.expirationtracker.models.ProductState
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class AddEditProductActivity : AppCompatActivity() {
    private lateinit var nameInput: TextInputEditText
    private lateinit var categorySpinner: Spinner
    private lateinit var dateButton: Button
    private lateinit var quantityInput: TextInputEditText
    private lateinit var unitSpinner: Spinner
    private lateinit var photoImageView: ImageView
    private lateinit var cancelButton: Button
    private lateinit var finishButton: Button

    private var selectedExpirationDate: Long? = null

    private var selectedImageBytes: ByteArray? = null

    private var editingProduct: Product? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.add_edit_product_activity)

        nameInput = findViewById(R.id.Name_input_part)
        categorySpinner = findViewById(R.id.spinner_Category)
        dateButton = findViewById(R.id.button_Date)
        quantityInput = findViewById(R.id.Quantity_input_part)
        unitSpinner = findViewById(R.id.spinner_Quantity)
        photoImageView = findViewById(R.id.imageView_Photo)
        cancelButton = findViewById(R.id.button_Cancel)
        finishButton = findViewById(R.id.button_Finish)

        val categories = ProductCategory.entries.map { category ->
            category.name.lowercase().replaceFirstChar { char -> char.uppercase() }
        }

        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        categoryAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        categorySpinner.adapter = categoryAdapter

        val units = listOf(
            getString(R.string.select_unit),
            getString(R.string.pieces),
            getString(R.string.grams),
            getString(R.string.kilograms),
            getString(R.string.millilitres),
            getString(R.string.litres)
        )

        val unitAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            units
        )

        unitAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        unitSpinner.adapter = unitAdapter

        val productId = intent.getIntExtra("product_id", -1)

        if (productId != -1) {
            lifecycleScope.launch {
                editingProduct = withContext(Dispatchers.IO) {
                    (application as ExpirationApplication)
                        .database.productDao()
                        .getProductById(productId)
                }

                val product = editingProduct

                if (product != null) {
                    populateForm(product)
                }
            }
        }

        val imagePickerLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            if (uri != null) {
                lifecycleScope.launch {

                    val result = withContext(Dispatchers.IO) {

                        contentResolver.openInputStream(uri)?.use { stream ->

                            val bitmap = BitmapFactory.decodeStream(stream)

                            if (bitmap != null) {
                                val thumbnail = createThumbnail(bitmap)

                                val outputStream = ByteArrayOutputStream()

                                thumbnail.compress(
                                    Bitmap.CompressFormat.JPEG,
                                    80,
                                    outputStream
                                )

                                Pair(thumbnail, outputStream.toByteArray())
                            } else {
                                null
                            }
                        }
                    }

                    if (result != null) {
                        selectedImageBytes = result.second
                        photoImageView.setImageBitmap(result.first)
                    }
                }
            }
        }

        photoImageView.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        dateButton.setOnClickListener {

            val today = LocalDate.now()

            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->

                    val selectedDate = LocalDate.of(
                        year,
                        month + 1,
                        dayOfMonth
                    )

                    selectedExpirationDate = selectedDate
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()

                    dateButton.text = selectedDate.format(
                        DateTimeFormatter.ofPattern("dd MMM yyyy")
                    )
                },
                today.year,
                today.monthValue - 1,
                today.dayOfMonth
            )

            datePicker.datePicker.minDate = today
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

            datePicker.show()
        }

        cancelButton.setOnClickListener {
            finish()
        }

        finishButton.setOnClickListener {

            val name = nameInput.text.toString().trim()

            if (name.isEmpty()) {
                nameInput.error =  getString(R.string.product_name_required)
                return@setOnClickListener
            }

            val expirationDate = selectedExpirationDate

            if (expirationDate == null) {
                Toast.makeText(this, getString(R.string.select_expiration_date), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedDate = Instant.ofEpochMilli(expirationDate)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()

            if (selectedDate.isBefore(LocalDate.now())) {
                Toast.makeText(this, getString(R.string.past_expiration_date), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val category = ProductCategory.entries[categorySpinner.selectedItemPosition]

            val quantityText = quantityInput.text.toString().trim()

            val quantity: Float?

            val unit: String?

            if (quantityText.isEmpty()) {
                quantity = null
                unit = null
            } else {
                quantity = quantityText.toFloatOrNull()

                if (quantity == null || quantity <= 0f) {
                    quantityInput.error = getString(R.string.invalid_quantity)
                    return@setOnClickListener
                }

                if (unitSpinner.selectedItemPosition == 0) {
                    Toast.makeText(this, getString(R.string.select_quantity_unit), Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                unit = unitSpinner.selectedItem.toString()
            }

            val product = Product(
                id = editingProduct?.id ?: 0,
                name = name,
                expirationDate = expirationDate,
                category = category,
                quantity = quantity,
                unit = unit,
                state = editingProduct?.state ?: ProductState.InPossession,
                image = selectedImageBytes
            )

            lifecycleScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val database = (application as ExpirationApplication).database

                        if (editingProduct == null) {
                            database.productDao().insert(product)
                        } else {
                            database.productDao().update(product)
                        }
                    }

                    setResult(RESULT_OK)
                    finish()

                } catch (e: Exception) {
                    Toast.makeText(
                        this@AddEditProductActivity,
                        getString(R.string.save_failed,e.message),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun populateForm(product: Product) {

        nameInput.setText(product.name)

        categorySpinner.setSelection(
            ProductCategory.values().indexOf(product.category)
        )

        selectedExpirationDate = product.expirationDate

        val date = Instant.ofEpochMilli(product.expirationDate)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        dateButton.text = date.format(
            DateTimeFormatter.ofPattern("dd MMM yyyy")
        )

        if (product.quantity != null) {
            quantityInput.setText(product.quantity.toString())

            val unitPosition = (unitSpinner.adapter as ArrayAdapter<String>)
                .getPosition(product.unit)

            if (unitPosition >= 0) {
                unitSpinner.setSelection(unitPosition)
            }
        }

        selectedImageBytes = product.image

        if (product.image != null) {
            val bitmap = BitmapFactory.decodeByteArray(
                product.image,
                0,
                product.image.size
            )

            photoImageView.setImageBitmap(bitmap)
        }
    }

    private fun createThumbnail(bitmap: Bitmap): Bitmap {

        val maxSize = 256

        val scale = minOf(
            maxSize.toFloat() / bitmap.width,
            maxSize.toFloat() / bitmap.height,
            1f
        )

        val width = (bitmap.width * scale).toInt()

        val height = (bitmap.height * scale).toInt()

        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

}