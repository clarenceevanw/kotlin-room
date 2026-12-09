package com.codelab.c14240069.myfirstroom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.codelab.c14240069.myfirstroom.database.Note
import com.codelab.c14240069.myfirstroom.database.NoteRoomDatabase
import com.codelab.c14240069.myfirstroom.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var DB: NoteRoomDatabase

    private lateinit var adapterN: adapterNote
    private var arNote: MutableList<Note> = mutableListOf()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        DB = NoteRoomDatabase.getDatabase(this)
        adapterN = adapterNote(arNote)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val _fabAdd = binding.fabAdd
        _fabAdd.setOnClickListener {
            startActivity(Intent(this, TambahData::class.java))
        }

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapterN

        adapterN.setOnItemClickCallback(
            object : adapterNote.OnItemClickCallback {
                override fun delData(note: Note) {
                    CoroutineScope(Dispatchers.IO).launch {
                        DB.noteDao().delete(note)
                        val notes = DB.noteDao().selectAll()
                        Log.d("data ROOM", notes.toString())

                        withContext(Dispatchers.Main) {
                            adapterN.isiData(notes)
                        }
                    }
                }
            }
        )

        binding.etSearch.doOnTextChanged { text, start, before, count ->
            val filter = text?.toString().orEmpty().trim()
            val hasilFilter = if (filter.isEmpty()) {
                arNote
            } else {
                arNote.filter { item ->
                    item.judul.orEmpty().contains(
                        filter,
                        ignoreCase = true
                    ) || item.deskripsi.orEmpty().contains(
                        filter,
                        ignoreCase = true
                    )
                }
            }
            adapterN.isiData(hasilFilter)
        }
    }

    override fun onStart() {
        super.onStart()
        CoroutineScope(Dispatchers.IO).launch {
            arNote = DB.noteDao().selectAll()
            Log.d("data ROOM", arNote.toString())
            withContext(Dispatchers.Main) {
                adapterN.isiData(arNote)
            }
        }
    }
}