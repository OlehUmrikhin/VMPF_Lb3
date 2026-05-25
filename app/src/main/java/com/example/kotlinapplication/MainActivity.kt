package com.example.kotlinapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import android.content.Intent

class MainActivity : AppCompatActivity() {

    private lateinit var apiService: ExpressApiService
    private var authToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(ExpressApiService::class.java)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Введіть логін та пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val response = apiService.register(AuthRequest(username, password))
                    if (response.isSuccessful) {
                        Toast.makeText(this@MainActivity, "Реєстрація успішна! Тепер увійдіть.", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MainActivity, "Користувач вже існує", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Помилка з'єднання: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Введіть логін та пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val response = apiService.login(AuthRequest(username, password))

                    if (response.isSuccessful && response.body() != null) {
                        authToken = response.body()!!.token
                        val currentUsername = response.body()!!.username

                        Toast.makeText(this@MainActivity, "Вхід успішний!", Toast.LENGTH_SHORT).show()

                        val intent = Intent(this@MainActivity, BlogActivity::class.java)
                        intent.putExtra("TOKEN", authToken)
                        intent.putExtra("USERNAME", currentUsername)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@MainActivity, "Невірний логін або пароль", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Помилка з'єднання: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}