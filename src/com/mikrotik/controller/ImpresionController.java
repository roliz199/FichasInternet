
package com.mikrotik.controller;

import com.mikrotik.models.FichaDescripcion;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;

import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import javafx.stage.FileChooser;
import javafx.stage.Stage;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import javafx.scene.control.Alert;

public class ImpresionController {

	// ==========================================
	// COMPONENTES FXML
	// ==========================================

	@FXML
	private Label lblTotalFichas;

	@FXML
	private FlowPane contenedorVistaPrevia;

	@FXML
	private CheckBox chkMostrarCodigo;

	@FXML
	private CheckBox chkMostrarPerfil;

	@FXML
	private CheckBox chkMostrarPrecio;

	@FXML
	private TextField txtTitulo;

	@FXML
	private TextField txtPie;

	@FXML
	private ComboBox<String> cmbFichasPorFila;

	@FXML
	private ComboBox<String> cmbPapel;

	@FXML
	private ComboBox<String> cmbOrientacion;

	private Stage ventanaFichas;

	@FXML
	private Button btnCancelar;

	// ==========================================
	// DATOS RECIBIDOS
	// ==========================================

	private List<FichaDescripcion> fichasSeleccionadas = new ArrayList<>();

	// ==========================================
	// RECIBIR FICHAS SELECCIONADAS
	// ==========================================

	public void setFichasSeleccionadas(List<FichaDescripcion> fichas) {

		this.fichasSeleccionadas = new ArrayList<>(fichas);

		actualizarInformacion();
		generarVistaPrevia();
	}

	// ==========================================
	// INICIALIZACIÓN
	// ==========================================

	@FXML
	public void initialize() {

		actualizarInformacion();

		if (chkMostrarCodigo != null)
			chkMostrarCodigo.setSelected(true);
		if (chkMostrarPerfil != null)
			chkMostrarPerfil.setSelected(true);
		if (chkMostrarPrecio != null)
			chkMostrarPrecio.setSelected(true);

		// Configurar fichas por fila
		if (cmbFichasPorFila != null) {

			cmbFichasPorFila.getItems().addAll("1", "2", "3", "4", "5");

			cmbFichasPorFila.setValue("2");

			cmbFichasPorFila.setOnAction(event -> generarVistaPrevia());
		}

		if (cmbPapel != null) {
			if (cmbPapel.getItems().isEmpty()) {
				cmbPapel.getItems().addAll("A4", "Carta");
			}
			if (cmbPapel.getValue() == null) {
				cmbPapel.setValue("A4");
			}
		}

		if (cmbOrientacion != null) {
			if (cmbOrientacion.getItems().isEmpty()) {
				cmbOrientacion.getItems().addAll("Vertical", "Horizontal");
			}
			if (cmbOrientacion.getValue() == null) {
				cmbOrientacion.setValue("Vertical");
			}
		}

	}

	// ==========================================
	// ACTUALIZAR INFORMACIÓN
	// ==========================================

	private void actualizarInformacion() {

		if (lblTotalFichas != null) {

			lblTotalFichas.setText("Fichas seleccionadas: " + fichasSeleccionadas.size());
		}
	}

	// ==========================================
	// GENERAR VISTA PREVIA
	// ==========================================

