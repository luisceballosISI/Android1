package firstapp.imccalculator

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.example.android1.R
import com.example.android1.AdminActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class ImcCalculatorActivity : AppCompatActivity() {

    private lateinit var etUsuario: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnAdmin: MaterialButton
    private lateinit var inputLayoutUsuario: TextInputLayout
    private lateinit var inputLayoutPassword: TextInputLayout

    private lateinit var dbHelper: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_imc_calculator)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.backgroundView)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        inputLayoutUsuario = findViewById(R.id.inputLayoutUsuario)
        inputLayoutPassword = findViewById(R.id.inputLayoutPassword)
        etUsuario = findViewById(R.id.etUsuario)
        etPassword = findViewById(R.id.etPassword)
        btnAdmin = findViewById(R.id.btnAdmin)

        dbHelper = DBHelper(this)

        // Quita los  errores cuando se escribe
        etUsuario.doOnTextChanged { _, _, _, _ -> inputLayoutUsuario.error = null }
        etPassword.doOnTextChanged { _, _, _, _ -> inputLayoutPassword.error = null }

        btnAdmin.setOnClickListener {
            val usuario = etUsuario.text.toString()       // para usuario
            val password = etPassword.text.toString()     // mantener exactamente lo ingresado del texto

            if (usuario.isEmpty()) {
                inputLayoutUsuario.error = "Ingresa usuario"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                inputLayoutPassword.error = "Ingresa contraseña"
                return@setOnClickListener
            }

            val existe = dbHelper.validarUsuario(usuario, password)
            if (existe) {
                // Usuario y contraseña   del AdminActivity
                val intent = Intent(this, AdminActivity::class.java)
                startActivity(intent)
            } else {
                // contraseña y user
                // si no esta bien no deja avanzae
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
