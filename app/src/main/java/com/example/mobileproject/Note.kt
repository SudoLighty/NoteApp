package com.example.mobileproject

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes_table")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // ID будет создаваться автоматически
    val content: String,
    val isDone: Boolean = false
)