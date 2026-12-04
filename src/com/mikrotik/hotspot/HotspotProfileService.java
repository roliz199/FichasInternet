package com.mikrotik.hotspot;

import com.mikrotik.connection.RouterOSConnection;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class HotspotProfileService {

    private final RouterOSConnection router;

    public HotspotProfileService(RouterOSConnection router) {
        this.router = router;
    }

    public List<String> consultarPerfiles() throws IOException {

        List<String> perfiles = new ArrayList<>();

        List<List<String>> response = router.sendCommand(
            "/ip/hotspot/user/profile/print"
        );

        for (List<String> sentence : response) {

            if (sentence.contains("!trap")) {
                throw new IOException(
                    "Error al consultar perfiles: " + sentence
                );
            }

            if (sentence.contains("!re")) {

                for (String word : sentence) {

                    if (word.startsWith("=name=")) {

                        String nombre = word.substring(6);

                        perfiles.add(nombre);
                    }
                }
            }
        }

        return perfiles;
    }
}
