package com.dementia.hometracker.domain.model

data class Room(
    val id: Long = 0L,
    val name: String,
    val anchorMacAddresses: List<String> = emptyList()
)
