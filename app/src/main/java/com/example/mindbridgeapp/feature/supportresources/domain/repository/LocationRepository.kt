package com.example.mindbridgeapp.feature.supportresources.domain.repository

import com.example.mindbridgeapp.feature.supportresources.domain.model.LocationResult

interface LocationRepository {
    suspend fun getCurrentLocation(): LocationResult
}
