package com.egame.misnotas

import android.app.Activity
import android.content.Intent
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var databaseHelper: NoteDatabaseHelper
    private lateinit var notesAdapter: ArrayAdapter<Note>

    private val quoteExecutor =
        Executors.newSingleThreadExecutor()

    companion object {
        // Execute database operations outside the main thread
        private val databaseExecutor =
            Executors.newSingleThreadExecutor()
    }

    /// Receive data from AddNoteActivity
    private val addNoteLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == Activity.RESULT_OK) {

            val noteId = result.data?.getLongExtra(
                AddNoteActivity.EXTRA_ID, -1L
            ) ?: -1L

            val title = result.data?.getStringExtra(
                AddNoteActivity.EXTRA_TITLE
            )

            val content = result.data?.getStringExtra(
                AddNoteActivity.EXTRA_CONTENT
            )

            if (!title.isNullOrBlank() && !content.isNullOrBlank()) {

                if (noteId > 0) {

                    // Update an existing note
                    runDatabaseOperation(
                        action = {
                            databaseHelper.updateNote(
                                noteId, title, content
                            )
                        },
                        successMessage = R.string.note_updated
                    )

                } else {

                    // Insert a new note
                    runDatabaseOperation(
                        action = {
                            databaseHelper.insertNote(
                                title, content
                            ) != -1L
                        },
                        successMessage = R.string.note_saved
                    )
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Adjust the interface for system bars
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        // Initialize the local database
        databaseHelper = NoteDatabaseHelper(this)

        val notesList = findViewById<ListView>(R.id.notesList)
        val emptyMessage = findViewById<TextView>(R.id.emptyMessage)
        val addNoteButton = findViewById<Button>(R.id.addNoteButton)

        // Configure the notes adapter
        notesAdapter = object : ArrayAdapter<Note>(
            this,
            android.R.layout.simple_list_item_2,
            android.R.id.text1,
            mutableListOf<Note>()
        ) {

            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {

                val row = super.getView(
                    position,
                    convertView,
                    parent
                )

                getItem(position)?.let { note ->

                    row.findViewById<TextView>(
                        android.R.id.text1
                    ).text = note.title

                    row.findViewById<TextView>(
                        android.R.id.text2
                    ).text = note.content.take(80)
                }

                return row
            }
        }

        notesList.adapter = notesAdapter
        notesList.emptyView = emptyMessage

        // Open the note creation screen
        addNoteButton.setOnClickListener {

            val intent = Intent(
                this,
                AddNoteActivity::class.java
            )

            addNoteLauncher.launch(intent)
        }

        // Open a saved note
        notesList.setOnItemClickListener { _, _, position, _ ->

            notesAdapter.getItem(position)?.let { note ->
                showNote(note)
            }
        }

        // Load saved notes
        runDatabaseOperation()

        // Load a motivational quote
        loadMotivationalQuote()
    }

    // Execute database operations and refresh the notes list
    private fun runDatabaseOperation(
        action: () -> Boolean = { true },
        successMessage: Int? = null
    ) {

        databaseExecutor.execute {

            try {

                if (!action()) {
                    showMessage(R.string.database_error)
                    return@execute
                }

                val updatedNotes = databaseHelper.getAllNotes()

                runOnUiThread {

                    if (!isDestroyed && !isFinishing) {

                        notesAdapter.clear()
                        notesAdapter.addAll(updatedNotes)
                        notesAdapter.notifyDataSetChanged()

                        successMessage?.let {
                            showMessage(it)
                        }
                    }
                }

            } catch (exception: SQLiteException) {

                showMessage(R.string.database_error)
            }
        }
    }

    // Display the complete note
    private fun showNote(note: Note) {

        AlertDialog.Builder(this)
            .setTitle(note.title)
            .setMessage(note.content)

            // Close the note
            .setPositiveButton(R.string.close_note, null)

            // Delete the note
            .setNegativeButton(R.string.delete_note) { _, _ ->

                confirmDelete(note)
            }

            // Edit the selected note
            .setNeutralButton(R.string.edit_note) { _, _ ->

                val editIntent = Intent(
                    this,
                    AddNoteActivity::class.java
                ).apply {

                    putExtra(AddNoteActivity.EXTRA_ID, note.id)
                    putExtra(AddNoteActivity.EXTRA_TITLE, note.title)
                    putExtra(AddNoteActivity.EXTRA_CONTENT, note.content)
                }

                addNoteLauncher.launch(editIntent)
            }

            .show()
    }

    // Confirm before deleting a note
    private fun confirmDelete(note: Note) {

        AlertDialog.Builder(this)
            .setTitle(R.string.delete_note)
            .setMessage(R.string.delete_confirmation)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete_note) { _, _ ->

                runDatabaseOperation(
                    action = {
                        databaseHelper.deleteNote(note.id)
                    },
                    successMessage = R.string.note_deleted
                )
            }
            .show()
    }

    // Retrieve a motivational quote in the background
    private fun loadMotivationalQuote() {

        quoteExecutor.execute {

            val quote = QuoteService.getRandomQuote()

            runOnUiThread {

                if (!isDestroyed && !isFinishing) {

                    if (quote != null) {

                        val quoteText =
                            findViewById<TextView>(R.id.quoteText)

                        quoteText.text = quote
                    }
                }
            }
        }
    }

    // Display feedback messages
    private fun showMessage(message: Int) {

        runOnUiThread {

            if (!isDestroyed && !isFinishing) {

                Toast.makeText(
                    this,
                    message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Release application resources
    override fun onDestroy() {

        quoteExecutor.shutdownNow()

        databaseExecutor.execute {
            databaseHelper.close()
        }

        super.onDestroy()
    }
}