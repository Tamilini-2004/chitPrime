package com.example.chitprime.ui.kyc

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.chitprime.databinding.ActivityKycBinding
import com.example.chitprime.network.CloudinaryApi
import com.example.chitprime.ui.dashboard.DashboardActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class KycActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKycBinding

    @Inject
    lateinit var cloudinaryApi: CloudinaryApi

    @Inject
    lateinit var firestore: FirebaseFirestore

    private var profilePhotoUrl: String? = null
    private var aadhaarFrontUrl: String? = null
    private var aadhaarBackUrl: String? = null
    private var panCardUrl: String? = null

    private var currentUploadType: String? = null

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri = result.data?.data
            imageUri?.let { uploadToCloudinary(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKycBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnUploadProfile.setOnClickListener {
            currentUploadType = "PROFILE"
            openGallery()
        }
        binding.btnAadhaarFront.setOnClickListener {
            currentUploadType = "AADHAAR_FRONT"
            openGallery()
        }
        binding.btnAadhaarBack.setOnClickListener {
            currentUploadType = "AADHAAR_BACK"
            openGallery()
        }
        binding.btnPanCard.setOnClickListener {
            currentUploadType = "PAN"
            openGallery()
        }

        binding.btnSubmitKyc.setOnClickListener {
            submitKyc()
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        selectImageLauncher.launch(intent)
    }

    private fun uploadToCloudinary(uri: Uri) {
        val filePath = getPathFromUri(uri)
        if (filePath.isNullOrEmpty()) {
            Toast.makeText(this, "Failed to get image path", Toast.LENGTH_SHORT).show()
            return
        }
        
        val file = File(filePath)
        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
        
        val preset = MultipartBody.Part.createFormData("upload_preset", "kyc_preset")
        val folder = MultipartBody.Part.createFormData("folder", "kyc_documents")

        binding.btnSubmitKyc.isEnabled = false
        binding.btnSubmitKyc.text = "Uploading..."

        lifecycleScope.launch {
            try {
                val response = cloudinaryApi.uploadImage("duwiwwuvj", body, preset, folder)
                handleUploadSuccess(response.secure_url)
            } catch (e: Exception) {
                Toast.makeText(this@KycActivity, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.btnSubmitKyc.isEnabled = true
                binding.btnSubmitKyc.text = "Submit KYC"
            }
        }
    }

    private fun handleUploadSuccess(url: String) {
        when (currentUploadType) {
            "PROFILE" -> {
                profilePhotoUrl = url
                binding.ivProfile.setImageURI(null)
                Toast.makeText(this, "Profile photo uploaded!", Toast.LENGTH_SHORT).show()
            }
            "AADHAAR_FRONT" -> {
                aadhaarFrontUrl = url
                binding.btnAadhaarFront.text = "Front Uploaded ✓"
            }
            "AADHAAR_BACK" -> {
                aadhaarBackUrl = url
                binding.btnAadhaarBack.text = "Back Uploaded ✓"
            }
            "PAN" -> {
                panCardUrl = url
                binding.btnPanCard.text = "PAN Uploaded ✓"
            }
        }
        binding.btnSubmitKyc.isEnabled = true
        binding.btnSubmitKyc.text = "Submit KYC"
    }

    private fun getPathFromUri(uri: Uri): String? {
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = contentResolver.query(uri, projection, null, null, null)
        return cursor?.use {
            if (it.moveToFirst()) {
                val columnIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                it.getString(columnIndex)
            } else null
        }
    }

    private fun submitKyc() {
        val name = binding.etFullName.text.toString().trim()
        val aadhaar = binding.etAadhaarNumber.text.toString().trim()
        val pan = binding.etPanNumber.text.toString().trim()

        if (name.isEmpty() || aadhaar.length != 12 || pan.length != 10 ||
            profilePhotoUrl == null || aadhaarFrontUrl == null || aadhaarBackUrl == null || panCardUrl == null) {
            Toast.makeText(this, "Please complete all required fields and uploads", Toast.LENGTH_LONG).show()
            return
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        binding.btnSubmitKyc.isEnabled = false
        binding.btnSubmitKyc.text = "Submitting..."

        val updates = hashMapOf<String, Any>(
            "kycStatus" to "PENDING",
            "aadhaarUrl" to aadhaarFrontUrl!!, // Simplified for this flow
            "aadhaarBackUrl" to aadhaarBackUrl!!,
            "panUrl" to panCardUrl!!,
            "name" to name,
            "aadhaarNumber" to aadhaar,
            "panNumber" to pan
        )

        firestore.collection("users").document(uid)
            .update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "KYC Submitted Successfully!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, DashboardActivity::class.java))
                finish()
            }
            .addOnFailureListener {
                binding.btnSubmitKyc.isEnabled = true
                binding.btnSubmitKyc.text = "Submit KYC"
                Toast.makeText(this, "Failed to update KYC status", Toast.LENGTH_SHORT).show()
            }
    }
}
