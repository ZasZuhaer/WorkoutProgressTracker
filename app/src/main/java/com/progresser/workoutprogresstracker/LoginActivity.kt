package com.progresser.workoutprogresstracker

import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout


class LoginActivity : AppCompatActivity() {
    private lateinit var usernameInput: TextInputEditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var messageBox: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        usernameInput = findViewById(R.id.username_field)
        passwordInput = findViewById(R.id.password_field)
        loginButton = findViewById(R.id.login_button)
        messageBox = findViewById(R.id.login_message)

        fun launchDashboard(){
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        loginButton.setOnClickListener{
            val username = usernameInput.text?.toString().orEmpty()
            val password = passwordInput.text?.toString().orEmpty()

            if(username.isBlank()){
                messageBox.text = "Please enter your username"
            }
            else if (password.isBlank()){
                messageBox.text = "Please enter your password"
            }
            else if (username == "zaszuhaer" && password == "12345678"){
                messageBox.text = ""
                val sharedPref = getSharedPreferences("WptAuthPref", MODE_PRIVATE)
                val editPref = sharedPref.edit()
                editPref.putBoolean("isLoggedIn", true)
                editPref.apply()
                launchDashboard()
            }
            else {
                messageBox.text = "Invalid password"
            }

        }

    }
}