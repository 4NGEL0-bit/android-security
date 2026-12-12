package com.student.securenotes.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.SearchView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.student.securenotes.MyApp
import com.student.securenotes.R
import com.student.securenotes.data.database.Note
import com.student.securenotes.ui.adapters.NotesAdapter
import com.student.securenotes.ui.editor.EditorActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyTextView: TextView
    private lateinit var searchView: SearchView
    private lateinit var fab: FloatingActionButton
    private lateinit var adapter: NotesAdapter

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

        setContentView(R.layout.activity_home)

        initViews()
        setupRecyclerView()
        setupFab()
        setupSearch()
        observeNotes()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewNotes)
        emptyTextView = findViewById(R.id.textViewEmpty)
        searchView = findViewById(R.id.searchView)
        fab = findViewById(R.id.fabAddNote)
    }

    private fun setupRecyclerView() {
        adapter = NotesAdapter(
            onNoteClick = { note ->
                openEditor(note.id)
            },
            onNoteLongClick = { note ->
                showDeleteDialog(note)
                true
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupFab() {
        fab.setOnClickListener {
            openEditor(null)
        }
    }

    private fun setupSearch() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrBlank()) {
                    observeNotes()
                } else {
                    searchNotes(newText)
                }
                return true
            }
        })
    }

    private fun observeNotes() {
        lifecycleScope.launch {
            repository.allNotes.collectLatest { notes ->
                updateUI(notes)
            }
        }
    }

    private fun searchNotes(query: String) {
        lifecycleScope.launch {
            repository.searchNotes(query).collectLatest { notes ->
                updateUI(notes)
            }
        }
    }

    private fun updateUI(notes: List<Note>) {
        adapter.submitList(notes)
        if (notes.isEmpty()) {
            emptyTextView.visibility = TextView.VISIBLE
            recyclerView.visibility = RecyclerView.GONE
        } else {
            emptyTextView.visibility = TextView.GONE
            recyclerView.visibility = RecyclerView.VISIBLE
        }
    }

    private fun openEditor(noteId: Int?) {
        // 🔒 SECURITY: Using explicit intent only
        val intent = Intent(this, EditorActivity::class.java)
        noteId?.let {
            intent.putExtra("NOTE_ID", it)
        }
        startActivity(intent)
    }

    private fun showDeleteDialog(note: Note) {
        AlertDialog.Builder(this)
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete '${note.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                deleteNote(note)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteNote(note: Note) {
        lifecycleScope.launch {
            repository.deleteNote(note)
            Toast.makeText(this@HomeActivity, "Note deleted", Toast.LENGTH_SHORT).show()
        }
    }
}