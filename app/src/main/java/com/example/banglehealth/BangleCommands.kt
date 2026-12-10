package com.example.banglehealth

/**
 * Comandos JavaScript que se envían al Bangle.js 2.
 *
 * Qué guarda el reloj (T02): la app Health guarda un registro cada 10 minutos
 * con los pasos de esos 10 min, el pulso medio (bpm) y el movimiento.
 * Lo lee la librería "health" del propio reloj: readDay(fecha, callback)
 * llama al callback con {hr, min, steps, bpm, movement} por cada registro del día.
 *
 * Respuestas: cada línea empieza por una etiqueta para saber qué es.
 *   BAT:87           nivel de batería
 *   REG:{...}        un registro de salud en JSON
 *   FIN:6            fin de la lista (número de registros enviados)
 *   ERR:mensaje      error en el reloj (p. ej. no tiene la app Health)
 */
object BangleCommands {
    // \u0010 al principio = el reloj no repite el comando (sin eco)
    const val BATERIA = "\u0010Bluetooth.println(\"BAT:\"+E.getBattery())\n"

    // Registros de la última hora del día de hoy (no cruza la medianoche)
    const val ULTIMA_HORA = "\u0010(function(){try{" +
        "var d=new Date(),n=0,desde=d.getHours()*60+d.getMinutes()-60;" +
        "require(\"health\").readDay(d,function(r){" +
        "if(r.hr*60+r.min>=desde){n++;Bluetooth.println(\"REG:\"+JSON.stringify(r));}});" +
        "Bluetooth.println(\"FIN:\"+n);" +
        "}catch(e){Bluetooth.println(\"ERR:\"+e);}})()\n"
}
