package com.example.vocabularioinglesandroid

data class PalabraIngles(
    val id: String,
    val palabraEn: String,
    val traduccionEs: String,
    val ejemploEn: String,
    val categoria: String,
    var vecesPracticada: Int = 0
)