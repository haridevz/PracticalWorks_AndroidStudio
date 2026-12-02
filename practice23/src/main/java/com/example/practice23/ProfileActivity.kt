package com.example.practice23

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.practice23.databinding.ActivityProfileBinding
import com.example.practiceauth.R as AuthR
import com.example.practiceauth.SessionActivity
import com.example.practiceauth.model.User
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ProfileActivity : SessionActivity() {
    override val signInActivity = LoginActivity::class.java

    private lateinit var binding: ActivityProfileBinding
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
        setContentView(binding.root)
        captureOwnerId = savedInstanceState?.getString(CAPTURE_OWNER_ID)

        binding.avatarButton.setOnClickListener { openCamera() }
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
                showProfile(user, photos.read(user.id))
            } catch (error: HttpException) {
                if (error.code() == 401 || error.code() == 403) returnToSignIn()
                else showLoadError(getString(AuthR.string.error_server, error.code()))
            } catch (error: IOException) {
                showLoadError(getString(AuthR.string.error_no_connection))
            } finally {
                binding.progressBar.isVisible = false
                binding.logoutButton.isEnabled = true
            }
        }
    }

    private fun showProfile(user: User, photo: Bitmap?) {
        profileId = user.id
        binding.nameTextView.text = user.name?.takeIf { it.isNotBlank() }
            ?: user.username?.takeIf { it.isNotBlank() }
            ?: user.email.orEmpty()
        binding.emailTextView.text = user.email.orEmpty()
        binding.emailTextView.isVisible = !user.email.isNullOrBlank()
        photo?.let(::displayPhoto)
        binding.profileContent.isVisible = true
    }

    private fun showLoadError(message: String) {
        binding.messageTextView.text = message
        binding.messageTextView.isVisible = true
        binding.retryButton.isVisible = true
    }

    private fun openCamera() {
        if (captureOwnerId != null || !binding.avatarButton.isEnabled) return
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
            binding.avatarButton.isEnabled = false
            try {
                photos.save(userId, photo)
                if (profileId == userId) displayPhoto(photo)
            } catch (_: IOException) {
                Toast.makeText(this@ProfileActivity, R.string.error_photo_save, Toast.LENGTH_LONG).show()
            } finally {
                binding.avatarButton.isEnabled = true
            }
        }
    }

    private fun displayPhoto(photo: Bitmap) {
        binding.avatarButton.setPadding(0, 0, 0, 0)
        binding.avatarButton.setImageBitmap(photo)
        binding.avatarButton.contentDescription = getString(R.string.change_profile_photo)
    }

    private companion object {
        const val CAPTURE_OWNER_ID = "capture_owner_id"
    }
}
