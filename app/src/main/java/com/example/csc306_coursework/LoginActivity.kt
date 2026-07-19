package com.example.csc306_coursework

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.csc306_coursework.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private var mAuth = FirebaseAuth.getInstance()
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check if the user is already logged in
        val currentUser = mAuth.currentUser
        if (currentUser != null) {
            // If user is logged in, redirect to MainActivity
            startActivity(Intent(this, MainActivity::class.java))
            finish() // Close LoginActivity
        }

        binding.loginButton.setOnClickListener {
            val email = binding.username.text.toString()
            val password = binding.password.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                // Perform Firebase login
                mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                            // Navigate to MainActivity
                            startActivity(Intent(this, MainActivity::class.java))
                            finish() // Close LoginActivity
                        } else {
                            // Show error message if login fails (user does not exist)
                            if (task.exception?.message?.contains("There is no user record") == true) {
                                Toast.makeText(this, "No account found. Please sign up.", Toast.LENGTH_SHORT).show()
                                // Optionally, navigate to SignUpActivity
                                val intent = Intent(this, SignupActivity::class.java)
                                startActivity(intent)
                            } else {
                                Toast.makeText(this, "Login Failed! ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
            } else {
                Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show()
            }
        }

        // Navigate to SignUpActivity when the Register button is pressed
        binding.registerButton.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }
    }
}