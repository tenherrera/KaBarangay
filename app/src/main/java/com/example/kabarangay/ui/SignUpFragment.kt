package com.example.kabarangay.ui

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.kabarangay.R
import com.example.kabarangay.remote.FirebaseManager
import com.example.kabarangay.room.KabarangayDatabase
import com.example.kabarangay.room.user.UserEntity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.mindrot.jbcrypt.BCrypt

class SignUpFragment : Fragment(R.layout.fragment_sign_up) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tilFullName = view.findViewById<TextInputLayout>(R.id.tilFullName)
        val etFullName = view.findViewById<TextInputEditText>(R.id.etFullName)
        val tilEmail = view.findViewById<TextInputLayout>(R.id.tilEmail)
        val etEmail = view.findViewById<TextInputEditText>(R.id.etEmail)
        val tilPassword = view.findViewById<TextInputLayout>(R.id.tilPassword)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etPassword)
        val tilConfirmPassword = view.findViewById<TextInputLayout>(R.id.tilConfirmPassword)
        val etConfirmPassword = view.findViewById<TextInputEditText>(R.id.etConfirmPassword)
        val btnSignUp = view.findViewById<Button>(R.id.btnSignUp)
        val tvBackToLogin = view.findViewById<TextView>(R.id.tvBackToLogin)
        val swipeRefreshLayout = view.findViewById<SwipeRefreshLayout>(R.id.swipeRefreshLayout)

        swipeRefreshLayout.setOnRefreshListener {
            etFullName.text?.clear()
            etEmail.text?.clear()
            etPassword.text?.clear()
            etConfirmPassword.text?.clear()

            tilFullName.error = null
            tilEmail.error = null
            tilPassword.error = null
            tilConfirmPassword.error = null

            swipeRefreshLayout.isRefreshing = false
        }

        btnSignUp.setOnClickListener {
            validateAndSignUp(
                tilFullName, etFullName,
                tilEmail, etEmail,
                tilPassword, etPassword,
                tilConfirmPassword, etConfirmPassword
            )
        }

        tvBackToLogin.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun validateAndSignUp(
        tilName: TextInputLayout, etName: TextInputEditText,
        tilEmail: TextInputLayout, etEmail: TextInputEditText,
        tilPass: TextInputLayout, etPass: TextInputEditText,
        tilConfirm: TextInputLayout, etConfirm: TextInputEditText
    ) {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPass.text.toString().trim()
        val confirmPassword = etConfirm.text.toString().trim()

        var isValid = true

        if (name.isEmpty()) {
            tilName.error = "Full name is required"
            isValid = false
        } else tilName.error = null

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Valid email is required"
            isValid = false
        } else tilEmail.error = null

        val passwordPattern = "^(?=.*[A-Z])(?=.*[@#$%^&+=!]).{6,}$".toRegex()
        if (password.isEmpty()) {
            tilPass.error = "Password is required"
            isValid = false
        } else if (!password.matches(passwordPattern)) {
            tilPass.error = "Must have 1 capital, 1 special char, & min 6 chars"
            isValid = false
        } else tilPass.error = null

        if (confirmPassword.isEmpty() || password != confirmPassword) {
            tilConfirm.error = "Passwords do not match"
            isValid = false
        } else tilConfirm.error = null

        if (isValid) {
            performFirebaseSignUp(name, email, password)
        }
    }

    private fun performFirebaseSignUp(name: String, email: String, pass: String) {
        lifecycleScope.launch {
            try {
                // 1. Create User in Firebase Auth
                val authResult = FirebaseManager.auth.createUserWithEmailAndPassword(email, pass).await()
                val firebaseUid = authResult.user?.uid ?: throw Exception("Failed to get UID")

                // 2. Save User to Firestore
                val userMap = hashMapOf(
                    "fullName" to name,
                    "email" to email,
                    "role" to "RESIDENT",
                    "uid" to firebaseUid
                )
                FirebaseManager.db.collection(FirebaseManager.USERS_COLLECTION)
                    .document(firebaseUid)
                    .set(userMap)
                    .await()

                // 3. Save to local Room Database for offline support
                val hashedPassword = BCrypt.hashpw(pass, BCrypt.gensalt())
                val userEntity = UserEntity(
                    fullName = name,
                    emailAddress = email,
                    mobileNumber = "", // Mobile optional now
                    password = hashedPassword,
                    role = "RESIDENT",
                    firebaseUid = firebaseUid
                )

                val db = KabarangayDatabase.getDatabase(requireContext())
                db.userDao().insertUser(userEntity)

                Toast.makeText(requireContext(), "Registration Successful!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_signUpFragment_to_loginFragment)

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
