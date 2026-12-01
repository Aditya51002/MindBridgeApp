package com.example.mindbridgeapp.feature.planner.data.mapper

import com.example.mindbridgeapp.data.local.entity.StudyPlanEntity
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlanSource
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlanStatus

fun StudyPlanEntity.toDomain(): StudyPlan = StudyPlan(
    id = id,
    userId = userId,
    title = title,
    description = description,
    status = StudyPlanStatus.fromName(status),
    source = StudyPlanSource.fromName(source),
    generationId = generationId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    acceptedAt = acceptedAt,
    timezone = timezone
)

fun StudyPlan.toEntity(): StudyPlanEntity = StudyPlanEntity(
    id = id,
    userId = userId,
    title = title,
    description = description,
    status = status.name,
    source = source.name,
    generationId = generationId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    acceptedAt = acceptedAt,
    timezone = timezone
)
