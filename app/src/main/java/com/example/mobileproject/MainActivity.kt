package com.example.mobileproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.room.Room
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Инициализируем базу данных
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "notes-database"
        ).build()

        val noteDao = db.noteDao()

        setContent {
            NotesApp(noteDao)
        }
    }
}

@Composable
fun NotesApp(noteDao: NoteDao) {
    var text by remember { mutableStateOf("") }

    // Подписываемся на поток данных из базы.
    // Как только в базе что-то изменится, UI перерисуется сам.
    val notes by noteDao.getAllNotes().collectAsState(initial = emptyList())

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Введите заметку") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (text.isNotBlank()) {
                    val newNote = Note(content = text)
                    // Запись в базу должна быть в корутине
                    scope.launch {
                        noteDao.insertNote(newNote)
                        text = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Добавить в базу")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(notes) { note ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = note.isDone,
                            onCheckedChange = { isChecked ->
                                scope.launch {
                                    noteDao.insertNote(note.copy(isDone = isChecked))
                                }
                            }
                        )

                        Text(
                            text = note.content,
                            modifier = Modifier.weight(1f).padding(start = 8.dp),
                            style = LocalTextStyle.current.copy(
                                textDecoration = if (note.isDone) TextDecoration.LineThrough else TextDecoration.None
                            )
                        )

                        IconButton(onClick = {
                            scope.launch {
                                noteDao.deleteNote(note)
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}