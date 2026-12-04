package com.mikrotik.hotspot;

import com.mikrotik.connection.RouterOSConnection;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HotspotUserCreateService {

    private final RouterOSConnection router;

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public HotspotUserCreateService(RouterOSConnection router) {
        this.router = router;
    }

    // Obtener fecha y hora directamente del MikroTik
    private String obtenerFechaComentario() throws IOException {

        List<List<String>> response =
                router.sendCommand("/system/clock/print");

        String fecha = null;
        String hora = null;

        for (List<String> sentence : response) {

            if (sentence.contains("!trap") ||
                sentence.contains("!fatal")) {
                throw new IOException(
                        "Error al consultar el reloj: " + sentence
                );
            }

            if (sentence.contains("!re")) {

                for (String word : sentence) {

                    if (word.startsWith("=date=")) {
                        fecha = word.substring(6);
                    }

                    if (word.startsWith("=time=")) {
                        hora = word.substring(6);
                    }
                }
            }
        }

        if (fecha == null || hora == null) {
            throw new IOException(
                    "No se pudo obtener fecha y hora del MikroTik."
            );
        }

        try {

            LocalDate fechaRouter = LocalDate.parse(fecha);
            LocalTime horaRouter = LocalTime.parse(hora);

            return fechaRouter.atTime(horaRouter).format(FORMATO);

        } catch (Exception e) {

            throw new IOException(
                    "Formato de fecha u hora no reconocido: "
                    + fecha + " " + hora,
                    e
            );
        }
    }

    // Crear ficha HotSpot
    public void crearFicha(String pin, String perfil)
            throws IOException {

        String fecha = obtenerFechaComentario();

        String comentario =
                "Mikroticket-dc:" + fecha + "-ot:1";

        List<List<String>> response = router.sendCommand(
                "/ip/hotspot/user/add",
                "=name=" + pin,
                "=password=",
                "=server=hotspot1",
                "=profile=" + perfil,
                "=comment=" + comentario
        );

        boolean terminado = false;

        for (List<String> sentence : response) {

            if (sentence.contains("!trap") ||
                sentence.contains("!fatal")) {

                throw new IOException(
                        "MikroTik rechazó la creación de "
                        + pin + ": " + sentence
                );
            }

            if (sentence.contains("!done")) {
                terminado = true;
            }
        }

        if (!terminado) {
            throw new IOException(
                    "MikroTik no confirmó la creación del PIN " + pin
            );
        }
    }
    public void probarReloj() throws IOException {
        System.out.println("Fecha y hora del MikroTik: "
                + obtenerFechaComentario());
    }
}
