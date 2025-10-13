package com.progresser.workoutprogresstracker

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var usernameInput: TextInputEditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var registerButton: Button
    private lateinit var messageBox: TextView
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPref = getSharedPreferences("WptAuthPref", MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("isLoggedIn", false)
        val username = sharedPref.getString("loggedInUsername", null)

        if (isLoggedIn && username != null) {
            // User is already logged in, skip login screen
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        setContentView(R.layout.activity_login)

        usernameInput = findViewById(R.id.username_field)
        passwordInput = findViewById(R.id.password_field)
        loginButton = findViewById(R.id.login_button)
        registerButton = findViewById(R.id.register_button)
        messageBox = findViewById(R.id.login_message)

        // Initialize Firestore
        db = FirebaseFirestore.getInstance()

        fun launchDashboard() {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        loginButton.setOnClickListener {
            val username = usernameInput.text?.toString()?.trim().orEmpty()
            val password = passwordInput.text?.toString()?.trim().orEmpty()

            if (username.isBlank()) {
                messageBox.text = "Please enter your username"
                return@setOnClickListener
            }
            if (password.isBlank()) {
                messageBox.text = "Please enter your password"
                return@setOnClickListener
            }

            messageBox.text = "Checking credentials..."

            // Query Firestore
            db.collection("users")
                .whereEqualTo("username", username)
                .get()
                .addOnSuccessListener { result ->
                    if (!result.isEmpty) {
                        val document = result.documents[0]
                        val storedPassword = document.getString("password")

                        if (storedPassword == password) {
                            val sharedPref = getSharedPreferences("WptAuthPref", MODE_PRIVATE)
                            sharedPref.edit()
                                .putString("loggedInUsername", username)
                                .putBoolean("isLoggedIn", true)
                                .apply()
                            messageBox.text = ""
                            launchDashboard()
                        } else {
                            messageBox.text = "Invalid password"
                        }
                    } else {
                        messageBox.text = "User not found"
                    }
                }
                .addOnFailureListener { e ->
                    messageBox.text = "Error: ${e.message}"
                }
        }
        registerButton.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}
