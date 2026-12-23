package com.helpcrunch.demo.screens

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.helpcrunch.demo.R
import com.helpcrunch.demo.databinding.ActivityUserDataBinding
import com.helpcrunch.library.core.Callback
import com.helpcrunch.library.core.HCError
import com.helpcrunch.library.core.HelpCrunch
import com.helpcrunch.library.core.HelpCrunch.updateUser
import com.helpcrunch.library.core.HelpCrunch.userAuth
import com.helpcrunch.library.core.models.user.HCUser

class UserDataActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserDataBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun initViews() = with(binding) {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                insets.left,
                insets.top,
                insets.right,
                insets.bottom
            )

            WindowInsetsCompat.CONSUMED
        }

        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = true

        setSupportActionBar(binding.toolbar)

        if (supportActionBar != null) {
            supportActionBar!!.setTitle(R.string.change_user_data)
            supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        }

        val currentUser = HelpCrunch.getUser()
        if (currentUser != null) {
            setUser(currentUser)
        }
        saveUserDataButton.setOnClickListener { updateUserData() }
        logoutButton.setOnClickListener { logout() }
    }

    private fun logout() = with(binding) {
        logoutButtonIcon.setLoading(true)
        logoutButton.isEnabled = false
        saveUserDataButton.isEnabled = false

        HelpCrunch.logout(object : Callback<Any?>() {
            override fun onSuccess(result: Any?) {
                Toast.makeText(this@UserDataActivity, "Success", Toast.LENGTH_SHORT).show()
                logoutButtonIcon.setLoading(false)
                logoutButton.isEnabled = true
                saveUserDataButton.isEnabled = true
            }

            override fun onError(error: HCError) {
                Toast.makeText(this@UserDataActivity, error.toString(), Toast.LENGTH_SHORT).show()
                logoutButtonIcon.setLoading(false)
                logoutButton.isEnabled = true
                saveUserDataButton.isEnabled = true
            }
        })
    }

    private fun updateUserData() {
        val registerUserId = binding.userIdEditText.text.toString()
        showProgress(true)
        doUpdateUser(registerUserId)
    }

    private fun doUpdateUser(registerUserId: String) {
        val username = binding.nameEditText.text.toString()

        val registerUser = HCUser.Builder()
            .withName(username)
            .withEmail(binding.emailEditText.text.toString())
            .withPhone(binding.phoneEditText.text.toString())
            .withUserId(registerUserId)
            .withCompany(binding.companyEditText.text.toString())
            .build()

        val callback = object : Callback<HCUser>() {
            override fun onSuccess(result: HCUser) {
                Toast.makeText(
                    this@UserDataActivity,
                    getString(R.string.data_saved),
                    Toast.LENGTH_SHORT
                ).show()
                showProgress(false)
            }

            override fun onError(error: HCError) {
                Toast.makeText(this@UserDataActivity, error.toString(), Toast.LENGTH_SHORT)
                    .show()
                showProgress(false)
            }
        }

        // userAuth signs in as this user: another user ID is another person with their own chats.
        // updateUser changes the fields of the current one
        if (binding.signIn.isChecked) {
            userAuth(registerUser, callback)
        } else {
            updateUser(registerUser, callback)
        }
    }

    private fun showProgress(isProgress: Boolean) = with(binding) {
        saveUserDataButtonIcon.setLoading(isProgress)
        saveUserDataButton.isEnabled = isProgress.not()
    }

    private fun setUser(currentUser: HCUser) = with(binding) {
        nameEditText.setText(currentUser.name)
        emailEditText.setText(currentUser.email)
        phoneEditText.setText(currentUser.phone)
        userIdEditText.setText(currentUser.userId)
        companyEditText.setText(currentUser.company)
    }
}
