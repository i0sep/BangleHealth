package com.example.banglehealth

import org.json.JSONObject

/** Un registro de 10 minutos de la app Health del reloj. */
data class HealthRecord(
    val hour: Int,
    val minute: Int,
    val steps: Int,
    val bpm: Int,
    val movement: Int
) {
    val time: String get() = "%02d:%02d".format(hour, minute)

    companion object {
        /** Convierte el JSON que manda el reloj, p. ej. {"hr":10,"min":20,"steps":120,"bpm":72,"movement":40} */
        fun fromJson(json: String): HealthRecord {
            val o = JSONObject(json)
            return HealthRecord(
                hour = o.getInt("hr"),
                minute = o.getInt("min"),
                steps = o.optInt("steps"),
                bpm = o.optInt("bpm"),
                movement = o.optInt("movement")
            )
        }
    }
}
