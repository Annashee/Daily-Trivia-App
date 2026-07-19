package com.example.csc306_coursework

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.squareup.picasso.Picasso




class AccountFragment : Fragment(R.layout.fragment_account) {

    private lateinit var profilePicture: ImageView
    private lateinit var changePicture: TextView
    private lateinit var usernameEdit: EditText
    private lateinit var saveUsernameButton: Button
    private lateinit var emailEdit: EditText
    private lateinit var dataSharingToggle: Switch
    private lateinit var totalScoreText: TextView
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var user: FirebaseUser
    private lateinit var storageRef: StorageReference
    private lateinit var firestore: FirebaseFirestore

    private val PICK_IMAGE_REQUEST = 1
    private var profilePictureUri: Uri? = null

    companion object {
        private const val ARG_USER_NAME = "userName"
        private const val ARG_USER_EMAIL = "userEmail"
        private const val ARG_USER_SCORE = "userScore"

        // Define the newInstance method to pass data
        fun newInstance(userName: String, userEmail: String, userScore: Int): AccountFragment {
            val fragment = AccountFragment()
            val args = Bundle().apply {
                putString(ARG_USER_NAME, userName)
                putString(ARG_USER_EMAIL, userEmail)
                putInt(ARG_USER_SCORE, userScore)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize Firebase services
        firebaseAuth = FirebaseAuth.getInstance()
        user = firebaseAuth.currentUser!!
        storageRef = FirebaseStorage.getInstance().reference
        firestore = FirebaseFirestore.getInstance()

        // UI Elements
        profilePicture = view.findViewById(R.id.profile_picture)
        changePicture = view.findViewById(R.id.change_picture)
        usernameEdit = view.findViewById(R.id.username_edit)
        saveUsernameButton = view.findViewById(R.id.save_username_button)
        emailEdit = view.findViewById(R.id.email_edit)
        dataSharingToggle = view.findViewById(R.id.data_sharing_toggle)

        totalScoreText = view.findViewById(R.id.total_score_text)


        firestore.collection("users").document(user.uid).get()
            .addOnSuccessListener { document ->
                if (document != null) {
                    val username = document.getString("username") ?: "Unknown"
                    val email = document.getString("email") ?: "Unknown"
                    val totalScore = document.getLong("totalScore")?.toInt() ?: 0


                    usernameEdit.setText(username)
                    emailEdit.setText(email)
                    totalScoreText.text = "Total Score: $totalScore"
                } else {
                    Toast.makeText(context, "User data not found.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Failed to fetch user data: ${e.message}", Toast.LENGTH_SHORT).show()
            }

        // Change Profile Picture
        changePicture.setOnClickListener {
            openImagePicker()
        }

        // Save Username
        saveUsernameButton.setOnClickListener {
            saveUsernameToDatabase()
        }

        // Change Email
        emailEdit.setText(user.email)
        emailEdit.setOnEditorActionListener { _, _, _ ->
            val newEmail = emailEdit.text.toString()
            if (newEmail != user.email) {
                user.updateEmail(newEmail)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Email updated!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Failed to update email: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            true
        }


    }

    private fun saveUsernameToDatabase() {
        val username = usernameEdit.text.toString().trim()

        if (username.isEmpty()) {
            Toast.makeText(context, "Username cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        // Reference to the Firestore users collection
        val userRef = firestore.collection("users").document(user.uid)

        // Update the Firestore document
        val userData = mapOf(
            "username" to username,
            "email" to user.email
        )

        userRef.set(userData, SetOptions.merge())
            .addOnSuccessListener {
                Toast.makeText(context, "Username saved!", Toast.LENGTH_SHORT).show()

                // Update Firebase User Profile for display name
                val profileUpdates = userProfileChangeRequest {
                    displayName = username
                }
                user.updateProfile(profileUpdates)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
                        }
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Failed to save username: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK && requestCode == PICK_IMAGE_REQUEST) {
            profilePictureUri = data?.data
            profilePicture.setImageURI(profilePictureUri)

            // Upload the selected image to Firebase Storage
            uploadProfilePicture()
        }
    }

    private fun uploadProfilePicture() {
        val profilePictureRef = storageRef.child("profile_pictures/${user.uid}.jpg")

        profilePictureUri?.let { uri ->
            profilePictureRef.putFile(uri)
                .addOnSuccessListener {
                    profilePictureRef.downloadUrl.addOnSuccessListener { uri ->
                        // Save the download URL to Firebase User profile
                        val userProfileChangeRequest = userProfileChangeRequest {
                            photoUri = uri
                        }
                        user.updateProfile(userProfileChangeRequest)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    Toast.makeText(context, "Profile picture updated!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Failed to update profile picture.", Toast.LENGTH_SHORT).show()
                                }
                            }
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Failed to upload image.", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
