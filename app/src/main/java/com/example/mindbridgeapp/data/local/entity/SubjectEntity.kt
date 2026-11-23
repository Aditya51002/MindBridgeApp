package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "subjects",
    indices = [
        Index(value = ["userId"])
    ]
)
data class SubjectEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val description: String?,
    val colorKey: String, // Hex or color token key
    val createdAt: Long,
    val updatedAt: Long
)
