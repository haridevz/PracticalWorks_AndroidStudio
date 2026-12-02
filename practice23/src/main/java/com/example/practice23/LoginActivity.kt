package com.example.practice23

import com.example.practiceauth.SignInActivity

class LoginActivity : SignInActivity() {
    override val destination = ProfileActivity::class.java
}