	private void generarVistaPrevia() {

		if (contenedorVistaPrevia == null) {
			return;
		}

		contenedorVistaPrevia.getChildren().clear();

		for (FichaDescripcion ficha : fichasSeleccionadas) {

			VBox tarjeta = new VBox(8);

			// Obtener cantidad de fichas por fila
			int cantidad = 2;

			if (cmbFichasPorFila != null && cmbFichasPorFila.getValue() != null) {

				cantidad = Integer.parseInt(cmbFichasPorFila.getValue());
			}

			// Ajustar ancho de las tarjetas
			double anchoTarjeta;

			switch (cantidad) {

			case 1:
				anchoTarjeta = 500;
				break;

			case 2:
				anchoTarjeta = 240;
				break;

			case 3:
				anchoTarjeta = 155;
				break;

			case 4:
				anchoTarjeta = 135;
				break;

			case 5:
				anchoTarjeta = 110;
				break;

			default:
				anchoTarjeta = 240;
				break;
			}

			tarjeta.setPrefWidth(anchoTarjeta);
			tarjeta.setMinWidth(anchoTarjeta);
			tarjeta.setMaxWidth(anchoTarjeta);

			tarjeta.setStyle("-fx-background-color: white;" + "-fx-border-color: #D5DCE5;" + "-fx-border-radius: 8;"
					+ "-fx-background-radius: 8;" + "-fx-padding: 15;");

			// TÍTULO
			if (txtTitulo != null && !txtTitulo.getText().trim().isEmpty()) {

				Label titulo = new Label(txtTitulo.getText());

				titulo.setStyle("-fx-font-size: 13px;" + "-fx-font-weight: bold;");

				titulo.setWrapText(true);
				tarjeta.getChildren().add(titulo);
			}

			// CÓDIGO
			if (chkMostrarCodigo != null && chkMostrarCodigo.isSelected()) {

				Label codigo = new Label(ficha.getCodigo());

				codigo.setStyle("-fx-font-size: 20px;" + "-fx-font-weight: bold;" + "-fx-text-fill: #2563EB;");

				tarjeta.getChildren().add(codigo);
			}

			// PERFIL
			if (chkMostrarPerfil != null && chkMostrarPerfil.isSelected()) {

				agregarDato(tarjeta, "Plan: ", obtenerNombrePerfil(ficha.getPerfil()));
			}

			// ==========================================
			// PRECIO
			// ==========================================

			if (chkMostrarPrecio != null && chkMostrarPrecio.isSelected()) {

				String precio = ficha.getPrecio();

				if (precio != null && !precio.trim().isEmpty()) {

					try {

						java.math.BigDecimal importe = new java.math.BigDecimal(precio);

						java.text.NumberFormat formato = java.text.NumberFormat
								.getCurrencyInstance(new java.util.Locale("es", "MX"));

						Label lblPrecio = new Label("Precio: " + formato.format(importe));

						lblPrecio.setStyle(
								"-fx-font-size: 15px;" + "-fx-font-weight: bold;" + "-fx-text-fill: #16A34A;");

						tarjeta.getChildren().add(lblPrecio);

					} catch (NumberFormatException ex) {

						System.out.println("Precio no válido para la ficha: " + ficha.getCodigo());
					}
				}
			}

			// PIE DE FICHA
			if (txtPie != null && !txtPie.getText().trim().isEmpty()) {

				Label pie = new Label(txtPie.getText());

				pie.setStyle("-fx-font-size: 10px;" + "-fx-text-fill: #64748B;");

				pie.setWrapText(true);
				tarjeta.getChildren().add(pie);
			}

			contenedorVistaPrevia.getChildren().add(tarjeta);
		}
	}

	// ==========================================
	// AGREGAR DATO A LA FICHA
	// ==========================================

	private void agregarDato(VBox tarjeta, String titulo, String valor) {

		if (valor == null || valor.trim().isEmpty()) {
			return;
		}

		Label dato = new Label(titulo + valor);

		dato.setStyle("-fx-font-size: 11px;" + "-fx-text-fill: #334155;");

		dato.setWrapText(true);

		tarjeta.getChildren().add(dato);
	}

	// ==========================================
	// OBTENER NOMBRE CORTO DEL PERFIL
	// ==========================================

	private String obtenerNombrePerfil(String perfil) {

		if (perfil == null || perfil.isBlank()) {
			return "";
		}

		// Quitar prefijo
		String nombre = perfil.replaceFirst("^profile_", "");

		// Quitar toda la configuración posterior
		int fin = nombre.indexOf("-se:");

		if (fin != -1) {
			nombre = nombre.substring(0, fin);
		}

		// Formatear nombres
		switch (nombre) {

		case "1Dia":
			return "1 Día";

		case "1Hora":
			return "1 Hora";

		case "3Horas":
			return "3 Horas";

		case "6Horas":
			return "6 Horas";

		case "Mes":
			return "Mes";

		case "Semana":
			return "Semana";

		default:
			return nombre;
		}
	}
	// ==========================================
	// ACTUALIZAR VISTA PREVIA
	// ==========================================

