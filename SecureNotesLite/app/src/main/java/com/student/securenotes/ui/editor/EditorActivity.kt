package com.student.securenotes.ui.editor

import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.student.securenotes.MyApp
import com.student.securenotes.R
import com.student.securenotes.data.database.Note
import com.student.securenotes.utils.InputValidator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EditorActivity : AppCompatActivity() {

    private lateinit var titleEditText: EditText
    private lateinit var contentEditText: EditText
    private lateinit var saveButton: Button
    private lateinit var lastEditedTextView: TextView

    private var currentNoteId: Int? = null

    private val repository by lazy {
        (application as MyApp).repository
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔒 SECURITY: Prevent screenshots and hide from recent apps
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContentView(R.layout.activity_editor)

        initViews()
        loadNoteIfEditing()
        setupSaveButton()
    }

    private fun initViews() {
        titleEditText = findViewById(R.id.editTextTitle)
        contentEditText = findViewById(R.id.editTextContent)
        saveButton = findViewById(R.id.buttonSave)
        lastEditedTextView = findViewById(R.id.textViewLastEdited)
    }

    private fun loadNoteIfEditing() {
        currentNoteId = intent.getIntExtra("NOTE_ID", -1).takeIf { it != -1 }

        currentNoteId?.let { id ->
            lifecycleScope.launch {
                repository.getNoteById(id)?.let { note ->
                    titleEditText.setText(note.title)
                    contentEditText.setText(note.content)
                    lastEditedTextView.text = "Last edited: ${formatDate(note.lastEdited)}"
                }
            }
        }
    }

    private fun setupSaveButton() {
        saveButton.setOnClickListener {
            saveNote()
        }
    }

    private fun saveNote() {
        val title = titleEditText.text.toString()
        val content = contentEditText.text.toString()

        // 🔒 SECURITY: Input validation
        when (val result = InputValidator.validateNote(title, content)) {
            is InputValidator.ValidationResult.Error -> {
                Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                return
            }
            is InputValidator.ValidationResult.Success -> {
                // Continue saving
            }
        }

        val sanitizedTitle = InputValidator.sanitizeTitle(title)
        val sanitizedContent = InputValidator.sanitizeContent(content)

        lifecycleScope.launch {
            if (currentNoteId != null) {
                // Update existing note
                val updatedNote = Note(
                    id = currentNoteId!!,
                    title = sanitizedTitle,
                    content = sanitizedContent,
                    lastEdited = System.currentTimeMillis()
                )
                repository.updateNote(updatedNote)
                Toast.makeText(this@EditorActivity, "Note updated", Toast.LENGTH_SHORT).show()
            } else {
                // Create new note
                val newNote = Note(
                    title = sanitizedTitle,
                    content = sanitizedContent
                )
                repository.insertNote(newNote)
                Toast.makeText(this@EditorActivity, "Note saved", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}