
package com.franlop.android_firebase.ui.screens.db

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.franlop.android_firebase.model.Note
import com.franlop.android_firebase.utils.FireStoreManager
import kotlinx.coroutines.launch

@Composable
fun NotesScreen(
    fireStoreManager: FireStoreManager
) {
    // Obtener las notas de Firebase
    val notes by fireStoreManager.getNotes()
        .collectAsState(initial = emptyList())

    // Controlar el diálogo para agregar notas
    var showAddNoteDialog by remember {
        mutableStateOf(false)
    }

    // Controlar los campos de texto
    var title by remember {
        mutableStateOf("")
    }

    var content by remember {
        mutableStateOf("")
    }

    // Controlar el diálogo para eliminar
    var noteToDelete by remember {
        mutableStateOf<Note?>(null)
    }

    // Ejecutar operaciones asíncronas
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Color.DarkGray,

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    showAddNoteDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar nota"
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.DarkGray)
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            Text(
                text = "Notas",
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Comprobar si existen notas
            if (notes.isNotEmpty()) {

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(notes) { note ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.LightGray
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {

                                Text(
                                    text = note.title,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Text(
                                    text = note.content,
                                    color = Color.DarkGray
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                IconButton(
                                    onClick = {
                                        noteToDelete = note
                                    },
                                    modifier = Modifier.align(
                                        Alignment.End
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar nota",
                                        tint = Color.Red
                                    )
                                }
                            }
                        }
                    }
                }

            } else {

                // Mensaje cuando no existen notas
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No se encontraron notas",
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    // Diálogo para agregar una nota
    if (showAddNoteDialog) {

        AlertDialog(
            onDismissRequest = {
                showAddNoteDialog = false
            },
            title = {
                Text("Agregar nota")
            },
            text = {
                Column {

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                        },
                        label = {
                            Text("Título")
                        },
                        singleLine = true
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    OutlinedTextField(
                        value = content,
                        onValueChange = {
                            content = it
                        },
                        label = {
                            Text("Contenido")
                        },
                        minLines = 3
                    )
                }
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        if (title.isNotBlank() && content.isNotBlank()) {

                            val note = Note(
                                title = title,
                                content = content
                            )

                            scope.launch {
                                try {
                                    fireStoreManager.addNote(note)

                                    title = ""
                                    content = ""
                                    showAddNoteDialog = false

                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        }
                    }
                ) {
                    Text("Agregar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showAddNoteDialog = false
                        title = ""
                        content = ""
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo para confirmar la eliminación
    noteToDelete?.let { note ->

        AlertDialog(
            onDismissRequest = {
                noteToDelete = null
            },
            title = {
                Text("Eliminar nota")
            },
            text = {
                Text("¿Estás seguro de que deseas eliminar esta nota?")
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        scope.launch {
                            try {
                                note.id?.let {
                                    fireStoreManager.deleteNote(it)
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }

                            noteToDelete = null
                        }
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        noteToDelete = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
