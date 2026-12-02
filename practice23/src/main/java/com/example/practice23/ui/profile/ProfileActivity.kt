package com.example.practice23.ui.profile

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.practice23.Practice23Application
import com.example.practice23.R
import com.example.practice23.data.ProfilePhotoStorage
import com.example.practice23.databinding.ActivityProfileBinding
import com.example.practice23.ui.components.ProfileDetails
import com.example.practice23.ui.login.LoginActivity
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ProfileActivity : ComponentActivity() {
    private val authRepository get() = (application as Practice23Application).authRepository

    private lateinit var binding: ActivityProfileBinding
    private lateinit var details: ProfileDetails
    private val photos by lazy { ProfilePhotoStorage(filesDir) }
    private var profileId: String? = null
    private var captureOwnerId: String? = null

    private val camera = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { photo ->
        val userId = captureOwnerId
        captureOwnerId = null
        if (photo != null && userId != null) savePhoto(userId, photo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        details = ProfileDetails(binding.profileDetails)
        setContentView(binding.root)
        captureOwnerId = savedInstanceState?.getString(CAPTURE_OWNER_ID)

        details.onAvatarClick { openCamera() }
        binding.retryButton.setOnClickListener { loadProfile() }
        binding.logoutButton.setOnClickListener {
            lifecycleScope.launch {
                binding.logoutButton.isEnabled = false
                returnToSignIn()
            }
        }
        loadProfile()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CAPTURE_OWNER_ID, captureOwnerId)
    }

    private fun loadProfile() {
        binding.retryButton.isVisible = false
        binding.messageTextView.isVisible = false
        binding.progressBar.isVisible = true
        binding.logoutButton.isEnabled = false
        lifecycleScope.launch {
            try {
                val user = authRepository.getProfile()
                val photo = photos.read(user.id)
                profileId = user.id
                details.show(user, photo)
            } catch (error: HttpException) {
                if (error.code() == 401 || error.code() == 403) returnToSignIn()
                else showLoadError(getString(R.string.error_server, error.code()))
            } catch (error: IOException) {
                showLoadError(getString(R.string.error_no_connection))
            } finally {
                binding.progressBar.isVisible = false
                binding.logoutButton.isEnabled = true
            }
        }
    }

    private fun showLoadError(message: String) {
        binding.messageTextView.text = message
        binding.messageTextView.isVisible = true
        binding.retryButton.isVisible = true
    }

    private fun openCamera() {
        if (captureOwnerId != null || !details.isAvatarEnabled) return
        captureOwnerId = profileId ?: return
        try {
            camera.launch(null)
        } catch (_: ActivityNotFoundException) {
            captureOwnerId = null
            Toast.makeText(this, R.string.error_no_camera, Toast.LENGTH_LONG).show()
        }
    }

    private fun savePhoto(userId: String, photo: Bitmap) {
        lifecycleScope.launch {
            details.isAvatarEnabled = false
            try {
                photos.save(userId, photo)
                if (profileId == userId) details.showPhoto(photo)
            } catch (_: IOException) {
                Toast.makeText(this@ProfileActivity, R.string.error_photo_save, Toast.LENGTH_LONG).show()
            } finally {
                details.isAvatarEnabled = true
            }
        }
    }

    private suspend fun returnToSignIn() {
        authRepository.logout()
        startActivity(Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    private companion object {
        const val CAPTURE_OWNER_ID = "capture_owner_id"
    }
}
