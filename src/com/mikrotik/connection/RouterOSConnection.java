
package com.mikrotik.connection;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class RouterOSConnection {

    private Socket socket;
    private InputStream input;
    private OutputStream output;

    // CONEXIÓN
    public boolean connect(String host, int port,
                           String username, String password) {

        try {
            socket = new Socket(host, port);
            socket.setSoTimeout(10000);

            input = socket.getInputStream();
            output = socket.getOutputStream();

            sendSentence(
                "/login",
                "=name=" + username,
                "=password=" + password
            );

            List<List<String>> response = readResponse();

            for (List<String> sentence : response) {

                if (sentence.contains("!done")) {
                    System.out.println("Conexión y autenticación exitosas.");
                    return true;
                }

                if (sentence.contains("!trap")) {
                    System.out.println("Error de autenticación: "
                            + sentence);
                    disconnect();
                    return false;
                }
            }

            disconnect();
            return false;

        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
            disconnect();
            return false;
        }
    }

    // ENVIAR COMANDO
    public List<List<String>> sendCommand(String... words)
            throws IOException {

        sendSentence(words);

        return readResponse();
    }

    // ENVIAR SENTENCIA AL MIKROTIK
    private void sendSentence(String... words) throws IOException {

        for (String word : words) {

            byte[] data = word.getBytes(StandardCharsets.UTF_8);

            writeLength(data.length);

            output.write(data);
        }

        // Final de sentencia
        output.write(0);
        output.flush();
    }

    // RECIBIR RESPUESTA COMPLETA
    private List<List<String>> readResponse() throws IOException {

        List<List<String>> response = new ArrayList<>();

        while (true) {

            List<String> sentence = readSentence();

            if (sentence.isEmpty()) {
                continue;
            }

            response.add(sentence);

            // !done indica que terminó la respuesta
            if (sentence.contains("!done")) {
                break;
            }

            // !fatal indica un error fatal
            if (sentence.contains("!fatal")) {
                break;
            }
        }

        return response;
    }

    // LEER UNA SENTENCIA
    private List<String> readSentence() throws IOException {

        List<String> words = new ArrayList<>();

        while (true) {

            int length = readLength();

            if (length == 0) {
                break;
            }

            byte[] data = new byte[length];

            int totalLeido = 0;

            while (totalLeido < length) {

                int leidos = input.read(
                    data,
                    totalLeido,
                    length - totalLeido
                );

                if (leidos == -1) {
                    throw new EOFException(
                        "Conexión cerrada por MikroTik."
                    );
                }

                totalLeido += leidos;
            }

            words.add(
                new String(data, StandardCharsets.UTF_8)
            );
        }

        return words;
    }

    // ESCRIBIR LONGITUD DE PALABRA
    private void writeLength(int length) throws IOException {

        if (length < 0x80) {

            output.write(length);

        } else if (length < 0x4000) {

            output.write((length >> 8) | 0x80);
            output.write(length);

        } else if (length < 0x200000) {

            output.write((length >> 16) | 0xC0);
            output.write(length >> 8);
            output.write(length);

        } else if (length < 0x10000000) {

            output.write((length >> 24) | 0xE0);
            output.write(length >> 16);
            output.write(length >> 8);
            output.write(length);

        } else {

            output.write(0xF0);
            output.write(length >> 24);
            output.write(length >> 16);
            output.write(length >> 8);
            output.write(length);
        }
    }

    // LEER LONGITUD DE PALABRA
    private int readLength() throws IOException {

        int c = input.read();

        if (c == -1) {
            throw new EOFException("Conexión cerrada por MikroTik.");
        }

        if ((c & 0x80) == 0) {
            return c;
        }

        if ((c & 0xC0) == 0x80) {
            return ((c & 0x3F) << 8) | readByte();
        }

        if ((c & 0xE0) == 0xC0) {
            return ((c & 0x1F) << 16)
                    | (readByte() << 8)
                    | readByte();
        }

        if ((c & 0xF0) == 0xE0) {
            return ((c & 0x0F) << 24)
                    | (readByte() << 16)
                    | (readByte() << 8)
                    | readByte();
        }

        if (c == 0xF0) {
            return (readByte() << 24)
                    | (readByte() << 16)
                    | (readByte() << 8)
                    | readByte();
        }

        throw new IOException("Longitud de palabra inválida.");
    }

    private int readByte() throws IOException {

        int value = input.read();

        if (value == -1) {
            throw new EOFException("Respuesta incompleta.");
        }

        return value;
    }

    // CERRAR CONEXIÓN
    public void disconnect() {

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

        } catch (IOException e) {
            System.out.println(
                "Error al cerrar conexión: " + e.getMessage()
            );
        }
    }

    // ESTADO DE CONEXIÓN
    public boolean isConnected() {

        return socket != null
                && socket.isConnected()
                && !socket.isClosed();
    }
}
