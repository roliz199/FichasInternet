package com.mikrotik.services;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PinGeneratorService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final int DIGITOS = 7;

    public List<String> generarPines(
            int cantidad,
            Set<String> usuariosExistentes) {

        List<String> pines = new ArrayList<>();

        Set<String> utilizados = new java.util.HashSet<>(
                usuariosExistentes
        );

        int intentos = 0;
        int maxIntentos = cantidad * 100;

        while (pines.size() < cantidad && intentos < maxIntentos) {

            StringBuilder pin = new StringBuilder();

            for (int i = 0; i < DIGITOS; i++) {
                pin.append(RANDOM.nextInt(10));
            }

            String nuevoPin = pin.toString();

            if (utilizados.add(nuevoPin)) {
                pines.add(nuevoPin);
            }

            intentos++;
        }

        if (pines.size() < cantidad) {
            throw new IllegalStateException(
                    "No fue posible generar todos los PIN solicitados."
            );
        }

        return pines;
    }
}
