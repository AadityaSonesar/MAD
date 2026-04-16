package com.example.experiment5

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private lateinit var etName: EditText
    private lateinit var etAge: EditText
    private lateinit var switchLoggedIn: Switch
    private lateinit var btnSave: Button
    private lateinit var btnRetrieve: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button
    private lateinit var btnClear: Button
    private lateinit var btnCheck: Button
    private lateinit var btnDefault: Button

    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        const val PREF_NAME   = "MyAppPrefs"
        const val KEY_NAME    = "name"
        const val KEY_AGE     = "age"
        const val KEY_LOGGED  = "isLoggedIn"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        tvDisplay      = findViewById(R.id.tvDisplay)
        etName         = findViewById(R.id.etName)
        etAge          = findViewById(R.id.etAge)
        switchLoggedIn = findViewById(R.id.switchLoggedIn)
        btnSave        = findViewById(R.id.btnSave)
        btnRetrieve    = findViewById(R.id.btnRetrieve)
        btnUpdate      = findViewById(R.id.btnUpdate)
        btnDelete      = findViewById(R.id.btnDelete)
        btnClear       = findViewById(R.id.btnClear)
        btnCheck       = findViewById(R.id.btnCheck)
        btnDefault     = findViewById(R.id.btnDefault)

        btnSave.setOnClickListener {
            val name      = etName.text.toString().trim()
            val ageText   = etAge.text.toString().trim()
            val loggedIn  = switchLoggedIn.isChecked

            if (name.isEmpty() || ageText.isEmpty()) {
                showToast("Please enter name and age")
                return@setOnClickListener
            }

            val age = ageText.toInt()

            // Get editor and write all data types
            val editor = sharedPreferences.edit()
            editor.putString(KEY_NAME, name)       // String
            editor.putInt(KEY_AGE, age)            // Integer
            editor.putBoolean(KEY_LOGGED, loggedIn) // Boolean
            editor.apply()                         // Save asynchronously

            tvDisplay.text = "Data Saved!\nName: $name | Age: $age | LoggedIn: $loggedIn"
            showToast("Data saved successfully")
        }

        btnRetrieve.setOnClickListener {
            val name     = sharedPreferences.getString(KEY_NAME, "Not found")
            val age      = sharedPreferences.getInt(KEY_AGE, -1)
            val loggedIn = sharedPreferences.getBoolean(KEY_LOGGED, false)

            tvDisplay.text = "Retrieved Data:\n" +
                    "Name: $name\n" +
                    "Age: $age\n" +
                    "Logged In: $loggedIn"
            showToast("Data retrieved")
        }

        btnUpdate.setOnClickListener {
            val newName = etName.text.toString().trim()

            if (newName.isEmpty()) {
                showToast("Enter a new name to update")
                return@setOnClickListener
            }

            val editor = sharedPreferences.edit()
            editor.putString(KEY_NAME, newName)
            editor.apply()

            tvDisplay.text = "Name updated to: $newName"
            showToast("Name updated successfully")
        }
        btnDelete.setOnClickListener {
            val editor = sharedPreferences.edit()
            editor.remove(KEY_AGE)   // removes only the "age" key
            editor.apply()

            tvDisplay.text = "Age deleted from SharedPreferences"
            showToast("Age key removed")
        }

        btnClear.setOnClickListener {
            val editor = sharedPreferences.edit()
            editor.clear()   // removes all key-value pairs
            editor.apply()

            tvDisplay.text = "All data cleared from SharedPreferences"
            showToast("All data cleared")
        }

        btnCheck.setOnClickListener {
            val exists = sharedPreferences.contains(KEY_NAME)

            if (exists) {
                tvDisplay.text = "✅ Key '$KEY_NAME' EXISTS in SharedPreferences"
                showToast("Name key found")
            } else {
                tvDisplay.text = "❌ Key '$KEY_NAME' does NOT exist in SharedPreferences"
                showToast("Name key not found")
            }
        }
        btnDefault.setOnClickListener {
            val name     = sharedPreferences.getString(KEY_NAME, "Guest")
            val age      = sharedPreferences.getInt(KEY_AGE, 0)
            val loggedIn = sharedPreferences.getBoolean(KEY_LOGGED, false)

            tvDisplay.text = "Data with Defaults:\n" +
                    "Name: $name\n" +
                    "Age: $age\n" +
                    "Logged In: $loggedIn"
            showToast("Retrieved with default values")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
