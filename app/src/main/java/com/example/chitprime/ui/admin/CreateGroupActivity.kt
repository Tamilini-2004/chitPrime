package com.example.chitprime.ui.admin

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.chitprime.databinding.ActivityCreateGroupBinding
import com.example.chitprime.model.Group
import com.example.chitprime.viewmodel.AdminViewModel
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import java.util.UUID

@AndroidEntryPoint
class CreateGroupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateGroupBinding
    private val viewModel: AdminViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateGroupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDropdown()
        binding.btnCreateGroup.setOnClickListener { createGroup() }
    }

    private fun setupDropdown() {
        val types = arrayOf("auction", "lottery", "onRequest", "festival")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, types)
        binding.spinnerGroupType.setAdapter(adapter)
    }

    private fun createGroup() {
        val name = binding.etGroupName.text.toString().trim()
        val type = binding.spinnerGroupType.text.toString()
        val members = binding.etTotalMembers.text.toString().toIntOrNull() ?: 0
        val amount = binding.etAmount.text.toString().toDoubleOrNull() ?: 0.0
        val duration = binding.etDuration.text.toString().toIntOrNull() ?: 0

        if (name.isEmpty() || type.isEmpty() || members <= 0 || amount <= 0.0 || duration <= 0) {
            Toast.makeText(this, "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
            return
        }

        val groupId = UUID.randomUUID().toString()
        val adminId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        val newGroup = Group(
            groupId = groupId,
            groupName = name,
            groupType = type,
            totalMembers = members,
            contributionAmount = amount,
            durationMonths = duration,
            startDate = System.currentTimeMillis(),
            status = "open",
            membersList = emptyList(),
            adminId = adminId
        )

        viewModel.createGroup(newGroup)
        Toast.makeText(this, "Group Created Successfully", Toast.LENGTH_SHORT).show()
        finish()
    }
}
