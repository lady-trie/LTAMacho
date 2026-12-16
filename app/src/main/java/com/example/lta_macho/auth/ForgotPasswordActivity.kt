package com.example.lta_macho.auth

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.lta_macho.databinding.ActivityForgotPasswordBinding

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Reset PIN / Lupa Password"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        binding.btnSubmitReset.setOnClickListener {
            val email = binding.etResetEmail.text.toString().trim()
            val newPass = binding.etNewPassword.text.toString().trim()

            if (email.isEmpty() || newPass.isEmpty()) {
                Toast.makeText(this, "Harap lengkapi email dan password baru!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userPref = getSharedPreferences("UserPref", Context.MODE_PRIVATE)
            val editor = userPref.edit()
            editor.putString("username", email)
            editor.putString("password", newPass)
            editor.apply()

            AlertDialog.Builder(this)
                .setTitle("Reset Password Berhasil")
                .setMessage("Kata sandi akun $email telah berhasil diperbarui. Silakan login kembali.")
                .setPositiveButton("Ke Halaman Login") { dialog, _ ->
                    dialog.dismiss()
                    finish()
                }
                .show()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}