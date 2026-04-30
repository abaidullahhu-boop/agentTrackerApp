package com.st.callcollector

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class LoginActivity : AppCompatActivity() {
    private var crmBaseUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val prefs = getSharedPreferences("callcollector", Context.MODE_PRIVATE)
        val forceCrmSetup = intent.getBooleanExtra(EXTRA_FORCE_CRM_SETUP, false)
        crmBaseUrl = CrmConfig.getBaseUrl(this)

        if (!forceCrmSetup && crmBaseUrl != null && prefs.getString("token", null) != null) {
            goToMain()
            return
        }

        val formTitle = findViewById<TextView>(R.id.formTitle)
        val crmSetupContainer = findViewById<LinearLayout>(R.id.crmSetupContainer)
        val loginContainer = findViewById<LinearLayout>(R.id.loginContainer)
        val crmUrlField = findViewById<EditText>(R.id.crmUrlField)
        val saveCrmButton = findViewById<Button>(R.id.saveCrmButton)
        val emailField    = findViewById<EditText>(R.id.emailField)
        val passwordField = findViewById<EditText>(R.id.passwordField)
        val loginButton   = findViewById<Button>(R.id.loginButton)
        val errorText     = findViewById<TextView>(R.id.errorText)
        val progressBar   = findViewById<ProgressBar>(R.id.progressBar)

        fun showCrmSetup(prefill: String?) {
            formTitle.text = "CRM Setup"
            crmSetupContainer.visibility = View.VISIBLE
            loginContainer.visibility = View.GONE
            loginButton.visibility = View.GONE
            progressBar.visibility = View.GONE
            if (!prefill.isNullOrBlank()) {
                crmUrlField.setText(prefill)
                crmUrlField.setSelection(prefill.length)
            }
            errorText.visibility = View.GONE
        }

        fun showLoginForm() {
            formTitle.text = "Sign In"
            crmSetupContainer.visibility = View.GONE
            loginContainer.visibility = View.VISIBLE
            loginButton.visibility = View.VISIBLE
            progressBar.visibility = View.GONE
            errorText.visibility = View.GONE
        }

        saveCrmButton.setOnClickListener {
            val input = crmUrlField.text.toString()
            val saved = CrmConfig.saveBaseUrl(this, input)
            if (saved == null) {
                errorText.text = "Please enter a valid CRM URL"
                errorText.visibility = View.VISIBLE
            } else {
                crmBaseUrl = saved
                showLoginForm()
            }
        }

        if (crmBaseUrl == null || forceCrmSetup) {
            showCrmSetup(crmBaseUrl)
        } else {
            showLoginForm()
        }

        loginButton.setOnClickListener {
            val email    = emailField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                errorText.text = "Please enter email and password"
                errorText.visibility = View.VISIBLE
                return@setOnClickListener
            }

            loginButton.isEnabled = false
            progressBar.visibility = View.VISIBLE
            errorText.visibility = View.GONE

            CoroutineScope(Dispatchers.IO).launch {
                val result = doLogin(email, password)
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    loginButton.isEnabled = true
                    if (result.first) {
                        goToMain()
                    } else {
                        errorText.text = result.second
                        errorText.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun doLogin(email: String, password: String): Pair<Boolean, String> {
        val baseUrl = crmBaseUrl ?: CrmConfig.getBaseUrl(this)
            ?: return Pair(false, "CRM URL is not configured")
        return try {
            val url = URL("$baseUrl/api/auth/login")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "*/*")
            conn.doOutput = true
            conn.connectTimeout = 10000
            conn.readTimeout = 10000

            val body = """{"email":"$email","password":"$password"}"""
            OutputStreamWriter(conn.outputStream).use { it.write(body) }

            val responseCode = conn.responseCode
            val response = if (responseCode in 200..299) {
                conn.inputStream.bufferedReader().readText()
            } else {
                conn.errorStream?.bufferedReader()?.readText() ?: ""
            }

            if (responseCode == 200) {
                val json  = JSONObject(response)
                val token = json.getString("token")
                val user  = json.getJSONObject("user")
                val name  = user.getString("name")
                val userId = extractUserId(json, user)

                // save token + user info
                getSharedPreferences("callcollector", Context.MODE_PRIVATE).edit()
                    .putString("token", token)
                    .putString("userName", name)
                    .putString("userEmail", email)
                    .putString("userId", userId)
                    .apply()

                Pair(true, "OK")
            } else {
                val errBody = conn.errorStream?.bufferedReader()?.readText() ?: "Login failed"
                Pair(false, "Error: $responseCode — $errBody")
            }
        } catch (e: Exception) {
            Pair(false, "Network error: ${e.message}")
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun extractUserId(root: JSONObject, user: JSONObject): String {
        return when {
            root.has("user_id") && !root.isNull("user_id") -> root.getString("user_id")
            root.has("userId") && !root.isNull("userId") -> root.getString("userId")
            user.has("user_id") && !user.isNull("user_id") -> user.getString("user_id")
            user.has("userId") && !user.isNull("userId") -> user.getString("userId")
            user.has("id") && !user.isNull("id") -> user.getString("id")
            else -> ""
        }
    }

    companion object {
        const val EXTRA_FORCE_CRM_SETUP = "force_crm_setup"
    }
}