package com.example.expirationtracker.adapters

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.expirationtracker.R
import com.example.expirationtracker.database.Product
import com.example.expirationtracker.models.ProductState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class ProductAdapter(private var products: List<Product>,
                     private val onProductClick: (Product) -> Unit,
                     private val onProductLongClick: (Product) -> Unit): RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {
    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)

        return ProductViewHolder(view)
    }
    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int
    ) {
        val product = products[position]

        holder.name.text = product.name
        holder.category.text = product.category.toString()
        holder.date.text =  Instant.ofEpochMilli(product.expirationDate)
            .atZone(ZoneId.systemDefault())
            .toLocalDate().toString()

        if (product.quantity != null) {
            holder.quantity.visibility = View.VISIBLE
            holder.quantity.text = holder.itemView.context.getString(
                R.string.product_quantity,
                product.quantity.toString(),
                product.unit
            )
        } else {
            holder.quantity.visibility = View.GONE
        }

        if (product.image != null) {
            holder.photo.setImageBitmap(
                BitmapFactory.decodeByteArray(
                    product.image,
                    0,
                    product.image.size
                )
            )
        } else {
            holder.photo.setImageResource(R.drawable.no_product_image)
        }

        if (product.state == ProductState.ThrownAway) {
            holder.state.text = holder.itemView.context.getString(R.string.thrown_away)
            holder.state.visibility = View.VISIBLE
        } else {
            val expirationDate = Instant.ofEpochMilli(product.expirationDate)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()

            if (expirationDate.isBefore(LocalDate.now())) {
                holder.state.text = holder.itemView.context.getString(R.string.expired_not_thrown_away)
                holder.state.visibility = View.VISIBLE
            } else {
                holder.state.visibility = View.GONE
            }
        }

        holder.itemView.setOnClickListener {
            val position = holder.bindingAdapterPosition

            if (position != RecyclerView.NO_POSITION) {
                onProductClick(products[position])
            }
        }

        holder.itemView.setOnLongClickListener {
            val position = holder.bindingAdapterPosition

            if (position != RecyclerView.NO_POSITION) {
                onProductLongClick(products[position])
            }

            true
        }
    }
    override fun getItemCount(): Int{
        return products.size
    }
    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val name: TextView = itemView.findViewById(R.id.Name)

        val category: TextView = itemView.findViewById(R.id.Category)
        val date: TextView = itemView.findViewById(R.id.Date)
        val quantity: TextView = itemView.findViewById(R.id.Quantity)
        val photo: ImageView = itemView.findViewById(R.id.Photo)

        val state: TextView = itemView.findViewById(R.id.Status)

    }
}