package com.example.tasknight.domain.models

import kotlinx.serialization.json.Json

/** Decode the DataStore task representation, including omitted default fields. */
fun decodeGuestTasks(raw: String?): List<Task> =
    if (raw.isNullOrBlank()) emptyList()
    else Json { ignoreUnknownKeys = true; coerceInputValues = true }.decodeFromString<List<Task>>(raw)
