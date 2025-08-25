package com.progresser.workoutprogresstracker

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate


// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [SettingsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */


class SettingsFragment : Fragment() {
    private lateinit var listView: ListView

    private lateinit var themeButton: Button
    private var currentTheme = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM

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

        val profileInfo = listOf(
            "Name: Zuhaer Al Sadat",
            "Username: zaszuhaer",
            "Email: zas.zuhaer@gmail.com",
            "Title: Skinny",
            "Logout"

        )

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, profileInfo)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedItem = profileInfo[position]

            if(selectedItem.startsWith("Name:")){
                val builder = AlertDialog.Builder(requireContext())
                builder.setTitle("Edit Name")

                // Input field
                val input = EditText(requireContext())
                input.hint = "Enter your name"
                input.setText("") // current name
                builder.setView(input)

                // Buttons
                builder.setPositiveButton("Save") { dialog, _ ->
                    val newName = input.text.toString().trim()
                    if (newName.isNotEmpty()) {
                        val profileInfoNew = listOf(
                            "Name: $newName",
                            "Username: zaszuhaer",
                            "Email: zas.zuhaer@gmail.com",
                            "Logout"
                        )
                        val adapterNew = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, profileInfoNew)
                        listView.adapter = adapterNew
                        Toast.makeText(requireContext(), "Name updated", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                }

                builder.setNegativeButton("Cancel") { dialog, _ ->
                    dialog.cancel()
                }

                builder.show()
            }

            if (selectedItem == "Logout") {
                val sharedPref = requireContext().getSharedPreferences("WptAuthPref", MODE_PRIVATE)
                val editPref = sharedPref.edit()
                editPref.putBoolean("isLoggedIn", false)
                editPref.apply()

                Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()

                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }


        return view
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SettingsFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SettingsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}