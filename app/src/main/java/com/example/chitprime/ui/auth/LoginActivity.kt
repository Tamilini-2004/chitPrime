package com.example.chitprime.ui.auth

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.chitprime.R
import com.example.chitprime.databinding.ActivityLoginBinding
import com.example.chitprime.ui.admin.AdminDashboardActivity
import com.example.chitprime.ui.dashboard.DashboardActivity
import com.example.chitprime.ui.kyc.KycActivity
import com.example.chitprime.utils.Constants
import com.example.chitprime.utils.Resource
import com.example.chitprime.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRememberMe()
        setupLoginToggles()
        setupListeners()
        observeViewModel()
    }

    private fun setupRememberMe() {
        val rememberedPhone = viewModel.getRememberedPhone()
        if (rememberedPhone != null) {
            binding.etPhoneNumber.setText(rememberedPhone)
            binding.cbRememberMe.isChecked = true
        }
    }

    private fun setupLoginToggles() {
        binding.btnMemberLogin.setOnClickListener {
            updateToggleState(true)
        }

        binding.btnAdminLogin.setOnClickListener {
            updateToggleState(false)
        }
    }

    private fun updateToggleState(isMember: Boolean) {
        val activeColor = ContextCompat.getColorStateList(this, R.color.primaryColor)
        val inactiveColor = ContextCompat.getColorStateList(this, R.color.light_grey)
        
        if (isMember) {
            binding.btnMemberLogin.backgroundTintList = activeColor
            binding.btnMemberLogin.setTextColor(Color.WHITE)
            binding.btnAdminLogin.backgroundTintList = inactiveColor
            binding.btnAdminLogin.setTextColor(Color.BLACK)

            binding.llMemberLogin.visibility = View.VISIBLE
            binding.llAdminLogin.visibility = View.GONE
        } else {
            binding.btnAdminLogin.backgroundTintList = activeColor
            binding.btnAdminLogin.setTextColor(Color.WHITE)
            binding.btnMemberLogin.backgroundTintList = inactiveColor
            binding.btnMemberLogin.setTextColor(Color.BLACK)

            binding.llAdminLogin.visibility = View.VISIBLE
            binding.llMemberLogin.visibility = View.GONE
        }
    }

    private fun setupListeners() {
        binding.tvSignUp.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnSendOtp.setOnClickListener {
            val phone = binding.etPhoneNumber.text.toString().trim()
            viewModel.sendOtp("+91$phone", this)
        }

        binding.btnVerifyOtp.setOnClickListener {
            val otp = binding.etOtp.text.toString().trim()
            val phone = binding.etPhoneNumber.text.toString().trim()
            viewModel.setRememberMe(binding.cbRememberMe.isChecked, phone)
            viewModel.verifyOtp(otp)
        }

        binding.btnAdminLoginSubmit.setOnClickListener {
            val email = binding.etAdminEmail.text.toString().trim()
            val password = binding.etAdminPassword.text.toString().trim()
            
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Handle mock admin login for functional prototype
            val mockAdmin = Constants.MOCK_USERS.find { it.isAdmin && it.email == email }
            if (mockAdmin != null && password == "admin123") {
                viewModel.logout() // Clear any existing session
                // We'll need a way to mock the firebase auth state for the session manager
                // For now, let's just trigger the admin dashboard
                startActivity(Intent(this, AdminDashboardActivity::class.java))
                finish()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    checkUserStatus()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Admin Login Failed: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun observeViewModel() {
        viewModel.otpStatus.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnSendOtp.isEnabled = false
                    binding.btnSendOtp.text = "Sending..."
                }
                is Resource.Success -> {
                    binding.btnSendOtp.isEnabled = true
                    binding.btnSendOtp.text = "Resend OTP"
                    binding.tilOtp.visibility = View.VISIBLE
                    binding.btnVerifyOtp.visibility = View.VISIBLE
                    Toast.makeText(this, "OTP Sent Successfully! Hint: 123456", Toast.LENGTH_LONG).show()
                }
                is Resource.Error -> {
                    binding.btnSendOtp.isEnabled = true
                    binding.btnSendOtp.text = "Send OTP"
                    Toast.makeText(this, resource.message ?: "Error sending OTP", Toast.LENGTH_LONG).show()
                }
            }
        }

        viewModel.loginStatus.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnVerifyOtp.isEnabled = false
                    binding.btnVerifyOtp.text = "Verifying..."
                }
                is Resource.Success -> {
                    binding.btnVerifyOtp.isEnabled = true
                    binding.btnVerifyOtp.text = "Verify & Login"

                    // Handle mock user navigation directly
                    val user = resource.data
                    if (user != null && Constants.MOCK_USERS.any { it.uid == user.uid }) {
                        if (user.isAdmin) {
                            startActivity(Intent(this, AdminDashboardActivity::class.java))
                        } else {
                            startActivity(Intent(this, DashboardActivity::class.java))
                        }
                        finish()
                        return@observe
                    }

                    // For real Firebase users, check status
                    checkUserStatus()
                }
                is Resource.Error -> {
                    binding.btnVerifyOtp.isEnabled = true
                    binding.btnVerifyOtp.text = "Verify & Login"
                    Toast.makeText(this, resource.message ?: "Login Failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun checkUserStatus() {
        val uid = auth.currentUser?.uid ?: return

        // Check mock users first
        val mockUser = Constants.MOCK_USERS.find { it.uid == uid }
        if (mockUser != null) {
            if (mockUser.isAdmin) {
                startActivity(Intent(this, AdminDashboardActivity::class.java))
            } else {
                startActivity(Intent(this, DashboardActivity::class.java))
            }
            finish()
            return
        }

        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                val isAdmin = document.getBoolean("isAdmin") ?: false
                if (isAdmin) {
                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                    finish()
                    return@addOnSuccessListener
                }

                if (!document.exists()) {
                    startActivity(Intent(this, ProfileSetupActivity::class.java))
                } else {
                    val kycCompleted = document.getBoolean("kycCompleted") ?: false
                    if (kycCompleted) {
                        startActivity(Intent(this, DashboardActivity::class.java))
                    } else {
                        startActivity(Intent(this, KycActivity::class.java))
                    }
                }
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error checking status", Toast.LENGTH_SHORT).show()
            }
    }
}
