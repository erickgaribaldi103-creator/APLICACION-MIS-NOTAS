package com.egame.misnotas

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddNoteActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "note_id"
        const val EXTRA_TITLE = "note_title"
        const val EXTRA_CONTENT = "note_content"
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_note)

        // Adjust the interface for system bars and keyboard
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val padding = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.ime()
            )

            view.setPadding(
                padding.left,
                padding.top,
                padding.right,
                padding.bottom
            )

            insets
        }

        // Connect XML components with Kotlin
        val screenTitle = findViewById<TextView>(R.id.screenTitle)
        val titleInput = findViewById<EditText>(R.id.titleInput)
        val contentInput = findViewById<EditText>(R.id.contentInput)
        val saveNoteButton = findViewById<Button>(R.id.saveNoteButton)

        // Receive the note ID
        val noteId = intent.getLongExtra(EXTRA_ID, -1L)

        // Check if the user is editing an existing note
        if (noteId > 0) {

            screenTitle.setText(R.string.edit_note)
            saveNoteButton.setText(R.string.update_note)

            // Preserve user input during configuration changes
            if (savedInstanceState == null) {

                titleInput.setText(
                    intent.getStringExtra(EXTRA_TITLE)
                )

                contentInput.setText(
                    intent.getStringExtra(EXTRA_CONTENT)
                )
            }
        }

        // Handle the save button
        saveNoteButton.setOnClickListener {

            val title = titleInput.text.toString().trim()
            val content = contentInput.text.toString().trim()

            // Validate the note title
            if (title.isEmpty()) {

                titleInput.error =
                    getString(R.string.error_title)

                return@setOnClickListener
            }

            // Validate the note content
            if (content.isEmpty()) {

                contentInput.error =
                    getString(R.string.error_content)

                return@setOnClickListener
            }

            // Return the note information to MainActivity
            val resultIntent = Intent().apply {

                putExtra(EXTRA_ID, noteId)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_CONTENT, content)
            }

            setResult(Activity.RESULT_OK, resultIntent)

            // Close the current Activity
            finish()
        }
    }
}