	@FXML
	private void onActualizarVista() {

		actualizarInformacion();
		generarVistaPrevia();

		System.out.println("Vista previa actualizada.");
	}

	// ==========================================
	// CANCELAR IMPRESIÓN
	// ==========================================

	@FXML
	private void onCancelar() {

		Stage ventanaImpresion = (Stage) btnCancelar.getScene().getWindow();
		ventanaImpresion.close();

		if (ventanaFichas != null) {
			ventanaFichas.show();
		}
	}

	// ==========================================
	// IMPRIMIR FICHAS
	// ==========================================

	@FXML
	private void onImprimir() {

		if (fichasSeleccionadas == null || fichasSeleccionadas.isEmpty()) {
			System.out.println("No hay fichas para imprimir.");
			return;
		}

		FileChooser selector = new FileChooser();
		selector.setTitle("Guardar fichas en PDF");
		selector.setInitialFileName("Fichas_HotSpot.pdf");

		selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo PDF", "*.pdf"));

		Stage ventana = (Stage) lblTotalFichas.getScene().getWindow();

		File archivo = selector.showSaveDialog(ventana);

		if (archivo == null) {
			return;
		}

		String ruta = archivo.getAbsolutePath();

		if (!ruta.toLowerCase().endsWith(".pdf")) {
			ruta += ".pdf";
		}

		try {
			generarPDF(new File(ruta));

			System.out.println("PDF generado correctamente: " + ruta);

			Alert alerta = new Alert(Alert.AlertType.INFORMATION);
			alerta.setTitle("PDF generado");
			alerta.setHeaderText(null);
			alerta.setContentText("El archivo PDF se generó correctamente.");
			alerta.showAndWait();

		} catch (Exception e) {
			e.printStackTrace();

			Alert alerta = new Alert(Alert.AlertType.ERROR);
			alerta.setTitle("Error");
			alerta.setHeaderText("No se pudo generar el PDF");
			alerta.setContentText(e.getMessage());
			alerta.showAndWait();
		}
	}

