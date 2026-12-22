package com.egame.misnotas

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class NoteDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "notes.db", null, 1) {

    // Create the notes table
    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    // Handle future database migrations
    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Version 1 does not require migrations yet
        throw IllegalStateException(
            "Database migration required"
        )
    }

    // Insert a new note
    fun insertNote(title: String, content: String): Long {

        val values = ContentValues().apply {
            put("title", title)
            put("content", content)
        }

        return writableDatabase.insert(
            "notes",
            null,
            values
        )
    }

    // Retrieve all saved notes
    fun getAllNotes(): List<Note> {

        val notes = mutableListOf<Note>()

        readableDatabase.query(
            "notes",
            arrayOf("id", "title", "content"),
            null,
            null,
            null,
            null,
            "id DESC"
        ).use { cursor ->

            while (cursor.moveToNext()) {

                val note = Note(
                    id = cursor.getLong(0),
                    title = cursor.getString(1),
                    content = cursor.getString(2)
                )

                notes.add(note)
            }
        }

        return notes
    }

    // Update an existing note by its ID
    fun updateNote(
        id: Long,
        title: String,
        content: String
    ): Boolean {

        val values = ContentValues().apply {
            put("title", title)
            put("content", content)
        }

        val updatedRows = writableDatabase.update(
            "notes",
            values,
            "id = ?",
            arrayOf(id.toString())
        )

        return updatedRows > 0
    }

    // Delete a note by its ID
    fun deleteNote(id: Long): Boolean {

        val deletedRows = writableDatabase.delete(
            "notes",
            "id = ?",
            arrayOf(id.toString())
        )

        return deletedRows > 0
    }
}