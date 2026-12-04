package com.mikrotik.controller;

import javafx.fxml.FXML;

import com.mikrotik.connection.RouterOSConnection;

import javafx.event.ActionEvent;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class LoginController {
	
    @FXML
    private TextField txtHost;

    @FXML
    private TextField txtPuerto;

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Button btnConectar;

    @FXML
    private Label lblEstado;
    
    private RouterOSConnection router;

    @FXML
    public void initialize() {
        router = new RouterOSConnection();
        lblEstado.setText("Desconectado");
        
        cargarDatosGuardados();
    }
    
    @FXML
    private void conectar(ActionEvent event) {
        try {
            String host = txtHost.getText().trim();
            int puerto = Integer.parseInt(txtPuerto.getText().trim());
            String usuario = txtUsuario.getText().trim();
            String password = txtPassword.getText();

            guardarDatos();
            
            lblEstado.setText("Conectando...");

            boolean conectado = router.connect(
                    host, puerto, usuario, password
            );

            if (conectado) {
                lblEstado.setText("Conexión exitosa");
                System.out.println("Conectado al MikroTik");

                try {
                    FXMLLoader loader = new FXMLLoader(
							getClass().getResource("/fxml/Principal.fxml")
                    );

                    Parent root = loader.load();
                    PrincipalController controller = loader.getController();
                    controller.setRouter(router);
                    
                    Stage stage = (Stage) btnConectar.getScene().getWindow();

                    stage.setScene(new Scene(root));
                    stage.setTitle("MikroTik HotSpot Manager");
                    stage.setMaximized(false);
                    stage.show();

                } catch (Exception e) {
                    e.printStackTrace();
                    lblEstado.setText("Error al abrir la ventana principal");
                }
            } else {
                lblEstado.setText("No fue posible conectar");
            }

        } catch (NumberFormatException e) {
            lblEstado.setText("Puerto inválido");

        } catch (Exception e) {
            lblEstado.setText("Error de conexión");
            System.out.println(e.getMessage());
        }
    }   
    private void cargarDatosGuardados() {
        Path archivo = Paths.get("data", "config.properties");

        if (Files.exists(archivo)) {
            Properties propiedades = new Properties();

            try (InputStream entrada = Files.newInputStream(archivo)) {
                propiedades.load(entrada);

                txtHost.setText(propiedades.getProperty("host", "192.168.0.2"));
                txtPuerto.setText(propiedades.getProperty("puerto", "8728"));
                txtUsuario.setText(propiedades.getProperty("usuario", "admin"));

            } catch (IOException e) {
                System.out.println("Error al cargar configuración: " + e.getMessage());
            }
        } else {
            txtPuerto.setText("8728");
        }
    }
    private void guardarDatos() {
        Path archivo = Paths.get("data", "config.properties");
        Properties propiedades = new Properties();

        propiedades.setProperty("host", txtHost.getText().trim());
        propiedades.setProperty("puerto", txtPuerto.getText().trim());
        propiedades.setProperty("usuario", txtUsuario.getText().trim());

        try {
            Files.createDirectories(archivo.getParent());

            try (OutputStream salida = Files.newOutputStream(archivo)) {
                propiedades.store(salida, "Configuracion MikroTik");
            }

        } catch (IOException e) {
            System.out.println("Error al guardar configuración: " + e.getMessage());
        }
    }
}