package com.example.todoapp.data.remote

import com.example.todoapp.data.Todo

/**
 * Firebase Firestore implementation of [RemoteTaskDataSource].
 *
 * ┌─────────────────────────────────────────────────────────────────────
 * │ SETUP REQUIRED — this is a stub until Firebase is configured:
 * │
 * │ 1. Create a Firebase project at https://console.firebase.google.com
 * │ 2. Download google-services.json → place in app/ directory
 * │ 3. Add to project-level build.gradle.kts:
 * │       classpath("com.google.gms:google-services:4.4.2")
 * │ 4. Add to app-level build.gradle.kts:
 * │       plugins { id("com.google.gms.google-services") }
 * │       implementation(platform("com.google.firebase:firebase-bom:33.1.1"))
 * │       implementation("com.google.firebase:firebase-firestore-ktx")
 * │ 5. Uncomment the Firebase code below.
 * └─────────────────────────────────────────────────────────────────────
 *
 * Architecture: offline-first — local Room DB is the source of truth.
 * Remote pushes happen on a best-effort basis after local writes.
 * Conflict resolution: last-write-wins (timestamp-based).
 */
class FirebaseTaskDataSource : RemoteTaskDataSource {

    // private val firestore = Firebase.firestore
    // private val tasksCollection = firestore.collection("tasks")

    override suspend fun pushTask(todo: Todo) {
        // val data = mapOf(
        //     "id" to todo.id,
        //     "title" to todo.title,
        //     "isCompleted" to todo.isCompleted,
        //     "createdAt" to todo.createdAt,
        //     "dueDate" to todo.dueDate,
        //     "category" to todo.category,
        //     "priority" to todo.priority,
        //     "tags" to todo.tags,
        //     "lastModified" to System.currentTimeMillis()
        // )
        // tasksCollection.document(todo.id.toString()).set(data).await()
    }

    override suspend fun pushAllTasks(todos: List<Todo>) {
        // val batch = firestore.batch()
        // todos.forEach { todo ->
        //     val ref = tasksCollection.document(todo.id.toString())
        //     batch.set(ref, todo.toMap())
        // }
        // batch.commit().await()
    }

    override suspend fun deleteTask(todoId: Int) {
        // tasksCollection.document(todoId.toString()).delete().await()
    }

    override suspend fun fetchAllTasks(): List<Todo> {
        // val snapshot = tasksCollection.get().await()
        // return snapshot.documents.mapNotNull { doc ->
        //     Todo(
        //         id = (doc.getLong("id") ?: 0).toInt(),
        //         title = doc.getString("title") ?: "",
        //         isCompleted = doc.getBoolean("isCompleted") ?: false,
        //         createdAt = doc.getLong("createdAt") ?: 0L,
        //         dueDate = doc.getLong("dueDate"),
        //         category = doc.getString("category") ?: "General",
        //         priority = (doc.getLong("priority") ?: 0).toInt(),
        //         tags = (doc.get("tags") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
        //     )
        // }
        return emptyList()
    }
}
