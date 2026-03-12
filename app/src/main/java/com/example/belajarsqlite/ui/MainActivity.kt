package com.example.belajarsqlite.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.belajarsqlite.adapter.NoteAdapter
import com.example.belajarsqlite.databinding.ActivityMainBinding
import com.example.belajarsqlite.db.NoteHelper
import com.example.belajarsqlite.entity.Note
import com.example.belajarsqlite.helper.MappingHelper
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(){
    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    private lateinit var adapter: NoteAdapter
    companion object{
        private const val EXTRA_STATE = "EXTRA_STATE"
    }
    val resultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        when (result.resultCode) {
            NoteAddUpdateActivity.RESULT_ADD -> {
                val note =
                    result.data?.getParcelableExtra<Note>(NoteAddUpdateActivity.EXTRA_NOTE) as Note

                adapter.addItem(note)
                binding.rvNotes.smoothScrollToPosition(adapter.itemCount - 1)

                showSnackbarMessage("Satu item berhasil ditambahkan")
            }
            NoteAddUpdateActivity.RESULT_UPDATE -> {
                val note =
                    result.data?.getParcelableExtra<Note>(NoteAddUpdateActivity.EXTRA_NOTE) as Note

                val position =
                    result.data?.getIntExtra(NoteAddUpdateActivity.EXTRA_POSITION, 0) as Int

                adapter.updateItem(position, note)
                binding.rvNotes.smoothScrollToPosition(position)

                showSnackbarMessage("Satu item berhasil diubah")
            }
            NoteAddUpdateActivity.RESULT_DELETE -> {
                val position =
                    result.data?.getIntExtra(NoteAddUpdateActivity.EXTRA_POSITION, 0) as Int

                adapter.removeItem(position)

                showSnackbarMessage("Satu item berhasil dihapus")
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        supportActionBar?.title = "Notes"
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.setHasFixedSize(true)
        adapter = NoteAdapter(object : NoteAdapter.OnItemClickCallback {
            override fun onItemClicked(
                selectedNote: Note?,
                position: Int
            ) {
                val intent = Intent(this@MainActivity, NoteAddUpdateActivity::class.java)
                intent.putExtra(NoteAddUpdateActivity.EXTRA_NOTE, selectedNote)
                intent.putExtra(NoteAddUpdateActivity.EXTRA_POSITION, position)
                resultLauncher.launch(intent)
            }
        })
        binding.rvNotes.adapter = adapter
        binding.fabAdd.setOnClickListener {
            val intent = Intent(this@MainActivity, NoteAddUpdateActivity::class.java)
            resultLauncher.launch(intent)
        }

        if (savedInstanceState == null) {
            loadNotesAsync()
        } else {
            val list = savedInstanceState.getParcelableArrayList<Note>(EXTRA_STATE)
            if (list != null) {
                adapter.listNotes = list
            }
        }
    }

    private fun loadNotesAsync() {
        lifecycleScope.launch {
            binding.progressbar.visibility = View.VISIBLE

            val noteHelper = NoteHelper.getInstance(applicationContext)
            noteHelper.open()

            val deferredNotes = async(Dispatchers.IO) {
                val cursor = noteHelper.queryAll()
                MappingHelper.mapCursorToArrayList(cursor)
            }

            binding.progressbar.visibility = View.INVISIBLE

            val notes = deferredNotes.await()

            if (notes.isNotEmpty()) {
                adapter.listNotes = notes
            } else {
                adapter.listNotes = ArrayList()
                showSnackbarMessage("Tidak ada data saat ini")
            }
            noteHelper.close()
        }
    }
    private fun showSnackbarMessage(message: String) {
        Snackbar.make(binding.rvNotes, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putParcelableArrayList(EXTRA_STATE, adapter.listNotes)
        super.onSaveInstanceState(outState)
    }
}