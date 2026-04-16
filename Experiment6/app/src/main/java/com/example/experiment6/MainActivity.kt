package com.example.experiment6

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class MainActivity : AppCompatActivity() {

    // UI Components
    private lateinit var btnFetch: Button
    private lateinit var tvStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var recyclerView: RecyclerView

    // TASK 2: Define the API URL (endpoint)
    private val API_URL = "https://jsonplaceholder.typicode.com/users"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        btnFetch     = findViewById(R.id.btnFetch)
        tvStatus     = findViewById(R.id.tvStatus)
        progressBar  = findViewById(R.id.progressBar)
        recyclerView = findViewById(R.id.recyclerView)

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)

        // TASK 1 & 3: Button click → send HTTP GET request
        btnFetch.setOnClickListener {
            fetchUsersFromAPI()
        }
    }

    // TASK 3 & 4: Send GET request and receive response using Volley
    private fun fetchUsersFromAPI() {

        // Show loading state
        progressBar.visibility = View.VISIBLE
        tvStatus.text = "Fetching data from API..."
        btnFetch.isEnabled = false

        // Create Volley request queue
        val requestQueue = Volley.newRequestQueue(this)

        // TASK 3: Create a StringRequest with GET method to the API URL
        val stringRequest = StringRequest(
            Request.Method.GET,
            API_URL,

            // TASK 4 & 5: Response received — convert to JSON
            { response ->
                progressBar.visibility = View.GONE
                btnFetch.isEnabled = true
                parseAndDisplayData(response)
            },

            // Handle error if request fails
            { error ->
                progressBar.visibility = View.GONE
                btnFetch.isEnabled = true
                tvStatus.text = "Error: ${error.message}"
                Toast.makeText(
                    this,
                    "Failed to fetch data. Check internet connection.",
                    Toast.LENGTH_LONG
                ).show()
            }
        )

        // Add request to the queue — Volley handles background threading
        requestQueue.add(stringRequest)
    }

    // TASK 5 & 6: Parse JSON response and extract required fields
    private fun parseAndDisplayData(response: String) {
        try {
            // TASK 5: Convert raw response string into JSONArray
            val jsonArray = JSONArray(response)

            // List to hold parsed User objects
            val userList = mutableListOf<User>()

            // TASK 6: Loop through JSON array and extract fields
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)

                // Extract required fields from each JSON object
                val id    = obj.getInt("id")
                val name  = obj.getString("name")
                val email = obj.getString("email")
                val phone = obj.getString("phone")

                // Add to list as User object
                userList.add(User(id, name, email, phone))
            }

            // TASK 7: Display extracted data in RecyclerView
            val adapter = UserAdapter(userList)
            recyclerView.adapter = adapter

            tvStatus.text = "✅ ${userList.size} users loaded successfully"
            Toast.makeText(this, "Data fetched successfully!", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            tvStatus.text = "Error parsing JSON: ${e.message}"
            Toast.makeText(this, "JSON Parsing failed", Toast.LENGTH_LONG).show()
        }
    }
}