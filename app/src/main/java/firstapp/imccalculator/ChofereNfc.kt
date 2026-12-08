package firstapp.imccalculator

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.android1.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class ChoferNfcActivity : AppCompatActivity() {

    private var nfcAdapter: NfcAdapter? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var tvStatus: TextView

    private val numeroWhatsApp = "5647526367" // numero cel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.chofer)

        tvStatus = findViewById(R.id.tvStatus)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        if (nfcAdapter == null) {
            Toast.makeText(this, "El teléfono no soporta NFC", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        if (!nfcAdapter!!.isEnabled) {
            Toast.makeText(this, "Activa el NFC para continuar", Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()

        val intent = Intent(this, javaClass).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_MUTABLE
        )

        nfcAdapter?.enableForegroundDispatch(this, pendingIntent, null, null)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        val rawMsgs = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)

        if (rawMsgs != null) {

            val ndefMsg = rawMsgs[0] as NdefMessage
            val record = ndefMsg.records[0]
            val nombre = String(record.payload)

            tvStatus.text = "Chofer detectado: $nombre\nObteniendo ubicación..."

            obtenerUbicacion(nombre)

        } else {
            Toast.makeText(this, "Etiqueta NFC detectada pero vacía", Toast.LENGTH_LONG).show()
        }
    }

    private fun obtenerUbicacion(nombre: String) {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                100
            )
            return
        }

        fusedLocationClient.getCurrentLocation(
            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
            null
        )
            .addOnSuccessListener { location: Location? ->

                if (location != null) {

                    val lat = location.latitude
                    val lon = location.longitude

                    tvStatus.text =
                        "Chofer: $nombre\n\n" +
                                "📌 Ubicación obtenida:\n" +
                                "Latitud: $lat\nLongitud: $lon\n\n" +
                                "Enviando WhatsApp..."

                    enviarWhatsApp(nombre, lat, lon)

                } else {
                    tvStatus.text = "No se pudo obtener la ubicación."
                }
            }
    }

    private fun enviarWhatsApp(nombre: String, lat: Double, lon: Double) {

        val mensaje = """
            🚨 *Ubicación del Chofer*
            
            👤 Chofer: $nombre
            
            📍 Coordenadas:
            Latitud: $lat
            Longitud: $lon
            
            🌐 Google Maps:
            https://www.google.com/maps/search/?api=1&query=$lat,$lon
        """.trimIndent()

        val url = "https://wa.me/$numeroWhatsApp?text=${Uri.encode(mensaje)}"

        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = Uri.parse(url)
        startActivity(intent)
    }

}
