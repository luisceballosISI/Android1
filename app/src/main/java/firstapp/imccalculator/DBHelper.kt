package firstapp.imccalculator

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Base64
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.*
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "UsuariosDB"
        private const val DATABASE_VERSION = 3

        // tabal usuarios
        private const val TABLE_NAME = "usuarios"
        private const val COLUMN_ID = "id"
        private const val COLUMN_USUARIO = "usuario"
        private const val COLUMN_PASSWORD_HASH = "password_hash"
        private const val COLUMN_SALT = "salt"

        // seguridad PBKDF2
        private const val PBKDF2_ITERATIONS = 10000
        private const val PBKDF2_KEY_LENGTH = 256
        private const val SALT_LENGTH = 16

        // tabla chofer
        private const val TABLE_CHOFERES = "choferes"
        private const val COL_C_ID = "id"
        private const val COL_C_NOMBRE = "nombre"
        private const val COL_C_TELEFONO = "telefono"
        private const val COL_C_FECHA = "fecha_registro"
        private const val COL_C_LAT = "ultima_latitud"
        private const val COL_C_LON = "ultima_longitud"
        private const val COL_C_ENVIO = "ultimo_envio"
    }

    override fun onCreate(db: SQLiteDatabase?) {

        // tabla usuarios
        val createTableUsuarios = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USUARIO TEXT UNIQUE,
                $COLUMN_PASSWORD_HASH TEXT,
                $COLUMN_SALT TEXT
            )
        """.trimIndent()

        // tabla choferes
        val createChoferesTable = """
            CREATE TABLE $TABLE_CHOFERES(
                $COL_C_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_C_NOMBRE TEXT,
                $COL_C_TELEFONO TEXT,
                $COL_C_FECHA TEXT,
                $COL_C_LAT REAL,
                $COL_C_LON REAL,
                $COL_C_ENVIO TEXT
            )
        """

        db?.execSQL(createTableUsuarios)
        db?.execSQL(createChoferesTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {

        // para checar la app si la borro
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_CHOFERES")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")

        onCreate(db)
    }

    //  Seguridad PBKDF2

    private fun generateSalt(): ByteArray {
        val sr = SecureRandom()
        val salt = ByteArray(SALT_LENGTH)
        sr.nextBytes(salt)
        return salt
    }

    private fun hashPassword(password: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password, salt, PBKDF2_ITERATIONS, PBKDF2_KEY_LENGTH)
        val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return skf.generateSecret(spec).encoded
    }

    private fun toBase64(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.NO_WRAP)

    private fun fromBase64(str: String): ByteArray =
        Base64.decode(str, Base64.NO_WRAP)


    // usuarios

    fun insertarUsuario(usuario: String, password: String): Boolean {
        val db = writableDatabase
        try {
            val salt = generateSalt()
            val hash = hashPassword(password.toCharArray(), salt)

            val values = ContentValues().apply {
                put(COLUMN_USUARIO, usuario)
                put(COLUMN_PASSWORD_HASH, toBase64(hash))
                put(COLUMN_SALT, toBase64(salt))
            }

            val result = db.insert(TABLE_NAME, null, values)
            return result != -1L
        } finally {
            db.close()
        }
    }

    fun validarUsuario(usuario: String, password: String): Boolean {
        val db = readableDatabase
        var cursor: Cursor? = null

        try {
            cursor = db.rawQuery(
                "SELECT $COLUMN_PASSWORD_HASH, $COLUMN_SALT FROM $TABLE_NAME WHERE $COLUMN_USUARIO = ?",
                arrayOf(usuario)
            )

            if (!cursor.moveToFirst()) return false

            val storedHash = fromBase64(cursor.getString(0))
            val storedSalt = fromBase64(cursor.getString(1))

            val candidateHash = hashPassword(password.toCharArray(), storedSalt)

            return storedHash.contentEquals(candidateHash)
        } finally {
            cursor?.close()
            db.close()
        }
    }

    // tb chofer

    fun insertarChofer(nombre: String, telefono: String): Boolean {
        val db = writableDatabase
        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        val values = ContentValues().apply {
            put(COL_C_NOMBRE, nombre)
            put(COL_C_TELEFONO, telefono)
            put(COL_C_FECHA, fecha)
        }

        val result = db.insert(TABLE_CHOFERES, null, values)
        db.close()
        return result != -1L
    }

    fun actualizarUbicacion(nombre: String, lat: Double, lon: Double) {
        val db = writableDatabase
        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        val values = ContentValues().apply {
            put(COL_C_LAT, lat)
            put(COL_C_LON, lon)
            put(COL_C_ENVIO, fecha)
        }

        db.update(TABLE_CHOFERES, values, "$COL_C_NOMBRE = ?", arrayOf(nombre))
        db.close()
    }

    fun obtenerChoferes(): MutableList<String> {
        val lista = mutableListOf<String>()
        val db = readableDatabase

        val cursor = db.rawQuery("SELECT * FROM $TABLE_CHOFERES", null)

        if (cursor.moveToFirst()) {
            do {
                val nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_C_NOMBRE))
                val telefono = cursor.getString(cursor.getColumnIndexOrThrow(COL_C_TELEFONO))
                val lat = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_C_LAT))
                val lon = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_C_LON))

                lista.add("Chofer: $nombre\nTel: $telefono\nÚltima ubicación: $lat , $lon\n")
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return lista
    }

}
