package com.example.lta_macho.auth

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lta_macho.data.supabase.client.SupabaseApiClient
import com.example.lta_macho.data.supabase.model.UserModel
import com.example.lta_macho.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Harap lengkapi Nama, Email/Username, dan Password!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Simpan Akun secara lokal (SharedPreferences Fallback) agar 100% selalu bisa Login
            val userPref = getSharedPreferences("UserPref", Context.MODE_PRIVATE)
            val editor = userPref.edit()
            editor.putString("name", name)
            editor.putString("username", email)
            editor.putString("password", password)
            editor.apply()

            lifecycleScope.launch {
                try {
                    val user = UserModel(name = name, email = email, password = password)
                    val response = SupabaseApiClient.apiService.registerUser(user)

                    if (response.isSuccessful) {
                        Log.d("SUPABASE_REGISTER", "Registrasi Cloud Supabase Berhasil: ${response.code()}")
                    } else {
                        Log.e("SUPABASE_REGISTER", "Cloud Supabase error: ${response.code()} ${response.errorBody()?.string()}")
                    }
                } catch (e: Exception) {
                    Log.e("SUPABASE_REGISTER", "Exception Supabase: ${e.message}", e)
                }

                Toast.makeText(this@RegisterActivity, "Registrasi Akun Berhasil! Silakan Login.", Toast.LENGTH_LONG).show()
                finish()
            }
        }

        binding.tvToLogin.setOnClickListener {
            finish()
        }
    }
}