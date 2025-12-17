package com.example.securepassgen

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.securepassgen.databinding.ActivitySavedPasswordsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SavedPasswordsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySavedPasswordsBinding
    private lateinit var db: AppDatabase
    private lateinit var adapter: PasswordAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavedPasswordsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)

        adapter = PasswordAdapter { passwordToDelete ->
            showDeleteConfirmation(passwordToDelete)
        }

        binding.rvPasswords.layoutManager = LinearLayoutManager(this)
        binding.rvPasswords.adapter = adapter

        lifecycleScope.launch {
            db.passwordDao().getAllPasswords().collect { list ->
                adapter.updateList(list)
            }
        }
    }

    private fun showDeleteConfirmation(password: PasswordEntity) {
        AlertDialog.Builder(this)
            .setTitle("Видалення")
            .setMessage("Видалити пароль для ${password.serviceName}?")
            .setPositiveButton("Так") { _, _ ->
                deletePassword(password)
            }
            .setNegativeButton("Ні", null)
            .show()
    }

    private fun deletePassword(password: PasswordEntity) {
        lifecycleScope.launch(Dispatchers.IO) {
            db.passwordDao().delete(password)

            withContext(Dispatchers.Main) {
                Toast.makeText(this@SavedPasswordsActivity, "Видалено!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}