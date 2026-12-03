package com.example.vocabularioinglesandroid

data class PalabraIngles(
    val id: Int,
    val palabraEn: String,
    val traduccionEs: String,
    val ejemploEn: String,
    val categoria: String,
    var vecesPracticada: Int = 0
)