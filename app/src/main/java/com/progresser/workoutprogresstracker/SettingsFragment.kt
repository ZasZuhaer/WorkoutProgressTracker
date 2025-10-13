package com.progresser.workoutprogresstracker

import android.app.AlertDialog
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth

class SettingsFragment : Fragment() {

    private lateinit var listView: ListView
    private lateinit var listView2: ListView

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private var profileInfo: MutableList<String> = mutableListOf()
    private lateinit var adapter: ArrayAdapter<String>

    private var actionList: MutableList<String> = mutableListOf()
    private lateinit var actionAdapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        listView = view.findViewById(R.id.listView)
        listView2 = view.findViewById(R.id.listView2)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, profileInfo)
        listView.adapter = adapter

        actionAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, actionList)
        listView2.adapter = actionAdapter

        fetchUserProfile()

        listView2.setOnItemClickListener { _, _, position, _ ->
            val selectedAction = actionList[position]
            if(selectedAction == "Change password"){
                showChangePasswordDialog()
            }
            if (selectedAction == "Logout") {
                auth.signOut()

                val sharedPref = requireContext().getSharedPreferences("WptAuthPref", MODE_PRIVATE)
                sharedPref.edit().apply {
                    putBoolean("isLoggedIn", false)
                    putString("loggedInUsername", null)
                    apply()
                }

                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

        return view
    }

    private fun showChangePasswordDialog() {
        val context = requireContext()
        val inflater = layoutInflater
        val dialogView = inflater.inflate(android.R.layout.simple_list_item_2, null)
        val oldPasswordInput = EditText(context).apply { hint = "Old Password"; inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD }
        val newPasswordInput = EditText(context).apply { hint = "New Password"; inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD }

        val container = android.widget.LinearLayout(context)
        container.orientation = android.widget.LinearLayout.VERTICAL
        container.setPadding(50, 40, 50, 10)
        container.addView(oldPasswordInput)
        container.addView(newPasswordInput)

        AlertDialog.Builder(context)
            .setTitle("Change Password")
            .setView(container)
            .setPositiveButton("Save") { dialog, _ ->
                val oldPassword = oldPasswordInput.text.toString()
                val newPassword = newPasswordInput.text.toString()
                if (oldPassword.isBlank() || newPassword.isBlank()) {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_LONG).show()
                } else {
                    updatePassword(oldPassword, newPassword)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun updatePassword(oldPassword: String, newPassword: String) {
        val sharedPref = requireContext().getSharedPreferences("WptAuthPref", MODE_PRIVATE)
        val username = sharedPref.getString("loggedInUsername", null) ?: return

        db.collection("users")
            .whereEqualTo("username", username)
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    val doc = result.documents[0]
                    val currentPassword = doc.getString("password")
                    val docId = doc.id

                    if (currentPassword == oldPassword) {
                        db.collection("users").document(docId)
                            .update("password", newPassword)
                            .addOnSuccessListener {
                                Toast.makeText(requireContext(), "Password updated successfully", Toast.LENGTH_LONG).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(requireContext(), "Failed to update password", Toast.LENGTH_LONG).show()
                            }
                    } else {
                        Toast.makeText(requireContext(), "Old password incorrect", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Error fetching user data", Toast.LENGTH_SHORT).show()
            }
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
                    adapter.notifyDataSetChanged()

                    actionList.clear()
                    actionList.add("Change password")
                    actionList.add("Logout")
                    actionAdapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(requireContext(), "User not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to fetch profile", Toast.LENGTH_SHORT).show()
            }
    }
}
