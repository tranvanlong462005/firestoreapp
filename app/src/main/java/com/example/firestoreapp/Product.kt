package com.example.firestoreapp

data class Product(
    var id: String? = null,
    var name: String = "",
    var description: String = "",
    var imageUrl: String = ""
)