	private void probarPDFBox() {
		try (PDDocument documento = new PDDocument()) {
			documento.addPage(new PDPage());
			System.out.println("PDFBox funciona correctamente.");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void generarPDF(File archivo) throws IOException {

		// Cantidad de fichas por fila
		int columnas = 2;

		if (cmbFichasPorFila != null && cmbFichasPorFila.getValue() != null) {
			columnas = Integer.parseInt(cmbFichasPorFila.getValue());
		}

		columnas = Math.max(1, Math.min(4, columnas));

		// Tamaño del papel
		PDRectangle papel = PDRectangle.A4;

		if (cmbPapel != null && cmbPapel.getValue() != null && cmbPapel.getValue().toLowerCase().contains("carta")) {
			papel = PDRectangle.LETTER;
		}

		// Orientación
		boolean horizontal = cmbOrientacion != null && cmbOrientacion.getValue() != null
				&& (cmbOrientacion.getValue().equalsIgnoreCase("Horizontal")
						|| cmbOrientacion.getValue().equalsIgnoreCase("Landscape"));

		float anchoPagina = papel.getWidth();
		float altoPagina = papel.getHeight();

		if (horizontal) {
			float temporal = anchoPagina;
			anchoPagina = altoPagina;
			altoPagina = temporal;
		}

		float margen = 30;
		float separacion = 10;
		float anchoTarjeta = (anchoPagina - (margen * 2) - (separacion * (columnas - 1))) / columnas;

		float altoTarjeta = 110;

		int filasPorPagina = Math.max(1, (int) ((altoPagina - margen * 2) / (altoTarjeta + separacion)));

		int fichasPorPagina = columnas * filasPorPagina;

		try (PDDocument documento = new PDDocument()) {

			for (int inicio = 0; inicio < fichasSeleccionadas.size(); inicio += fichasPorPagina) {

				PDPage pagina = new PDPage(new PDRectangle(anchoPagina, altoPagina));

				documento.addPage(pagina);

				try (PDPageContentStream contenido = new PDPageContentStream(documento, pagina)) {

					int fin = Math.min(inicio + fichasPorPagina, fichasSeleccionadas.size());

					for (int i = inicio; i < fin; i++) {

						int posicion = i - inicio;

						int columna = posicion % columnas;
						int fila = posicion / columnas;

						float x = margen + columna * (anchoTarjeta + separacion);

						float y = altoPagina - margen - altoTarjeta - fila * (altoTarjeta + separacion);

						dibujarFicha(contenido, fichasSeleccionadas.get(i), x, y, anchoTarjeta, altoTarjeta);
					}
				}
			}

			documento.save(archivo);
		}
	}

	private void dibujarFicha(PDPageContentStream contenido, FichaDescripcion ficha, float x, float y, float ancho,
			float alto) throws IOException {

		// ==========================================
		// FONDO DE LA FICHA
		// ==========================================
		contenido.setNonStrokingColor(239, 246, 255);
		contenido.addRect(x, y, ancho, alto);
		contenido.fill();

		// ==========================================
		// BORDE DE LA FICHA
		// ==========================================
		contenido.setStrokingColor(203, 213, 225);
		contenido.setLineWidth(1);
		contenido.addRect(x, y, ancho, alto);
		contenido.stroke();

		// ==========================================
		// ENCABEZADO AZUL
		// ==========================================
		contenido.setNonStrokingColor(23, 59, 103);
		contenido.addRect(x, y + alto - 30, ancho, 30);
		contenido.fill();

		float margen = 9;
		float posicionY = y + alto - 18;

		// ==========================================
		// TÍTULO
		// ==========================================
		if (txtTitulo != null && !txtTitulo.getText().isBlank()) {

			escribirTextoCentradoTitulo(contenido, txtTitulo.getText(), PDType1Font.HELVETICA_BOLD, 10, x + margen,
					posicionY, ancho - margen * 2);

			posicionY -= 30;
		}

		// ==========================================
		// CÓDIGO
		// ==========================================
		if (chkMostrarCodigo != null && chkMostrarCodigo.isSelected()) {

			escribirTextoCentradoColor(contenido, ficha.getCodigo(), PDType1Font.HELVETICA_BOLD, 15, x + margen,
					posicionY, ancho - margen * 2, 22, 163, 74);

			posicionY -= 15;
		}

		// ==========================================
		// PERFIL
		// ==========================================
		if (chkMostrarPerfil != null && chkMostrarPerfil.isSelected()) {

			escribirTextoCentrado(contenido, "Plan: " + obtenerNombrePerfil(ficha.getPerfil()), PDType1Font.HELVETICA,
					9, x + margen, posicionY, ancho - margen * 2);

			posicionY -= 18;
		}

		// ==========================================
		// PRECIO
		// ==========================================
		if (chkMostrarPrecio != null && chkMostrarPrecio.isSelected()) {

			String precio = ficha.getPrecio();

			if (precio != null && !precio.isBlank()) {

				try {

					BigDecimal importe = new BigDecimal(precio);

					NumberFormat formato = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

					String textoPrecio = "Precio: " + formato.format(importe);

					escribirTextoCentrado(contenido, textoPrecio, PDType1Font.HELVETICA, 9, x + margen, posicionY,
							ancho - margen * 2);

				} catch (NumberFormatException e) {

					System.out.println("Precio inválido: " + ficha.getCodigo());
				}
			}
		}

		// ==========================================
		// SEPARADOR DEL PIE
		// ==========================================
		if (txtPie != null && !txtPie.getText().isBlank()) {

			contenido.setStrokingColor(220, 225, 232);
			contenido.setLineWidth(0.6f);

			contenido.moveTo(x + margen, y + 23);
			contenido.lineTo(x + ancho - margen, y + 23);
			contenido.stroke();

			// ==========================================
			// PIE DE FICHA
			// ==========================================
			escribirTextoCentrado(contenido, txtPie.getText(), PDType1Font.HELVETICA, 8, x + margen, y + 8,
					ancho - margen * 2);
		}
	}

	private void escribirTextoCentrado(PDPageContentStream contenido, String texto, PDType1Font fuente, int tamano,
			float x, float y, float ancho) throws IOException {

		if (texto == null || texto.isBlank()) {
			return;
		}

		// Ajustar el texto para que quepa en la ficha
		StringBuilder textoAjustado = new StringBuilder();

		for (char caracter : texto.toCharArray()) {

			String candidato = textoAjustado.toString() + caracter;

			float anchoTexto = fuente.getStringWidth(candidato) / 1000 * tamano;

			if (anchoTexto > ancho) {
				break;
			}

			textoAjustado.append(caracter);
		}

		if (textoAjustado.length() == 0) {
			return;
		}

		// Calcular posición horizontal centrada
		float anchoTexto = fuente.getStringWidth(textoAjustado.toString()) / 1000 * tamano;

		float posicionX = x + (ancho - anchoTexto) / 2;

		contenido.beginText();
		contenido.setFont(fuente, tamano);
		contenido.setNonStrokingColor(35, 45, 60);
		contenido.newLineAtOffset(posicionX, y);
		contenido.showText(textoAjustado.toString());
		contenido.endText();
	}

	private void escribirTextoCentradoTitulo(PDPageContentStream contenido, String texto, PDType1Font fuente,
			int tamano, float x, float y, float ancho) throws IOException {

		if (texto == null || texto.isBlank()) {
			return;
		}

		// Ajustar el texto para que quepa en la ficha
		StringBuilder textoAjustado = new StringBuilder();

		for (char caracter : texto.toCharArray()) {

			String candidato = textoAjustado.toString() + caracter;

			float anchoTexto = fuente.getStringWidth(candidato) / 1000 * tamano;

			if (anchoTexto > ancho) {
				break;
			}

			textoAjustado.append(caracter);
		}

		if (textoAjustado.length() == 0) {
			return;
		}

		// Calcular posición horizontal centrada
		float anchoTexto = fuente.getStringWidth(textoAjustado.toString()) / 1000 * tamano;

		float posicionX = x + (ancho - anchoTexto) / 2;

		contenido.beginText();
		contenido.setFont(fuente, tamano);
		contenido.setNonStrokingColor(255, 255, 255);
		contenido.newLineAtOffset(posicionX, y);
		contenido.showText(textoAjustado.toString());
		contenido.endText();
	}

	public void setVentanaFichas(Stage ventanaFichas) {
		this.ventanaFichas = ventanaFichas;
	}

	private void escribirTextoCentradoColor(PDPageContentStream contenido, String texto, PDType1Font fuente, int tamano,
			float x, float y, float ancho, int rojo, int verde, int azul) throws IOException {

		if (texto == null || texto.isBlank()) {
			return;
		}

		StringBuilder textoAjustado = new StringBuilder();

		for (char caracter : texto.toCharArray()) {

			String candidato = textoAjustado.toString() + caracter;
			float anchoTexto = fuente.getStringWidth(candidato) / 1000 * tamano;

			if (anchoTexto > ancho) {
				break;
			}

			textoAjustado.append(caracter);
		}

		if (textoAjustado.length() == 0) {
			return;
		}

		float anchoTexto = fuente.getStringWidth(textoAjustado.toString()) / 1000 * tamano;
		float posicionX = x + (ancho - anchoTexto) / 2;

		contenido.beginText();
		contenido.setFont(fuente, tamano);
		contenido.setNonStrokingColor(rojo, verde, azul);
		contenido.newLineAtOffset(posicionX, y);
		contenido.showText(textoAjustado.toString());
		contenido.endText();
	}
}
