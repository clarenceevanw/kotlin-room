package com.codelab.c14240069.myfirstroom

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.codelab.c14240069.myfirstroom.database.Note
import com.codelab.c14240069.myfirstroom.database.NoteRoomDatabase
import com.codelab.c14240069.myfirstroom.databinding.ActivityTambahDataBinding
import com.codelab.c14240069.myfirstroom.helper.DateHelper.getCurrentDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

class TambahData : AppCompatActivity() {
    private lateinit var binding: ActivityTambahDataBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTambahDataBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val _etJudul = binding.etJudul
        val _etDeskripsi = binding.etDeskripsi
        val _btnTambah = binding.btnTambah
        val _btnUpdate = binding.btnUpdate

        val DB = NoteRoomDatabase.getDatabase(this)
        var tanggal: String = getCurrentDate()

        _btnTambah.setOnClickListener {
            CoroutineScope(Dispatchers.IO).async {
                DB.noteDao().insert(
                    Note(
                        id = 0,
                        judul = _etJudul.text.toString(),
                        deskripsi = _etDeskripsi.text.toString(),
                        tanggal
                    )
                )
                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }
    }
}