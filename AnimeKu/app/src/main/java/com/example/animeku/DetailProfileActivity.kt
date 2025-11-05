package com.example.animeku

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailProfileActivity : AppCompatActivity() {

    private lateinit var usernameEditText: TextView
    private lateinit var emailEditText: TextView
    private lateinit var oldPasswordEditText: EditText
    private lateinit var newPasswordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var saveButton: Button
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var logoutButton: Button

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_detail)

        dbHelper = DatabaseHelper.getInstance(this)

        // Initialize UI components
        usernameEditText = findViewById(R.id.tv_welcome)
        emailEditText = findViewById(R.id.tv_user_email)
        oldPasswordEditText = findViewById(R.id.et_current_password)
        newPasswordEditText = findViewById(R.id.et_new_password)
        confirmPasswordEditText = findViewById(R.id.et_retype_password)
        saveButton = findViewById(R.id.btn_save_changes)
        logoutButton = findViewById(R.id.btn_logout)

        loadUserData()

        saveButton.setOnClickListener {
            if (validateInput()) {
                saveUserData()
            }
        }

        logoutButton.setOnClickListener {
            UserManager.logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        setupTopBar()
    }

    private fun setupTopBar() {
        findViewById<ImageView>(R.id.iv_profile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<ImageView>(R.id.iv_search).setOnClickListener {
            startActivity(Intent(this, SearchAnimeActivity::class.java))
        }
    }

    private fun loadUserData() {
        val userId = UserManager.getCurrentUserId()
        if (userId.isEmpty()) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val user = dbHelper.getUserById(userId)

            withContext(Dispatchers.Main) {
                if (user != null) {
                    usernameEditText.text = user.username
                    emailEditText.text = user.email
                } else {
                    Toast.makeText(this@DetailProfileActivity, "Failed to load user data", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    private fun validateInput(): Boolean {
        val username = usernameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val oldPassword = oldPasswordEditText.text.toString().trim()
        val newPassword = newPasswordEditText.text.toString().trim()
        val confirmPassword = confirmPasswordEditText.text.toString().trim()

        if (username.isEmpty()) {
            Toast.makeText(this, "Username cannot be empty", Toast.LENGTH_SHORT).show()
            return false
        }

        if (email.isEmpty()) {
            Toast.makeText(this, "Email cannot be empty", Toast.LENGTH_SHORT).show()
            return false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show()
            return false
        }

        // If user wants to change password
        if (oldPassword.isNotEmpty() || newPassword.isNotEmpty() || confirmPassword.isNotEmpty()) {
            if (oldPassword.isEmpty()) {
                oldPasswordEditText.error = "Current password is required"
                return false
            }

            if (newPassword.isEmpty()) {
                newPasswordEditText.error = "New password cannot be empty"
                return false
            }

            if (newPassword.length < 6) {
                newPasswordEditText.error = "Password must be at least 6 characters"
                return false
            }

            if (confirmPassword.isEmpty()) {
                confirmPasswordEditText.error = "Please confirm your new password"
                return false
            }

            if (newPassword != confirmPassword) {
                confirmPasswordEditText.error = "Passwords don't match"
                return false
            }
        }

        return true
    }

    private fun saveUserData() {
        val userId = UserManager.getCurrentUserId()
        val username = usernameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val oldPassword = oldPasswordEditText.text.toString().trim()
        val newPassword = newPasswordEditText.text.toString().trim()

        lifecycleScope.launch(Dispatchers.IO) {
            val currentUser = dbHelper.getUserById(userId)

            if (currentUser == null) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DetailProfileActivity, "User not found", Toast.LENGTH_SHORT).show()
                }
                return@launch
            }

            // Check if old password is correct when trying to change password
            if (oldPassword.isNotEmpty() && oldPassword != currentUser.password) {
                withContext(Dispatchers.Main) {
                    oldPasswordEditText.error = "Current password is incorrect"
                }
                return@launch
            }

            // Check if username is already taken by another user
            if (username != currentUser.username) {
                val existingUser = dbHelper.getUserByUsername(username)
                if (existingUser != null && existingUser.id != userId) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@DetailProfileActivity, "Username already taken", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }
            }

            // Check if email is already taken by another user
            if (email != currentUser.email) {
                val existingUser = dbHelper.getUserByEmail(email)
                if (existingUser != null && existingUser.id != userId) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@DetailProfileActivity, "Email already taken", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }
            }

            // Update user
            val updatedUser = User(
                id = userId,
                username = username,
                email = email,
                password = if (newPassword.isNotEmpty()) newPassword else currentUser.password
            )

            val result = dbHelper.updateUser(updatedUser)

            withContext(Dispatchers.Main) {
                if (result > 0) {
                    // Update UserManager
                    UserManager.login(userId, username)
                    Toast.makeText(this@DetailProfileActivity, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@DetailProfileActivity, "Failed to update profile", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}