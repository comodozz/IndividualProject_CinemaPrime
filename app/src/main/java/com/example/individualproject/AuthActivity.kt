package com.example.individualproject

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val session = SessionManager(this)

        if (session.isLoggedIn()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_auth)

        val database = CinemaDB.getDatabase(this)

        val loginInput = findViewById<EditText>(R.id.login_input)
        val passwordInput = findViewById<EditText>(R.id.password_input)
        val loginButton = findViewById<MaterialButton>(R.id.login_button)

        loginButton.setOnClickListener {

            val login = loginInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Введите логин и пароль",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                database.ensureDemoData()

                val user = database.userDao().login(login, password)

                if (user == null) {
                    Toast.makeText(
                        this@AuthActivity,
                        "Неверный логин или пароль",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    session.saveUser(user)

                    startActivity(
                        Intent(this@AuthActivity, MainActivity::class.java)
                    )
                    finish()
                }
            }
        }
    }
}
