package com.example.android1

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import firstapp.FirstAppActivity
import firstapp.imccalculator.ChoferNfcActivity
import firstapp.imccalculator.ImcCalculatorActivity


class MenuActivity : AppCompatActivity() {

    private lateinit var btnSaludoApp: MaterialButton
    private lateinit var btnIMCApp: MaterialButton
    private lateinit var btnChofer: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnSaludoApp = findViewById(R.id.btnSaludoApp)
        btnIMCApp = findViewById(R.id.btnIMCApp)
        btnChofer = findViewById(R.id.btnChofer)

        btnSaludoApp.setOnClickListener {
            startActivity(Intent(this, FirstAppActivity::class.java))
        }

        btnIMCApp.setOnClickListener {
            startActivity(Intent(this, ImcCalculatorActivity::class.java))
        }

        /*btnChofer.setOnClickListener {
            startActivity(Intent(this, ChofereNfc::class.java))
        }*/
        btnChofer.setOnClickListener {
            val intent = Intent(this, ChoferNfcActivity::class.java)
            startActivity(intent)
        }

    }
}
