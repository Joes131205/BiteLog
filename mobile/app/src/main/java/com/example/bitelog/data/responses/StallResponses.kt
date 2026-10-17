package com.example.bitelog.data.responses

import com.example.bitelog.data.models.Stall

data class StallListResponse(
    val success: Boolean,
    val stalls: List<Stall>
)

data class StallDetailResponse(
    val success: Boolean,
    val stall: Stall?
)