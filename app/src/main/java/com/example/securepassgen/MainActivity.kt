package com.example.securepassgen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.securepassgen.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    // Оголошуємо доступ до бази даних
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ініціалізуємо базу даних
        db = AppDatabase.getDatabase(this)

        setupSeekBar()

        binding.btnGenerate.setOnClickListener { generatePassword() }
        binding.btnCopy.setOnClickListener { copyToClipboard() }

        binding.btnSave.setOnClickListener {
            val currentPassword = binding.tvPasswordResult.text.toString()
            if (currentPassword == "..." || currentPassword.isEmpty()) {
                Toast.makeText(this, "Спочатку згенеруйте пароль!", Toast.LENGTH_SHORT).show()
            } else {
                showSaveDialog(currentPassword)
            }
        }

        binding.btnOpenHistory.setOnClickListener {
            val intent = android.content.Intent(this, SavedPasswordsActivity::class.java)
            startActivity(intent)
        }
    }

    // Функція показу діалогового вікна
    private fun showSaveDialog(passwordToSave: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_save, null)
        val etService = dialogView.findViewById<EditText>(R.id.etServiceName)
        val etUser = dialogView.findViewById<EditText>(R.id.etUsername)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Зберегти") { _, _ ->
                val service = etService.text.toString()
                val username = etUser.text.toString()

                if (service.isNotBlank()) {
                    saveToDatabase(service, username, passwordToSave)
                } else {
                    Toast.makeText(this, "Введіть назву сервісу!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Скасувати", null)
            .create()
            .show()
    }

    // Функція запису в базу
    private fun saveToDatabase(service: String, username: String, pass: String) {
        lifecycleScope.launch(Dispatchers.IO) {

            // Шифрування паролю
            val encryptedPassword = SecurityUtils.encrypt(pass)

            val newEntry = PasswordEntity(
                serviceName = service,
                username = username,
                password = encryptedPassword
            )

            db.passwordDao().insert(newEntry)

            withContext(Dispatchers.Main) {
                Toast.makeText(applicationContext, "Пароль для $service збережено (зашифровано)!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSeekBar() {
        binding.sbLength.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvLabelLength.text = "Довжина пароля: $progress"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun generatePassword() {
        val length = binding.sbLength.progress
        val useUpper = binding.cbUppercase.isChecked
        val useNumbers = binding.cbNumbers.isChecked
        val useSymbols = binding.cbSymbols.isChecked
        val newPassword = PasswordGenerator.generate(length, useUpper, useNumbers, useSymbols)
        binding.tvPasswordResult.text = newPassword
    }

    private fun copyToClipboard() {
        val password = binding.tvPasswordResult.text.toString()
        if (password == "..." || password.isEmpty()) return
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Generated Password", password)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Пароль скопійовано!", Toast.LENGTH_SHORT).show()
    }
}