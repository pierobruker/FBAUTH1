package com.ucsm.fbauth1

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

class LoginActivity : AppCompatActivity() {

    // -------------------------------------------------------------------------
    // Variables de Firebase y UI
    // -------------------------------------------------------------------------
    private lateinit var mAuth: FirebaseAuth

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSignInOrRegister: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView

    // -------------------------------------------------------------------------
    // onCreate
    // -------------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Obtener instancia de FirebaseAuth
        mAuth = FirebaseAuth.getInstance()

        // Vincular vistas
        etEmail               = findViewById(R.id.etEmail)
        etPassword            = findViewById(R.id.etPassword)
        btnSignInOrRegister   = findViewById(R.id.btnSignInOrRegister)
        progressBar           = findViewById(R.id.progressBar)
        tvStatus              = findViewById(R.id.tvStatus)

        // Un solo botón para ambas acciones
        btnSignInOrRegister.setOnClickListener {
            performLoginOrRegistration()
        }
    }

    // -------------------------------------------------------------------------
    // onStart: si ya hay sesión activa, ir directo a MainActivity
    // -------------------------------------------------------------------------
    override fun onStart() {
        super.onStart()
        val currentUser = mAuth.currentUser
        if (currentUser != null) {
            goToMainActivity()
        }
    }

    // -------------------------------------------------------------------------
    // performLoginOrRegistration
    // Valida campos y decide si registrar o iniciar sesión
    // -------------------------------------------------------------------------
    private fun performLoginOrRegistration() {
        val email    = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // --- Validaciones básicas ---
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Formato de email inválido"
            etEmail.requestFocus()
            return
        }

        if (TextUtils.isEmpty(password) || password.length < 6) {
            etPassword.error = "La contraseña debe tener al menos 6 caracteres"
            etPassword.requestFocus()
            return
        }

        // --- Mostrar progreso ---
        showLoading(true)

        // --- PASO 1: Intentar iniciar sesión ---
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->

                if (task.isSuccessful) {
                    // ✅ Login exitoso
                    showLoading(false)
                    val user = mAuth.currentUser
                    showToast("¡Bienvenido, ${user?.email}!")
                    goToMainActivity()

                } else {
                    val exception = task.exception
                    
                    when (exception) {
                        // Usuario no existe (Error explícito en versiones antiguas)
                        is FirebaseAuthInvalidUserException -> {
                            tvStatus.text = "Usuario nuevo detectado. Registrando..."
                            tvStatus.visibility = View.VISIBLE
                            registerNewUser(email, password)
                        }

                        // Error de credenciales (Puede ser usuario inexistente O pass mal en SDK nuevo)
                        is FirebaseAuthInvalidCredentialsException -> {
                            // Intentamos registrar. Si el usuario no existe, se creará.
                            // Si ya existe, registerNewUser manejará la colisión indicando pass incorrecta.
                            tvStatus.text = "Verificando cuenta..."
                            tvStatus.visibility = View.VISIBLE
                            registerNewUser(email, password)
                        }

                        else -> {
                            showLoading(false)
                            showToast("Error: ${exception?.message}")
                        }
                    }
                }
            }
    }

    // -------------------------------------------------------------------------
    // registerNewUser
    // Se llama solo cuando el usuario no existe en Firebase
    // -------------------------------------------------------------------------
    private fun registerNewUser(email: String, password: String) {
        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                showLoading(false)
                tvStatus.visibility = View.GONE

                if (task.isSuccessful) {
                    showToast("¡Cuenta creada exitosamente! Bienvenido, $email")
                    goToMainActivity()
                } else {
                    val exception = task.exception

                    when (exception) {
                        // El usuario YA existe → la contraseña que ingresó es incorrecta
                        is FirebaseAuthUserCollisionException -> {
                            etPassword.error = "Contraseña incorrecta para este email"
                            etPassword.requestFocus()
                        }

                        is FirebaseAuthWeakPasswordException ->
                            etPassword.error = "Contraseña muy débil (mínimo 6 caracteres)"

                        is FirebaseAuthInvalidCredentialsException ->
                            etEmail.error = "Email inválido"

                        else ->
                            showToast("Error al registrar: ${exception?.message}")
                    }
                }
            }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------
    private fun showLoading(show: Boolean) {
        progressBar.visibility         = if (show) View.VISIBLE else View.GONE
        btnSignInOrRegister.isEnabled  = !show
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}