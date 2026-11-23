package com.example.mindbridgeapp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.mindbridgeapp.data.local.entity.AssessmentAnswerEntity
import com.example.mindbridgeapp.data.local.entity.AssessmentEntity

data class AssessmentWithAnswers(
    @Embedded
    val assessment: AssessmentEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "assessmentId"
    )
    val answers: List<AssessmentAnswerEntity>
)
