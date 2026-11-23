package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "assessment_answers",
    foreignKeys = [
        ForeignKey(
            entity = AssessmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["assessmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["assessmentId"])
    ]
)
data class AssessmentAnswerEntity(
    @PrimaryKey
    val id: String,
    val assessmentId: String,
    val questionId: String,
    val selectedScore: Int // 1 to 5
)
