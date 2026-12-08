package com.example.android1

import android.app.PendingIntent
import android.content.Intent
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File

class AdminActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var btnRegistrar: MaterialButton
    private lateinit var btnEliminar: MaterialButton
    private lateinit var btnInicio: MaterialButton
    private lateinit var btnExportarBD: MaterialButton
    private lateinit var lista: ListView

    private var trabajadores = ArrayList<String>()
    private lateinit var adapter: ArrayAdapter<String>

    // NFC
    private var nfcAdapter: NfcAdapter? = null
    private var nombreAEscribir: String = ""
    private var ultimoTagDetectado: Tag? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        //  vistas
        etNombre = findViewById(R.id.etUsuarioAdmin)
        btnRegistrar = findViewById(R.id.btnRegistrarTrabajador)
        btnEliminar = findViewById(R.id.btnEliminarTrabajador)
        btnInicio = findViewById(R.id.btnInicio)
        //desactivado po la bd
       // btnExportarBD = findViewById(R.id.btnExportarBD)
        lista = findViewById(R.id.lvTrabajadores)


        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, trabajadores)
        lista.adapter = adapter

        // NFC
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (nfcAdapter == null) {
            Toast.makeText(this, "Este dispositivo no tiene NFC", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // registra chofer
        btnRegistrar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()

            if (nombre.isEmpty()) {
                Toast.makeText(this, "Ingresa un nombre", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            trabajadores.add(nombre)
            adapter.notifyDataSetChanged()

            nombreAEscribir = nombre

            Toast.makeText(
                this,
                "Acerca una tarjeta NFC para guardar el nombre",
                Toast.LENGTH_LONG
            ).show()
        }

        // Borra NFC
        btnEliminar.setOnClickListener {
            if (ultimoTagDetectado != null) {
                borrarNFC(ultimoTagDetectado!!)
            } else {
                Toast.makeText(
                    this,
                    "Acerca una tarjeta NFC antes de borrar",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // menu
        btnInicio.setOnClickListener {
            val intent = Intent(this, MenuActivity::class.java)
            startActivity(intent)
            finish()
        }

        // exportar bd lo desactive
        /*btnExportarBD.setOnClickListener {
            exportarBD()
        }*/
    }


    // NFC
    override fun onResume() {
        super.onResume()

        val intent = Intent(this, javaClass).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_MUTABLE
        )

        val filters = arrayOf(android.content.IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED))
        nfcAdapter?.enableForegroundDispatch(this, pendingIntent, filters, null)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        if (intent.action == NfcAdapter.ACTION_TAG_DISCOVERED) {

            val tag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)
            ultimoTagDetectado = tag

            if (tag != null) {

                if (nombreAEscribir.isNotEmpty()) {
                    escribirEnNFC(tag, nombreAEscribir)
                } else {
                    leerNFC(intent)
                }
            }
        }

    }

    // escribe el nfc
    private fun escribirEnNFC(tag: Tag, texto: String) {
        try {

            val record = NdefRecord.createTextRecord(null, texto)
            val message = NdefMessage(arrayOf(record))

            val ndef = android.nfc.tech.Ndef.get(tag)
            ndef.connect()
            ndef.writeNdefMessage(message)
            ndef.close()

            Toast.makeText(this, "Nombre guardado en la tarjeta NFC", Toast.LENGTH_LONG).show()

            nombreAEscribir = ""  // limpia la  escritura

        } catch (e: Exception) {
            Toast.makeText(this, "Error al escribir NFC", Toast.LENGTH_SHORT).show()
        }
    }


    // borra nfc
    private fun borrarNFC(tag: Tag) {
        try {
            val emptyRecord = NdefRecord(NdefRecord.TNF_EMPTY, ByteArray(0), ByteArray(0), ByteArray(0))
            val emptyMessage = NdefMessage(arrayOf(emptyRecord))

            val ndef = android.nfc.tech.Ndef.get(tag)
            ndef.connect()
            ndef.writeNdefMessage(emptyMessage)
            ndef.close()

            Toast.makeText(this, "Tarjeta NFC limpiada", Toast.LENGTH_LONG).show()

        } catch (e: Exception) {
            Toast.makeText(this, "Error al borrar NFC", Toast.LENGTH_SHORT).show()
        }
    }


    // lee la tarjeta

    private fun leerNFC(intent: Intent) {
        try {
            val rawMsgs = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)
            if (rawMsgs != null) {
                val msg = rawMsgs[0] as NdefMessage
                val record = msg.records[0]

                val textoLeido = String(record.payload, Charsets.UTF_8)

                Toast.makeText(this, "Tarjeta contiene: $textoLeido", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error al leer NFC", Toast.LENGTH_SHORT).show()
        }
    }

    // bd exportadar
    /*private fun exportarBD() {
        try {
            val origen = File("/data/data/com.example.android1/databases/choferes.db")
            val destino = File("/sdcard/choferes.db")

            if (origen.exists()) {
                origen.copyTo(destino, overwrite = true)
                Toast.makeText(this, "BD exportada a /sdcard/choferes.db", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "La base de datos no existe todavía.", Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            Toast.makeText(this, "Error al exportar: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }*/

}