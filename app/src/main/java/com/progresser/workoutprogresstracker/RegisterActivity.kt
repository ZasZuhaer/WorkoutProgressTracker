package com.progresser.workoutprogresstracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var nameInput: EditText
    private lateinit var usernameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var titleInput: EditText
    private lateinit var registerButton: Button
    private lateinit var messageBox: TextView

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Initialize views
        nameInput = findViewById(R.id.name_input)
        usernameInput = findViewById(R.id.username_input)
        emailInput = findViewById(R.id.email_input)
        passwordInput = findViewById(R.id.password_input)
        titleInput = findViewById(R.id.title_input)
        registerButton = findViewById(R.id.register_button)
        messageBox = findViewById(R.id.message_box)

        // Initialize Firestore
        db = FirebaseFirestore.getInstance()

        registerButton.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val username = usernameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val title = titleInput.text.toString().trim()

            // Input validation
            when {
                name.isEmpty() -> messageBox.text = "Please enter your name"
                username.isEmpty() -> messageBox.text = "Please enter a username"
                email.isEmpty() -> messageBox.text = "Please enter your email"
                password.isEmpty() -> messageBox.text = "Please enter your password"
                title.isEmpty() -> messageBox.text = "Please enter your title"
                else -> {
                    db.collection("users").whereEqualTo("username", username).get()
                        .addOnSuccessListener { result ->
                            if (!result.isEmpty) {
                                messageBox.text = "Username already exists"
                            } else {
                                val userMap = hashMapOf(
                                    "name" to name,
                                    "username" to username,
                                    "email" to email,
                                    "password" to password,
                                    "title" to title
                                )

                                db.collection("users").add(userMap)
                                    .addOnSuccessListener {
                                        Toast.makeText(
                                            this,
                                            "Registration successful",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        messageBox.text = "Account creation successful"
                                        val intent = Intent(this, LoginActivity::class.java)
                                        startActivity(intent)
                                        finish()
                                    }
                                    .addOnFailureListener { e ->
                                        messageBox.text = "Error: ${e.message}"
                                    }
                            }
                        }
                        .addOnFailureListener { e ->
                            messageBox.text = "Error: ${e.message}"
                        }
                }
            }
        }
    }
}
