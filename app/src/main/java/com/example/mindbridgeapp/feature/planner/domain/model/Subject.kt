package com.example.mindbridgeapp.feature.planner.domain.model

data class Subject(
    val id: String,
    val userId: String,
    val name: String,
    val description: String? = null,
    val colorKey: String = "#8B7CF6",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
