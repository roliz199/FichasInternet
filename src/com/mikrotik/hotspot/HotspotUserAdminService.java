
package com.mikrotik.hotspot;

import com.mikrotik.connection.RouterOSConnection;
import com.mikrotik.models.FichaDescripcion;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HotspotUserAdminService {

    private final RouterOSConnection router;

    public HotspotUserAdminService(RouterOSConnection router) {
        this.router = router;
    }


    // ==========================================
    // CONSULTAR TODAS LAS FICHAS
    // ==========================================

    public List<FichaDescripcion> consultarFichas() throws IOException {

        if (!router.isConnected()) {
            throw new IOException("No existe conexión con MikroTik.");
        }

        Set<String> usuariosActivos =
                new HashSet<>(consultarUsuariosActivos());

        List<List<String>> response =
                router.sendCommand("/ip/hotspot/user/print");

        List<FichaDescripcion> fichas = new ArrayList<>();

        for (List<String> registro : response) {

            String id = obtenerValor(registro, "=.id=");
            String codigo = obtenerValor(registro, "=name=");
            String perfil = obtenerValor(registro, "=profile=");

            String tiempo = obtenerValor(registro, "=limit-uptime=");
            String comentario = obtenerValor(registro, "=comment=");

            // Obtener precio desde el nombre del perfil
            String precio = extraerPrecio(perfil);

            String estado = usuariosActivos.contains(codigo)
                    ? "En uso"
                    : "Disponible";

            fichas.add(
                    new FichaDescripcion(
                            id,
                            codigo,
                            perfil,
                            estado,
                            tiempo,
                            precio,
                            comentario
                    )
            );
        }

        return fichas;
    }


    // ==========================================
    // EXTRAER PRECIO DEL PERFIL
    // ==========================================

    private String extraerPrecio(String perfil) {

        if (perfil == null || perfil.isBlank()) {
            return "";
        }

        String indicador = "-co:";

        int inicio = perfil.indexOf(indicador);

        if (inicio == -1) {
            return "";
        }

        inicio += indicador.length();

        int fin = perfil.indexOf("-", inicio);

        String precio = fin == -1
                ? perfil.substring(inicio)
                : perfil.substring(inicio, fin);

        return precio.trim();
    }


    // ==========================================
    // CONSULTAR USUARIOS CONECTADOS
    // ==========================================

    private List<String> consultarUsuariosActivos() throws IOException {

        List<List<String>> response =
                router.sendCommand("/ip/hotspot/active/print");

        List<String> usuarios = new ArrayList<>();

        for (List<String> registro : response) {

            String usuario = obtenerValor(registro, "=user=");

            if (!usuario.isEmpty()) {
                usuarios.add(usuario);
            }
        }

        return usuarios;
    }


    // ==========================================
    // OBTENER UNA PROPIEDAD DE UN REGISTRO
    // ==========================================

    private String obtenerValor(List<String> registro, String propiedad) {

        for (String palabra : registro) {

            if (palabra.startsWith(propiedad)) {
                return palabra.substring(propiedad.length());
            }
        }

        return "";
    }


    // ==========================================
    // ELIMINAR FICHA POR ID INTERNO DE MIKROTIK
    // ==========================================

    public void eliminarFicha(String idMikrotik) throws IOException {

        if (!router.isConnected()) {
            throw new IOException("No existe conexión con MikroTik.");
        }

        if (idMikrotik == null || idMikrotik.isBlank()) {
            throw new IOException("El identificador de la ficha no es válido.");
        }

        List<List<String>> response = router.sendCommand(
                "/ip/hotspot/user/remove",
                "=.id=" + idMikrotik
        );

        for (List<String> registro : response) {

            for (String palabra : registro) {

                if (palabra.startsWith("!trap")
                        || palabra.startsWith("!fatal")) {

                    throw new IOException(
                            "Error al eliminar ficha: " + palabra
                    );
                }
            }
        }
    }

}
