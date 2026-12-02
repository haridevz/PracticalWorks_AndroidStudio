package com.example.practice23.ui.components

import android.graphics.Bitmap
import androidx.core.view.isVisible
import com.example.practice23.R
import com.example.practice23.databinding.ViewProfileDetailsBinding
import com.example.practice23.model.User

internal class ProfileDetails(private val binding: ViewProfileDetailsBinding) {
    var isAvatarEnabled: Boolean
        get() = binding.avatarButton.isEnabled
        set(enabled) {
            binding.avatarButton.isEnabled = enabled
        }

    fun onAvatarClick(action: () -> Unit) {
        binding.avatarButton.setOnClickListener { action() }
    }

    fun show(user: User, photo: Bitmap?) {
        binding.nameTextView.text = user.name?.takeIf { it.isNotBlank() }
            ?: user.username?.takeIf { it.isNotBlank() }
            ?: user.email.orEmpty()
        binding.emailTextView.text = user.email.orEmpty()
        binding.emailTextView.isVisible = !user.email.isNullOrBlank()
        photo?.let(::showPhoto)
        binding.root.isVisible = true
    }

    fun showPhoto(photo: Bitmap) {
        binding.avatarButton.apply {
            setPadding(0, 0, 0, 0)
            setImageBitmap(photo)
            contentDescription = context.getString(R.string.change_profile_photo)
        }
    }
}
