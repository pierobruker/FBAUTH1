package com.ucsm.fbauth1

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var mAuth: FirebaseAuth
    private lateinit var tvWelcome: TextView

    private lateinit var tvEmail: TextView
    private lateinit var tvUid: TextView
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        mAuth    = FirebaseAuth.getInstance()
        tvWelcome = findViewById(R.id.tvWelcome)
        tvEmail  = findViewById(R.id.tvEmail)
        tvUid    = findViewById(R.id.tvUid)
        btnLogout = findViewById(R.id.btnLogout)

        // Mostrar datos del usuario autenticado
        val user = mAuth.currentUser
        if (user != null) {
            tvWelcome.text = "¡Bienvenido!"
            tvEmail.text   = "Email: ${user.email}"
            tvUid.text     = "UID: ${user.uid}"
        }

        // Cerrar sesión
        btnLogout.setOnClickListener {
            mAuth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}