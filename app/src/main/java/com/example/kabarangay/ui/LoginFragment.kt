package com.example.kabarangay.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.kabarangay.R
import com.example.kabarangay.databinding.FragmentLoginBinding
import com.example.kabarangay.remote.FirebaseManager
import com.example.kabarangay.room.KabarangayDatabase
import com.example.kabarangay.room.user.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.mindrot.jbcrypt.BCrypt

class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSignIn.setOnClickListener {
            performLogin()
        }

        binding.textViewSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_signUpFragment)
        }
    }

    private fun performLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                // 1. Attempt Online Login with Firebase
                val authResult = FirebaseManager.auth.signInWithEmailAndPassword(email, password).await()
                val firebaseUser = authResult.user

                if (firebaseUser != null) {
                    // Fetch user details from Firestore
                    val userDoc = FirebaseManager.db.collection(FirebaseManager.USERS_COLLECTION)
                        .document(firebaseUser.uid)
                        .get()
                        .await()

                    val role = userDoc.getString("role") ?: "RESIDENT"
                    val fullName = userDoc.getString("fullName") ?: ""

                    // Sync to local Room (Offline Support)
                    withContext(Dispatchers.IO) {
                        val db = KabarangayDatabase.getDatabase(requireContext())
                        val localUser = db.userDao().findUserByEmail(email)

                        val userEntity = UserEntity(
                            id = localUser?.id ?: 0,
                            fullName = fullName,
                            emailAddress = email,
                            mobileNumber = localUser?.mobileNumber ?: "",
                            password = BCrypt.hashpw(password, BCrypt.gensalt()), // Save local hash for offline fallback
                            role = role,
                            firebaseUid = firebaseUser.uid
                        )
                        db.userDao().insertUser(userEntity)
                    }

                    completeLogin(role)
                }
            } catch (e: Exception) {
                // 2. Offline Fallback: Attempt local login with Room
                attemptLocalLogin(email, password)
            }
        }
    }

    private suspend fun attemptLocalLogin(email: String, password: String) {
        withContext(Dispatchers.IO) {
            val db = KabarangayDatabase.getDatabase(requireContext())
            val user = db.userDao().findUserByEmail(email)

            withContext(Dispatchers.Main) {
                if (user != null && BCrypt.checkpw(password, user.password)) {
                    Toast.makeText(requireContext(), "Offline login successful", Toast.LENGTH_SHORT).show()
                    completeLogin(user.role)
                } else {
                    Toast.makeText(requireContext(), "Login failed: ${email}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun completeLogin(role: String) {
        val sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        sharedPref.edit().putString("user_role", role).apply()
        findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
