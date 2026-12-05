
package com.mikrotik.controller;

import com.mikrotik.connection.RouterOSConnection;
import com.mikrotik.models.Ficha;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import com.mikrotik.services.PinGeneratorService;

import com.mikrotik.hotspot.HotspotUserService;
import com.mikrotik.hotspot.HotspotProfileService;
import com.mikrotik.hotspot.HotspotUserCreateService;

import javafx.application.Platform;

public class PrincipalController {

	@FXML
	private ComboBox<String> cmbPerfil;

	@FXML
	private TextField txtCantidad;

	@FXML
	private Button btnGenerar;

	@FXML
	private Button btnConsulta;

	@FXML
	private TableView<Ficha> tblFichas;

	@FXML
	private TableColumn<Ficha, String> colPin;

	@FXML
	private TableColumn<Ficha, String> colEstado;

	private RouterOSConnection router;

	private final PinGeneratorService pinGenerator = new PinGeneratorService();

	private HotspotUserCreateService fichaCreateService;

	public void setRouter(RouterOSConnection router) {
		this.router = router;
		this.fichaCreateService = new HotspotUserCreateService(router);
		cargarPerfiles();
	}

	@FXML
	public void initialize() {
		txtCantidad.setText("10");
		cmbPerfil.setPromptText("Selecciona un perfil");

		colPin.setCellValueFactory(new PropertyValueFactory<>("pin"));
		colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

		tblFichas.setItems(listaFichas);

	}

	private void cargarPerfiles() {
		try {
			HotspotProfileService servicio = new HotspotProfileService(router);

			List<String> perfiles = servicio.consultarPerfiles();

			cmbPerfil.getItems().setAll(perfiles);

			System.out.println("Perfiles encontrados: " + perfiles);

		} catch (IOException e) {
			System.out.println("Error al cargar perfiles: " + e.getMessage());
		}
	}

	@FXML
	private void generarFichas() {
		try {
			int cantidad = Integer.parseInt(txtCantidad.getText().trim());

			if (cantidad <= 0) {
				System.out.println("La cantidad debe ser mayor que cero.");
				return;
			}

			String perfil = cmbPerfil.getValue();

			if (perfil == null || perfil.isBlank()) {
				System.out.println("Selecciona un perfil HotSpot.");
				return;
			}

			// Consultar usuarios existentes
			HotspotUserService usuarioService = new HotspotUserService(router);

			Set<String> usuariosExistentes = usuarioService.obtenerUsuariosExistentes();

			// Generar PIN sin duplicados
			List<String> pines = pinGenerator.generarPines(cantidad, usuariosExistentes);

			listaFichas.clear();

			for (String pin : pines) {
				listaFichas.add(new Ficha(pin, "Pendiente"));
			}

			// Confirmar creación de fichas
			Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

			confirmacion.setTitle("Confirmar generación");
			confirmacion.setHeaderText("Se crearán fichas en MikroTik");

			confirmacion.setContentText(
					"Cantidad: " + cantidad + "\nPerfil HotSpot: " + perfil + "\n\n¿Deseas crear estas fichas?");

			ButtonType resultado = confirmacion.showAndWait().orElse(ButtonType.CANCEL);

			if (resultado != ButtonType.OK) {
				System.out.println("Creación cancelada por el usuario.");
				return;
			}

			// Crear fichas en MikroTik
			for (int i = 0; i < pines.size(); i++) {
				String pin = pines.get(i);

				try {
					fichaCreateService.crearFicha(pin, perfil);

					listaFichas.set(i, new Ficha(pin, "Creada"));

				} catch (IOException e) {
					listaFichas.set(i, new Ficha(pin, "Error"));
					System.out.println("Error al crear PIN " + pin + ": " + e.getMessage());
				}
			}

			Alert resultadoCreacion = new Alert(Alert.AlertType.INFORMATION);
			resultadoCreacion.setTitle("Proceso terminado");
			resultadoCreacion.setHeaderText("Generación finalizada");
			resultadoCreacion.setContentText("Revisa la columna Estado para conocer el resultado de cada ficha.");
			resultadoCreacion.showAndWait();

		} catch (NumberFormatException e) {
			System.out.println("Ingresa una cantidad válida.");

		} catch (IOException e) {
			System.out.println("Error al consultar usuarios: " + e.getMessage());
		}
	}

	private ObservableList<Ficha> listaFichas = FXCollections.observableArrayList();

	@FXML
	private void abrirAdministracionFichas() {

		try {

			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Fichas.fxml"));

			Parent root = loader.load();

			FichasController controller = loader.getController();

			controller.setRouter(router);

			Stage ventanaFichas = new Stage();

			ventanaFichas.setTitle("Administración de fichas");
			ventanaFichas.setScene(new Scene(root));
			ventanaFichas.setResizable(false);

			// Obtener la ventana principal
			Stage ventanaPrincipal = (Stage) btnGenerar.getScene().getWindow();

			// Pasar la ventana principal al controlador de Fichas
			controller.setVentanaPrincipal(ventanaPrincipal);

			// Mostrar administración
			ventanaFichas.show();

			// Ocultar principal sin destruirla
			ventanaPrincipal.hide();

		} catch (IOException e) {

			e.printStackTrace();

			Alert alerta = new Alert(Alert.AlertType.ERROR);
			alerta.setTitle("Error");
			alerta.setHeaderText("No se pudo abrir la administración de fichas");
			alerta.setContentText(e.getMessage());
			alerta.showAndWait();
		}
	}

	@FXML
	private void salir() {
		try {
			if (router != null && router.isConnected()) {
				router.disconnect();
			}
		} finally {
			Platform.exit();
			System.exit(0);
		}
	}
}
