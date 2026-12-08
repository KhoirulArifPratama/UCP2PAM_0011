package com.example.ternakku.data.model

/** Data sesi login yang disimpan di DataStore. */
data class Session(
    val token: String,
    val userId: String,
    val username: String
)
