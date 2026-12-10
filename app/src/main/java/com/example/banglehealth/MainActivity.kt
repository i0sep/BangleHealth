package com.example.banglehealth

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private var estado by mutableStateOf("Desconectado")
    private var bateria by mutableStateOf("")
    private var mensaje by mutableStateOf("")
    private val registros = mutableStateListOf<HealthRecord>()

    private lateinit var bangle: BangleConnection

    private val permisos = arrayOf(
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.BLUETOOTH_CONNECT
    )

    private val pedirPermisos =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            if (result.values.all { it }) conectar() else estado = "Faltan permisos de Bluetooth"
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bangle = BangleConnection(
            this,
            onStatus = { estado = it },
            onLine = ::procesarLinea
        )
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    PantallaConexion(
                        estado = estado,
                        bateria = bateria,
                        mensaje = mensaje,
                        registros = registros,
                        conectado = estado == "Conectado",
                        onConectar = ::pulsarConectar,
                        onLeer = ::leerUltimaHora
                    )
                }
            }
        }
    }

    private fun pulsarConectar() {
        val faltan = permisos.any { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (faltan) pedirPermisos.launch(permisos) else conectar()
    }

    private fun conectar() {
        bateria = ""
        bangle.connect()
    }

    private fun leerUltimaHora() {
        registros.clear()
        mensaje = "Leyendo datos del reloj…"
        if (!bangle.send(BangleCommands.ULTIMA_HORA)) mensaje = "El reloj no está conectado"
    }

    /** Cada línea que manda el reloj empieza por una etiqueta (ver BangleCommands). */
    private fun procesarLinea(linea: String) {
        when {
            linea.startsWith("BAT:") -> bateria = "Batería: ${linea.removePrefix("BAT:")} %"
            linea.startsWith("REG:") -> runCatching { HealthRecord.fromJson(linea.removePrefix("REG:")) }
                .onSuccess { registros.add(it) }
            linea.startsWith("FIN:") -> mensaje = "Recibidos ${linea.removePrefix("FIN:")} registros de la última hora"
            linea.startsWith("ERR:") -> mensaje = "Error en el reloj: ${linea.removePrefix("ERR:")}"
        }
    }

    override fun onDestroy() {
        bangle.disconnect()
        super.onDestroy()
    }
}

@Composable
fun PantallaConexion(
    estado: String,
    bateria: String,
    mensaje: String,
    registros: List<HealthRecord>,
    conectado: Boolean,
    onConectar: () -> Unit,
    onLeer: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Text("BangleHealth", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text("Estado: $estado", style = MaterialTheme.typography.titleMedium)
        if (bateria.isNotEmpty()) Text(bateria, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onConectar) { Text("Conectar") }
        Button(onClick = onLeer, enabled = conectado) { Text("Leer última hora") }
        Spacer(Modifier.height(16.dp))
        if (mensaje.isNotEmpty()) Text(mensaje)
        if (registros.isNotEmpty()) {
            Text(
                "Pasos en la última hora: ${registros.sumOf { it.steps }}",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            FilaRegistro("Hora", "Pasos", "Pulso", "Movim.")
            HorizontalDivider()
            LazyColumn {
                items(registros) { r ->
                    FilaRegistro(r.time, "${r.steps}", "${r.bpm}", "${r.movement}")
                }
            }
        }
    }
}

@Composable
fun FilaRegistro(hora: String, pasos: String, pulso: String, movimiento: String) {
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(hora); Text(pasos); Text(pulso); Text(movimiento)
    }
}
