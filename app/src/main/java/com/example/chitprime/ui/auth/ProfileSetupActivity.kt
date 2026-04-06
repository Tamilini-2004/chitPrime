package com.example.chitprime.ui.auth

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
import com.bumptech.glide.Glide
import com.example.chitprime.R
import com.example.chitprime.databinding.ActivityProfileSetupBinding
import com.example.chitprime.network.CloudinaryApi
import com.example.chitprime.ui.kyc.KycActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class ProfileSetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileSetupBinding

    @Inject
    lateinit var cloudinaryApi: CloudinaryApi

    @Inject
    lateinit var firestore: FirebaseFirestore

    private val auth = FirebaseAuth.getInstance()
    private var profileImageUrl: String = ""

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri = result.data?.data
            imageUri?.let { uploadToCloudinary(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.etEmail.setText(auth.currentUser?.email ?: "")

        binding.btnPickImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            selectImageLauncher.launch(intent)
        }

        binding.btnContinue.setOnClickListener {
            saveProfile()
        }
    }

    private fun uploadToCloudinary(uri: Uri) {
        val filePath = getPathFromUri(uri)
        if (filePath.isEmpty()) return

        val file = File(filePath)
        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
        
        val preset = MultipartBody.Part.createFormData("upload_preset", "kyc_preset")
        val folder = MultipartBody.Part.createFormData("folder", "profile_images")

        binding.progressBar.visibility = View.VISIBLE
        binding.btnContinue.isEnabled = false

        lifecycleScope.launch {
            try {
                val response = cloudinaryApi.uploadImage("duwiwwuvj", body, preset, folder)
                profileImageUrl = response.secure_url
                Glide.with(this@ProfileSetupActivity)
                    .load(profileImageUrl)
                    .circleCrop()
                    .into(binding.ivProfileSetup)
                Toast.makeText(this@ProfileSetupActivity, "Image Uploaded", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@ProfileSetupActivity, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnContinue.isEnabled = true
            }
        }
    }

    private fun saveProfile() {
        val name = binding.etFullName.text.toString().trim()
        if (name.isEmpty()) {
            binding.tilFullName.error = "Name is required"
            return
        }

        val uid = auth.currentUser?.uid ?: return
        val date = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())

        val userData = hashMapOf(
            "name" to name,
            "profileImage" to profileImageUrl,
            "verified" to false,
            "memberSince" to date,
            "creditScore" to 0,
            "uid" to uid,
            "kycCompleted" to false
        )

        binding.progressBar.visibility = View.VISIBLE

        firestore.collection("users").document(uid)
            .set(userData)
            .addOnSuccessListener {
                // Navigate to KYC screen after profile setup
                startActivity(Intent(this, KycActivity::class.java))
                finish()
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this, "Failed to save profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun getPathFromUri(uri: Uri): String {
        var path = ""
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = contentResolver.query(uri, projection, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val columnIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                path = it.getString(columnIndex)
            }
        }
        return path
    }
}
