package com.franlop.android_firebase.utils

import android.content.Context
import com.franlop.android_firebase.model.Note
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FireStoreManager(context: Context) {
    private val db = FirebaseFirestore.getInstance()
    private val notesCollection = db.collection("notes")
    private val authManager = AuthManager(context)

    suspend fun addNote(note: Note) {
        val uid = authManager.getCurrentUser()?.uid.orEmpty()
        val docRef = notesCollection.document()
        val noteWithId = note.copy(id = docRef.id, userId = uid)
        docRef.set(noteWithId).await()
    }

    suspend fun deleteNote(noteId: String) {
        if (noteId.isNotEmpty()) {
            notesCollection.document(noteId).delete().await()
        }
    }

    fun getNotes(): Flow<List<Note>> {
        val uid = authManager.getCurrentUser()?.uid
        return callbackFlow {
            val subscription = notesCollection.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val notes = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Note::class.java)?.copy(id = doc.id)
                    }
                    trySend(notes.filter { it.userId == uid })
                }
            }
            awaitClose { subscription.remove() }
        }
    }

    fun getNotesFlow(): Flow<List<Note>> = getNotes()
}

typealias FirestoreManager = FireStoreManager
