package com.mikrotik.hotspot;

import com.mikrotik.connection.RouterOSConnection;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class HotspotUserService {

    private final RouterOSConnection router;

    public HotspotUserService(RouterOSConnection router) {
        this.router = router;
    }

    public List<String> consultarUsuarios() throws IOException {

        Set<String> usuarios = new LinkedHashSet<>();

        List<List<String>> response = router.sendCommand(
            "/ip/hotspot/user/print"
        );

        for (List<String> sentence : response) {

            if (sentence.contains("!trap")) {
                throw new IOException(
                    "Error al consultar usuarios: " + sentence
                );
            }

            if (sentence.contains("!re")) {

                for (String word : sentence) {

                    if (word.startsWith("=name=")) {

                        String nombre = word.substring(6);

                        usuarios.add(nombre);
                    }
                }
            }
        }

        return new ArrayList<>(usuarios);
    }

    public Set<String> obtenerUsuariosExistentes() throws IOException {

        return new LinkedHashSet<>(consultarUsuarios());
    }
    public boolean existeUsuario(String nombre) throws IOException {

        return obtenerUsuariosExistentes().contains(nombre);
    }
}
