package com.example.chitprime.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.chitprime.databinding.ActivityRegisterBinding
import com.example.chitprime.model.User
import com.example.chitprime.utils.Resource
import com.example.chitprime.utils.Validators
import com.example.chitprime.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.tvLogin.setOnClickListener { finish() }

        binding.btnSignUp.setOnClickListener {
            validateAndSignUp()
        }
    }

    private fun validateAndSignUp() {
        val name = binding.etFullName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()
        val termsAccepted = binding.cbTerms.isChecked

        if (name.length < 3) {
            binding.tilFullName.error = "Name must be at least 3 characters"
            return
        } else binding.tilFullName.error = null

        if (!Validators.isValidPhone(phone)) {
            binding.tilPhone.error = "Invalid phone number"
            return
        } else binding.tilPhone.error = null

        if (!Validators.isValidEmail(email)) {
            binding.tilEmail.error = "Invalid email format"
            return
        } else binding.tilEmail.error = null

        if (password.length < 8 || !password.any { it.isDigit() }) {
            binding.tilPassword.error = "Min 8 characters with at least one number"
            return
        } else binding.tilPassword.error = null

        if (password != confirmPassword) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            return
        } else binding.tilConfirmPassword.error = null

        if (!termsAccepted) {
            Toast.makeText(this, "Please accept Terms & Conditions", Toast.LENGTH_SHORT).show()
            return
        }

        // For the prototype/functional spec:
        // 1. Send OTP simulation
        val fullPhone = "+91$phone"
        viewModel.sendOtp(fullPhone, this)
    }

    private fun observeViewModel() {
        viewModel.otpStatus.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnSignUp.isEnabled = false
                    binding.btnSignUp.text = "Processing..."
                }
                is Resource.Success -> {
                    binding.btnSignUp.isEnabled = true
                    binding.btnSignUp.text = "Sign Up"
                    // Create the user account and save to Firebase
                    createUserAccount()
                }
                is Resource.Error -> {
                    binding.btnSignUp.isEnabled = true
                    binding.btnSignUp.text = "Sign Up"
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        viewModel.registerStatus.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnSignUp.isEnabled = false
                    binding.btnSignUp.text = "Creating Account..."
                }
                is Resource.Success -> {
                    binding.btnSignUp.isEnabled = true
                    binding.btnSignUp.text = "Sign Up"
                    Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                    // Navigate to login
                    val intent = Intent(this, LoginActivity::class.java).apply {
                        putExtra("phone", binding.etPhone.text.toString())
                        putExtra("showOtp", true)
                    }
                    startActivity(intent)
                    finish()
                }
                is Resource.Error -> {
                    binding.btnSignUp.isEnabled = true
                    binding.btnSignUp.text = "Sign Up"
                    Toast.makeText(this, resource.message ?: "Registration failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun createUserAccount() {
        val name = binding.etFullName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        val fullPhone = "+91$phone"
        val userId = "user_${System.currentTimeMillis()}"

        val newUser = User(
            uid = userId,
            name = name,
            email = email,
            phone = fullPhone,
            password = password, // In real app, this would be hashed
            role = "user",
            creditScore = 50, // Default credit score for new users
            joinedDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
            memberSince = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
            kycCompleted = false,
            isAdmin = false,
            verified = false
        )

        viewModel.registerUser(newUser)
    }
}
