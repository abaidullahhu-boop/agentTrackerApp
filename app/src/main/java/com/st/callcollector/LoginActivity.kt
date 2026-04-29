package com.st.callcollector

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // already logged in → skip to main
        val prefs = getSharedPreferences("callcollector", Context.MODE_PRIVATE)
        if (prefs.getString("token", null) != null) {
            goToMain()
            return
        }

        setContentView(R.layout.activity_login)

        val emailField    = findViewById<EditText>(R.id.emailField)
        val passwordField = findViewById<EditText>(R.id.passwordField)
        val loginButton   = findViewById<Button>(R.id.loginButton)
        val errorText     = findViewById<TextView>(R.id.errorText)
        val progressBar   = findViewById<ProgressBar>(R.id.progressBar)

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
        return try {
            val url = URL("https://msj-app-ohhcy.ondigitalocean.app/api/auth/login")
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
            val response = conn.inputStream.bufferedReader().readText()

            if (responseCode == 200) {
                val json  = JSONObject(response)
                val token = json.getString("token")
                val user  = json.getJSONObject("user")
                val name  = user.getString("name")

                // save token + user info
                getSharedPreferences("callcollector", Context.MODE_PRIVATE).edit()
                    .putString("token", token)
                    .putString("userName", name)
                    .putString("userEmail", email)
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
}