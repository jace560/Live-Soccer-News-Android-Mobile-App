package com.upei.stockmarket

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.database.ktx.getValue
import com.google.firebase.database.ktx.values
import com.google.firebase.ktx.Firebase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.upei.stockmarket.databinding.ActivityMainBinding

//val database = FirebaseDatabase.getInstance()
//val rootReference = database.reference

class MainActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private var usersList = ArrayList<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("com.upei.stockmarket", Context.MODE_PRIVATE)


//        rootReference.addValueEventListener(object: ValueEventListener{
//            override fun onDataChange(snapshot: DataSnapshot) {
//
//            }
//
//            override fun onCancelled(error: DatabaseError) {

//            }
//
//        })

        val json = sharedPreferences.getString("users", null)
        if (json.isNullOrBlank()) {
            initUsersInSP()
        }
        else {
            val type = object : TypeToken<ArrayList<User>>() {}.type
            usersList = Gson().fromJson<Any>(json, type) as ArrayList<User>
        }


        binding.loginButton.setOnClickListener {

            var error = ""

            val enteredUsername = binding.usernameInputEditText.text.toString().lowercase().trim()
            if (enteredUsername.isEmpty()) {
                error = resources.getString(R.string.username_empty)
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val enteredPassword = binding.passwordInputEditText.text.toString().lowercase().trim()
            if (enteredPassword.isEmpty()) {
                error = resources.getString(R.string.password_empty)
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$"
            if (!enteredUsername.matches(emailRegex.toRegex())) {
                error = resources.getString(R.string.invalid_email)
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (usersList.size == 0) {
                error = resources.getString(R.string.no_data)
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            for (user in usersList) {
                if (user.username == enteredUsername) {
                    if (user.password == enteredPassword) {
                        with (sharedPreferences.edit()) {
                            putString("currentUser", user.username)
                            apply()
                        }
                        val intent = Intent(this, HomeActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                        intent.putExtra("name", user.name)
                        startActivity(intent)
                        return@setOnClickListener
                    }
                    else {
                        error = resources.getString(R.string.incorrect_password)
                        Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                        return@setOnClickListener
                    }
                }
            }
            error = resources.getString(R.string.user_not_found)
            Toast.makeText(this, error, Toast.LENGTH_LONG).show()
        }
    }

    private fun initUsersInSP() {
        usersList.add(User("jasonehab@hotmail.com", "12345678", "Jason Ehab",
            arrayListOf(), mutableMapOf()))

        usersList.add(User("johnpeter@hotmail.com", "12345678", "John Peter",
            arrayListOf(), mutableMapOf()))

        usersList.add(User("hanyadel@hotmail.com", "12345678", "Hany Adel",
            arrayListOf(), mutableMapOf()))

        with (sharedPreferences.edit()) {
            val json = Gson().toJson(usersList)
            putString("users", json)
            apply()
        }
    }
}