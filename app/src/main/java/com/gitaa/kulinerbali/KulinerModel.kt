package com.gitaa.kulinerbali

data class Kuliner(
    val id: String,
    val name: String,
    val category: String,
    val type: String,
    val description: String,
    val history: String,
    val ingredients: List<String>,
    val cooking_steps: List<String>,
    val reference_url: String,
    val youtube_url: String,
    val image_name: String = ""
)