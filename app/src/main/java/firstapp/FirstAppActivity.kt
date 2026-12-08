package firstapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.android1.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import firstapp.imccalculator.DBHelper
import firstapp.imccalculator.ImcCalculatorActivity

class FirstAppActivity : AppCompatActivity() {

    private lateinit var etName: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnStart: MaterialButton
    private lateinit var dbHelper: DBHelper
    private lateinit var inputLayoutPassword: TextInputLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_first_app)

        // incia vistas
        etName = findViewById(R.id.etName)
        etPassword = findViewById(R.id.etPassword)
        btnStart = findViewById(R.id.btnStart)
        inputLayoutPassword = findViewById(R.id.inputLayoutPassword)
        dbHelper = DBHelper(this)

        // btn continuar
        btnStart.setOnClickListener {
            val usuario = etName.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // Validaciones
            val letras = password.count { it.isLetter() }       // Cuenta letras
            val tieneDosLetras = letras >= 2                   //  2 letras minima
            val tieneCaracterEspecial = password.any { !it.isLetterOrDigit() } // caracter especial

            // Limpia errores
            inputLayoutPassword.error = null

            when {
                usuario.isEmpty() || password.isEmpty() -> {
                    Toast.makeText(this, "Por favor ingresa usuario y contraseña", Toast.LENGTH_SHORT).show()
                }
                !tieneDosLetras -> {
                    inputLayoutPassword.error = "La contraseña debe tener al menos 2 letras"
                }
                !tieneCaracterEspecial -> {
                    inputLayoutPassword.error = "Debe contener al menos un caracter especial"
                }
                else -> {
                    // Guarda en la base de datos
                    val resultado = dbHelper.insertarUsuario(usuario, password)
                    if (resultado) {
                        Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show()

                        //  siguiente pantalla
                        val intent = Intent(this, ImcCalculatorActivity::class.java)
                        intent.putExtra("Extra_name", usuario)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "Error al registrar usuario", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}