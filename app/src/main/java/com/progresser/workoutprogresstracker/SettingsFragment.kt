package com.progresser.workoutprogresstracker

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
class SettingsFragment : Fragment() {
    private lateinit var listView: ListView
    private lateinit var themeButton: Button
    private var currentTheme = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var profileInfo: MutableList<String> = mutableListOf()
    private lateinit var adapter: ArrayAdapter<String>

    private fun updateTheme(mode: Int) {
        AppCompatDelegate.setDefaultNightMode(mode)
        val text = when (mode) {
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> "Current Theme: System Default"
            AppCompatDelegate.MODE_NIGHT_NO -> "Current Theme: Light Mode"
            AppCompatDelegate.MODE_NIGHT_YES -> "Current Theme: Dark Mode"
            else -> "Current Theme: System Default"
        }
        themeButton.text = text
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        listView = view.findViewById(R.id.listView)
        themeButton = view.findViewById(R.id.themeChangeButton)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, profileInfo)
        listView.adapter = adapter

        fetchUserProfile()

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedItem = profileInfo[position]

            if (selectedItem.startsWith("Name:")) {
                val builder = AlertDialog.Builder(requireContext())
                builder.setTitle("Edit Name")
                val input = EditText(requireContext())
                input.hint = "Enter your name"
                input.setText(selectedItem.removePrefix("Name: ").trim())
                builder.setView(input)

                builder.setPositiveButton("Save") { dialog, _ ->
                    val newName = input.text.toString().trim()
                    if (newName.isNotEmpty()) {
                        val userId = auth.currentUser?.uid ?: ""
                        db.collection("users").document(userId)
                            .update("name", newName)
                            .addOnSuccessListener {
                                profileInfo[0] = "Name: $newName"
                                adapter.notifyDataSetChanged()
                                Toast.makeText(requireContext(), "Name updated", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(requireContext(), "Failed to update name", Toast.LENGTH_SHORT).show()
                            }
                    }
                    dialog.dismiss()
                }

                builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
                builder.show()
            }

            if (selectedItem == "Logout") {
                auth.signOut()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

        return view
    }

    private fun fetchUserProfile() {
        val sharedPref = requireContext().getSharedPreferences("WptAuthPref", MODE_PRIVATE)
        val username = sharedPref.getString("loggedInUsername", null)

        if (username == null) {
            Toast.makeText(requireContext(), "No logged-in user", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("users")
            .whereEqualTo("username", username)
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    val doc = result.documents[0]
                    val name = doc.getString("name") ?: "N/A"
                    val email = doc.getString("email") ?: "N/A"
                    val title = doc.getString("title") ?: "N/A"

                    profileInfo.clear()
                    profileInfo.add("Name: $name")
                    profileInfo.add("Username: $username")
                    profileInfo.add("Email: $email")
                    profileInfo.add("Title: $title")
                    profileInfo.add("Logout")
                    adapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(requireContext(), "User not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to fetch profile", Toast.LENGTH_SHORT).show()
            }
    }


}