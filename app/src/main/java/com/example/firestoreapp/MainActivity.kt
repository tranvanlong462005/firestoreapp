package com.example.firestoreapp

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QueryDocumentSnapshot

class MainActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProductAdapter
    private val productList = ArrayList<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        FirebaseFirestore.setLoggingEnabled(true)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        val btnAdd: FloatingActionButton = findViewById(R.id.btnAdd)

        // Cài đặt RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ProductAdapter(this, productList, db)
        recyclerView.adapter = adapter

        // Nút thêm sản phẩm
        btnAdd.setOnClickListener { showAddDialog() }

        // Tải dữ liệu Realtime từ Firestore
        loadData()
    }

    // 🔁 Tải dữ liệu realtime từ Firestore
    private fun loadData() {
        db.collection("products").addSnapshotListener { value, error ->
            if (error != null) {
                Toast.makeText(this, "Lỗi tải dữ liệu!", Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }

            productList.clear()
            for (doc: QueryDocumentSnapshot in value!!) {
                val product = doc.toObject(Product::class.java)
                product.id = doc.id
                productList.add(product)
            }
            adapter.notifyDataSetChanged()
        }
    }

    // ➕ Hiển thị dialog thêm sản phẩm
    private fun showAddDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add, null)
        val edtName = view.findViewById<EditText>(R.id.edtName)
        val edtDesc = view.findViewById<EditText>(R.id.edtDesc)
        val edtUrl = view.findViewById<EditText>(R.id.edtUrl)

        AlertDialog.Builder(this)
            .setTitle("Thêm sản phẩm")
            .setView(view)
            .setPositiveButton("THÊM") { _, _ ->
                val name = edtName.text.toString().trim()
                val desc = edtDesc.text.toString().trim()
                val url = edtUrl.text.toString().trim()

                // Kiểm tra rỗng
                if (name.isEmpty() || desc.isEmpty() || url.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val data = hashMapOf(
                    "name" to name,
                    "description" to desc,
                    "imageUrl" to url
                )

                db.collection("products")
                    .add(data)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đã thêm sản phẩm!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi khi thêm sản phẩm: ${e.message}", Toast.LENGTH_LONG).show()
                    }

            }
            .setNegativeButton("HỦY", null)
            .show()
    }
}
