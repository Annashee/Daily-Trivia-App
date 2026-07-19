package com.example.csc306_coursework

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

class PasswordDialogFragment : DialogFragment() {

    @SuppressLint("MissingInflatedId")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater: LayoutInflater = requireActivity().layoutInflater
        val view = inflater.inflate(R.layout.fragment_password_dialog, null)

        val newPasswordField: EditText = view.findViewById(R.id.new_password)
        val confirmPasswordField: EditText = view.findViewById(R.id.confirm_password)

        builder.setView(view)
            .setTitle("Change Password")
            .setPositiveButton("Save") { _, _ ->
                val newPassword = newPasswordField.text.toString()
                val confirmPassword = confirmPasswordField.text.toString()

                if (newPassword == confirmPassword) {
                    val user = FirebaseAuth.getInstance().currentUser

                    if (user != null) {
                        val currentPassword = "YOUR_CURRENT_PASSWORD" // Replace this with input from the user for reauthentication
                        val credential = EmailAuthProvider.getCredential(
                            user.email ?: "",
                            currentPassword
                        )

                        // Reauthenticate before updating the password
                        user.reauthenticate(credential).addOnCompleteListener { reauthTask ->
                            if (reauthTask.isSuccessful) {
                                user.updatePassword(newPassword).addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        Toast.makeText(
                                            context,
                                            "Password updated successfully",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Failed to update password: ${task.exception?.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            } else {
                                Toast.makeText(
                                    context,
                                    "Reauthentication failed: ${reauthTask.exception?.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }

        return builder.create()
    }
}