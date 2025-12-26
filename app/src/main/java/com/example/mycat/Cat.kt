package com.example.mycat

data class Cat(
    val id: String,
    val name: String,
    val rarity: String,
    val imageResId: Int,
    val description: String,
    val baseClickValue: Int = 1,
    val unlockCost: Int = 0
)