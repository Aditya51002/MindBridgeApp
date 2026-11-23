package com.example.mindbridgeapp.feature.mood.data.mapper

import com.example.mindbridgeapp.data.local.entity.MoodEntity
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType

fun MoodEntity.toDomain(): MoodEntryDomain {
    return MoodEntryDomain(
        id = id,
        userId = userId,
        mood = MoodType.fromName(mood),
        intensity = intensity,
        note = note,
        createdAt = createdAt,
        updatedAt = updatedAt,
        localDate = localDate
    )
}

fun MoodEntryDomain.toEntity(): MoodEntity {
    return MoodEntity(
        id = id,
        userId = userId,
        mood = mood.name,
        intensity = intensity,
        note = note,
        createdAt = createdAt,
        updatedAt = updatedAt,
        localDate = localDate
    )
}
