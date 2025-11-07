package com.example.firestoreapp


import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.squareup.picasso.Picasso

class ProductAdapter(
    private val context: Context,
    private val list: ArrayList<Product>,
    private val db: FirebaseFirestore
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtName)
        val txtDesc: TextView = view.findViewById(R.id.txtDesc)
        val img: ImageView = view.findViewById(R.id.img)
        val btnEdit: Button = view.findViewById(R.id.btnEdit)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false)
        return ViewHolder(v)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = list[position]
        holder.txtName.text = p.name
        holder.txtDesc.text = p.description
        if (p.imageUrl.isNotEmpty())
            Picasso.get().load(p.imageUrl).into(holder.img)

        holder.btnDelete.setOnClickListener {
            p.id?.let { db.collection("products").document(it).delete() }
        }

        holder.btnEdit.setOnClickListener {
            showEditDialog(p)
        }
    }

    private fun showEditDialog(p: Product) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_add, null)
        val edtName = view.findViewById<EditText>(R.id.edtName)
        val edtDesc = view.findViewById<EditText>(R.id.edtDesc)
        val edtUrl = view.findViewById<EditText>(R.id.edtUrl)

        edtName.setText(p.name)
        edtDesc.setText(p.description)
        edtUrl.setText(p.imageUrl)

        AlertDialog.Builder(context)
            .setTitle("Sửa sản phẩm")
            .setView(view)
            .setPositiveButton("Cập nhật") { _, _ ->
                p.id?.let {
                    db.collection("products").document(it)
                        .update(
                            "name", edtName.text.toString(),
                            "description", edtDesc.text.toString(),
                            "imageUrl", edtUrl.text.toString()
                        )
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}