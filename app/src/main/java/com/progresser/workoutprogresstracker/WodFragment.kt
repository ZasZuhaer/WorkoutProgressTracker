@file:Suppress("DEPRECATION")

package com.progresser.workoutprogresstracker

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog



// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [WodFragment.newInstance] factory method to
 * create an instance of this fragment.
 */

class WodFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var dataList: ArrayList<DataClass>
    lateinit var image1List: Array<Int>
    lateinit var image2List: Array<Int>
    lateinit var titleList: Array<String>
    private val db = FirebaseFirestore.getInstance()



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        image1List = arrayOf(
            R.drawable.image1,
            R.drawable.image2,
            R.drawable.image3,
            R.drawable.image4,
            R.drawable.image5,
            R.drawable.image6,
            R.drawable.image7
        )

        image2List = arrayOf(
            R.drawable.image8,
            R.drawable.image9,
            R.drawable.image10,
            R.drawable.image11,
            R.drawable.image12,
            R.drawable.image13,
            R.drawable.image14
        )

        titleList = arrayOf(
            "Bench Press",
            "Bicep Curls",
            "Squats",
            "Pull Ups",
            "Sit Ups",
            "Lat Raises",
            "Overhead Press"
        )

    }

    private fun getData() {
        dataList.clear()

        db.collection("workouts")
            .get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    val title = document.getString("name") ?: ""
                    val image1Url = document.getString("image1") ?: ""
                    val image2Url = document.getString("image2") ?: ""

                    val dataClass = DataClass(title, image1Url, image2Url)
                    dataList.add(dataClass)
                }
                recyclerView.adapter = AdapterClass(dataList)
            }
            .addOnFailureListener { e ->
                // Optional: show error message
                Toast.makeText(requireContext(), "Failed to load workouts", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showSearchDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Search Workouts")

        val input = EditText(requireContext())
        input.hint = "Enter keyword"
        builder.setView(input)

        builder.setPositiveButton("Search") { dialog, _ ->
            val keyword = input.text.toString().trim()
            if (keyword.isNotEmpty()) {
                searchWorkouts(keyword)
            } else {
                Toast.makeText(requireContext(), "Please enter a keyword", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }

    private fun showAddWorkoutDialog() {
        val builder = android.app.AlertDialog.Builder(requireContext())
        builder.setTitle("Add New Workout")

        // Input field
        val input = android.widget.EditText(requireContext())
        input.hint = "Enter workout name"
        input.setPadding(50, 40, 50, 40)
        builder.setView(input)

        builder.setPositiveButton("Add") { dialog, _ ->
            val workoutName = input.text.toString().trim()

            if (workoutName.isEmpty()) {
                Toast.makeText(requireContext(), "Workout name cannot be empty", Toast.LENGTH_SHORT).show()
            } else {
                addWorkoutToDatabase(workoutName)
                dialog.dismiss()
            }
        }

        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }

    private fun addWorkoutToDatabase(workoutName: String) {
        val workoutData = hashMapOf(
            "name" to workoutName,
            "image1" to "https://i.ibb.co.com/sd1vFKkH/image5.jpg",
            "image2" to "https://i.ibb.co.com/S4KG6yjn/image1.jpg"
        )

        db.collection("workouts")
            .add(workoutData)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Workout added successfully!", Toast.LENGTH_SHORT).show()
                getData()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Failed to add workout: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun searchWorkouts(keyword: String) {
        dataList.clear()

        db.collection("workouts")
            .get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    val title = document.getString("name") ?: ""
                    val image1Url = document.getString("image1") ?: ""
                    val image2Url = document.getString("image2") ?: ""

                    if (title.contains(keyword, ignoreCase = true)) {
                        val dataClass = DataClass(title, image1Url, image2Url)
                        dataList.add(dataClass)
                    }
                }

                if (dataList.isEmpty()) {
                    Toast.makeText(requireContext(), "No workouts found for \"$keyword\"", Toast.LENGTH_SHORT).show()
                }

                recyclerView.adapter = AdapterClass(dataList)
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Search failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_wod, container, false)

        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)

        val searchButton = view.findViewById<Button>(R.id.searchButton)
        val clearButton = view.findViewById<Button>(R.id.clearButton)
        val addButton = view.findViewById<Button>(R.id.AddButton)

        addButton.setOnClickListener {
            showAddWorkoutDialog()
        }


        clearButton.setOnClickListener {
            getData()
            Toast.makeText(requireContext(), "All workouts loaded", Toast.LENGTH_SHORT).show()
        }


        searchButton.setOnClickListener {
            showSearchDialog()
        }


        dataList = arrayListOf<DataClass>()
        getData()

        val itemTouchHelperCallback = object : androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(
            0,
            androidx.recyclerview.widget.ItemTouchHelper.LEFT or androidx.recyclerview.widget.ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                dataList.removeAt(position)
                recyclerView.adapter?.notifyItemRemoved(position)
            }
        }

        val itemTouchHelper = androidx.recyclerview.widget.ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(recyclerView)

        return view
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment WodFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            WodFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}