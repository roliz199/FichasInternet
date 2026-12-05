package com.mikrotik.controller;

import com.mikrotik.connection.RouterOSConnection;
import com.mikrotik.hotspot.HotspotUserAdminService;
import com.mikrotik.models.FichaDescripcion;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class FichasController {

    // ==========================================
    // COMPONENTES FXML
    // ==========================================

    @FXML
    private Label lblResumen;

    @FXML
    private Label lblEstadoPie;

    @FXML
    private ProgressIndicator piCargando;

    @FXML
    private Button btnActualizar;

    @FXML
    private Button btnEliminarSeleccionadas;

    @FXML
    private Button btnImprimirSeleccionadas;

    @FXML
    private Button btnVolver;

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private ComboBox<String> cmbPerfil;

    @FXML
    private CheckBox chkSeleccionarTodo;

    @FXML
    private TableView<FichaDescripcion> tblFichas;

    @FXML
    private TableColumn<FichaDescripcion, Boolean> colSeleccion;

    @FXML
    private TableColumn<FichaDescripcion, String> colCodigo;

    @FXML
    private TableColumn<FichaDescripcion, String> colPerfil;

    @FXML
    private TableColumn<FichaDescripcion, String> colEstado;

    @FXML
    private TableColumn<FichaDescripcion, String> colComentario;

    @FXML
    private TableColumn<FichaDescripcion, Void> colAcciones;

    // ==========================================
    // DATOS Y SERVICIOS
    // ==========================================

    private RouterOSConnection router;

    private HotspotUserAdminService adminService;

    private final ObservableList<FichaDescripcion> listaMaestra =
            FXCollections.observableArrayList();

    private FilteredList<FichaDescripcion> listaFiltrada;

    private boolean cargando = false;

    private Stage ventanaPrincipal;

    // ==========================================
    // INICIALIZACIÓN
    // ==========================================

    @FXML
    public void initialize() {

        configurarTabla();

        configurarFiltros();

        piCargando.setVisible(false);

        lblResumen.setText("0 fichas");

        lblEstadoPie.setText("Esperando conexión...");

        btnEliminarSeleccionadas.setDisable(true);

        btnImprimirSeleccionadas.setDisable(true);
    }

    // ==========================================
    // RECIBIR CONEXIÓN MIKROTIK
    // ==========================================

    public void setRouter(RouterOSConnection router) {

        this.router = router;

        this.adminService = new HotspotUserAdminService(router);

        cargarFichasDesdeMikroTik();
    }

    // ==========================================
    // CONFIGURAR TABLA
    // ==========================================

    private void configurarTabla() {

        tblFichas.setEditable(true);

        // Selección individual

        colSeleccion.setEditable(true);

        colSeleccion.setCellValueFactory(
                cell -> cell.getValue().seleccionadaProperty());

        colSeleccion.setCellFactory(
                javafx.scene.control.cell.CheckBoxTableCell.forTableColumn(colSeleccion));

        // PIN / USUARIO

        colCodigo.setCellValueFactory(
                cell -> cell.getValue().codigoProperty());

        // PERFIL

        colPerfil.setCellValueFactory(
                cell -> cell.getValue().perfilProperty());

        // ESTADO

        colEstado.setCellValueFactory(
                cell -> cell.getValue().estadoProperty());

        // COMENTARIO

        colComentario.setCellValueFactory(
                cell -> cell.getValue().comentarioProperty());

        // BOTÓN ELIMINAR POR FILA

        configurarColumnaAcciones();

        listaFiltrada = new FilteredList<>(listaMaestra, ficha -> true);

        tblFichas.setItems(listaFiltrada);
    }

    // ==========================================
    // COLUMNA DE ACCIONES
    // ==========================================

    private void configurarColumnaAcciones() {

        colAcciones.setCellFactory(columna -> new TableCell<>() {

            private final Button btnEliminar = new Button("Eliminar");

            {
                btnEliminar.setStyle(
                        "-fx-background-color: #dc2626;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;"
                );

                btnEliminar.setOnAction(event -> {

                    FichaDescripcion ficha =
                            getTableView().getItems().get(getIndex());

                    confirmarYEliminar(List.of(ficha));
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {

                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btnEliminar);
                }

                btnEliminar.setDisable(cargando);
            }
        });
    }

    // ==========================================
    // CONFIGURAR FILTROS
    // ==========================================

    private void configurarFiltros() {

        cmbEstado.getItems().setAll("Todos", "Disponible", "En uso");

        cmbEstado.setValue("Todos");

        cmbPerfil.getItems().setAll("Todos");

        cmbPerfil.setValue("Todos");

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros());

        cmbEstado.valueProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros());

        cmbPerfil.valueProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros());
    }

    // ==========================================
    // CONSULTAR FICHAS EN MIKROTIK
    // ==========================================

    private void cargarFichasDesdeMikroTik() {

        if (router == null || adminService == null) {

            mostrarError("No existe una conexión configurada con MikroTik.");

            return;
        }

        if (cargando) {
            return;
        }

        if (!router.isConnected()) {

            mostrarError("La conexión con MikroTik no está disponible.");

            return;
        }

        Task<List<FichaDescripcion>> tarea = new Task<>() {

            @Override
            protected List<FichaDescripcion> call() throws Exception {

                return adminService.consultarFichas();
            }
        };

        tarea.setOnRunning(event ->
                setEstadoCarga(true, "Consultando fichas en MikroTik..."));

        tarea.setOnSucceeded(event -> {

            listaMaestra.setAll(tarea.getValue());

            // Escuchar cambios en la selección de cada ficha

            for (FichaDescripcion ficha : listaMaestra) {

                ficha.seleccionadaProperty().addListener(
                        (observable, anterior, nuevo) -> {

                            actualizarContadores();

                            actualizarSeleccionGeneral();
                        });
            }

            cargarPerfiles();

            aplicarFiltros();

            setEstadoCarga(false, "Consulta finalizada.");

            lblEstadoPie.setText(
                    "Se encontraron " + listaMaestra.size() + " fichas.");
        });

        tarea.setOnFailed(event -> {

            setEstadoCarga(false, "Error al consultar fichas.");

            Throwable error = tarea.getException();

            mostrarError(
                    error != null
                            ? error.getMessage()
                            : "No fue posible consultar las fichas.");
        });

        Thread hilo = new Thread(tarea);

        hilo.setDaemon(true);

        hilo.start();
    }

    // ==========================================
    // CARGAR PERFILES
    // ==========================================

    private void cargarPerfiles() {

        List<String> perfiles = listaMaestra.stream()
                .map(FichaDescripcion::getPerfil)
                .filter(perfil -> perfil != null && !perfil.isBlank())
                .distinct()
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());

        String perfilActual = cmbPerfil.getValue();

        cmbPerfil.getItems().setAll("Todos");

        cmbPerfil.getItems().addAll(perfiles);

        if (perfilActual != null &&
                cmbPerfil.getItems().contains(perfilActual)) {

            cmbPerfil.setValue(perfilActual);

        } else {

            cmbPerfil.setValue("Todos");
        }
    }

    // ==========================================
    // APLICAR FILTROS
    // ==========================================

    private void aplicarFiltros() {

        if (listaFiltrada == null) {
            return;
        }

        String texto = txtBuscar.getText() == null
                ? ""
                : txtBuscar.getText().trim().toLowerCase();

        String estado = cmbEstado.getValue();

        String perfil = cmbPerfil.getValue();

        listaFiltrada.setPredicate(ficha -> {

            boolean coincideTexto =
                    texto.isEmpty()
                    || ficha.getCodigo().toLowerCase().contains(texto)
                    || ficha.getComentario().toLowerCase().contains(texto);

            boolean coincideEstado =
                    estado == null
                    || estado.equals("Todos")
                    || ficha.getEstado().equalsIgnoreCase(estado);

            boolean coincidePerfil =
                    perfil == null
                    || perfil.equals("Todos")
                    || ficha.getPerfil().equalsIgnoreCase(perfil);

            return coincideTexto && coincideEstado && coincidePerfil;
        });

        actualizarContadores();

        actualizarSeleccionGeneral();
    }

    // ==========================================
    // ACTUALIZAR CONTADORES
    // ==========================================

    private void actualizarContadores() {

        int total = listaMaestra.size();

        long disponibles = listaMaestra.stream()
                .filter(f -> f.getEstado().equalsIgnoreCase("Disponible"))
                .count();

        long enUso = listaMaestra.stream()
                .filter(f -> f.getEstado().equalsIgnoreCase("En uso"))
                .count();

        long seleccionadas = listaMaestra.stream()
                .filter(FichaDescripcion::isSeleccionada)
                .count();

        lblResumen.setText(
                total + " fichas | " +
                disponibles + " disponibles | " +
                enUso + " en uso");

        btnEliminarSeleccionadas.setText(
                "Eliminar seleccionadas (" + seleccionadas + ")");

        btnEliminarSeleccionadas.setDisable(
                cargando || seleccionadas == 0);

        btnImprimirSeleccionadas.setText(
                "Imprimir seleccionadas (" + seleccionadas + ")");

        btnImprimirSeleccionadas.setDisable(
                cargando || seleccionadas == 0);
    }

    // ==========================================
    // SELECCIONAR TODAS LAS FILAS VISIBLES
    // ==========================================

    @FXML
    private void onSeleccionarTodo() {

        if (listaFiltrada == null) {
            return;
        }

        boolean seleccionar = chkSeleccionarTodo.isSelected();

        for (FichaDescripcion ficha : listaFiltrada) {

            ficha.setSeleccionada(seleccionar);
        }

        chkSeleccionarTodo.setSelected(seleccionar);

        actualizarContadores();
    }

    private void actualizarSeleccionGeneral() {

        if (chkSeleccionarTodo == null || listaFiltrada == null) {
            return;
        }

        boolean todasSeleccionadas =
                !listaFiltrada.isEmpty()
                && listaFiltrada.stream()
                        .allMatch(FichaDescripcion::isSeleccionada);

        chkSeleccionarTodo.setSelected(todasSeleccionadas);
    }

    // ==========================================
    // LIMPIAR FILTROS
    // ==========================================

    @FXML
    private void onLimpiarFiltros() {

        txtBuscar.clear();

        cmbEstado.setValue("Todos");

        cmbPerfil.setValue("Todos");

        chkSeleccionarTodo.setSelected(false);

        aplicarFiltros();
    }

    // ==========================================
    // ACTUALIZAR FICHAS
    // ==========================================

    @FXML
    private void onActualizar() {

        cargarFichasDesdeMikroTik();
    }

    // ==========================================
    // IMPRIMIR FICHAS SELECCIONADAS
    // ==========================================

    @FXML
    private void onImprimirSeleccionadas() {

        System.out.println("1. Botón de impresión presionado.");

        List<FichaDescripcion> seleccionadas = listaMaestra.stream()
                .filter(FichaDescripcion::isSeleccionada)
                .collect(Collectors.toList());

        System.out.println(
                "2. Fichas seleccionadas: " + seleccionadas.size());

        if (seleccionadas.isEmpty()) {

            mostrarInformacion("Selecciona al menos una ficha.");

            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/Impresion.fxml"));

            System.out.println(
                    "3. Ruta FXML: " +
                    getClass().getResource("/fxml/Impresion.fxml"));

            Parent root = loader.load();

            System.out.println("4. FXML cargado correctamente.");

            ImpresionController controller = loader.getController();

            controller.setFichasSeleccionadas(seleccionadas);

            Stage ventanaActual =
                    (Stage) btnImprimirSeleccionadas.getScene().getWindow();

            Stage ventanaImpresion = new Stage();

            ventanaImpresion.setTitle("Diseño e impresión de fichas");

            ventanaImpresion.setScene(new Scene(root));

            ventanaImpresion.setResizable(false);

            // Al cerrar Impresión, volver a mostrar Fichas.

            ventanaImpresion.setOnHidden(event -> ventanaActual.show());

            ventanaImpresion.show();

            ventanaActual.hide();

            System.out.println("5. Ventana de impresión abierta.");

        } catch (Exception ex) {

            ex.printStackTrace();

            mostrarError("Error al abrir impresión:\n" + ex.getMessage());
        }
    }

    // ==========================================
    // ELIMINAR FICHAS SELECCIONADAS
    // ==========================================

    @FXML
    private void onEliminarSeleccionadas() {

        List<FichaDescripcion> seleccionadas = listaMaestra.stream()
                .filter(FichaDescripcion::isSeleccionada)
                .collect(Collectors.toList());

        if (seleccionadas.isEmpty()) {
            return;
        }

        confirmarYEliminar(seleccionadas);
    }

    // ==========================================
    // CONFIRMAR ELIMINACIÓN
    // ==========================================

    private void confirmarYEliminar(List<FichaDescripcion> fichas) {

        if (cargando || fichas.isEmpty()) {
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);

        alerta.setTitle("Confirmar eliminación");

        alerta.setHeaderText("Eliminar fichas de MikroTik");

        alerta.setContentText(
                "¿Deseas eliminar " + fichas.size() +
                " ficha(s) del router?\n\n" +
                "Esta operación no se puede deshacer.");

        Optional<ButtonType> resultado = alerta.showAndWait();

        if (resultado.isPresent() &&
                resultado.get() == ButtonType.OK) {

            ejecutarEliminacionEnSegundoPlano(fichas);
        }
    }

    // ==========================================
    // ELIMINACIÓN EN SEGUNDO PLANO
    // ==========================================

    private void ejecutarEliminacionEnSegundoPlano(
            List<FichaDescripcion> fichas) {

        Task<ResultadoEliminacion> tarea = new Task<>() {

            @Override
            protected ResultadoEliminacion call() {

                ResultadoEliminacion resultado =
                        new ResultadoEliminacion();

                for (FichaDescripcion ficha : fichas) {

                    try {

                        adminService.eliminarFicha(ficha.getIdMikrotik());

                        resultado.eliminadas.add(ficha);

                    } catch (Exception ex) {

                        resultado.errores.add(
                                ficha.getCodigo() + ": " + ex.getMessage());
                    }
                }

                return resultado;
            }
        };

        tarea.setOnRunning(event ->
                setEstadoCarga(true, "Eliminando fichas..."));

        tarea.setOnSucceeded(event -> {

            ResultadoEliminacion resultado = tarea.getValue();

            // Quitar únicamente las fichas eliminadas correctamente

            listaMaestra.removeAll(resultado.eliminadas);

            chkSeleccionarTodo.setSelected(false);

            aplicarFiltros();

            setEstadoCarga(false, "Eliminación finalizada.");

            if (resultado.errores.isEmpty()) {

                mostrarInformacion(
                        "Se eliminaron correctamente " +
                        resultado.eliminadas.size() + " ficha(s).");

            } else {

                mostrarError(
                        "Eliminadas: " + resultado.eliminadas.size() +
                        "\nErrores: " + resultado.errores.size() +
                        "\n\n" +
                        String.join("\n", resultado.errores));
            }

            actualizarContadores();
        });

        tarea.setOnFailed(event -> {

            setEstadoCarga(false, "Error durante la eliminación.");

            Throwable error = tarea.getException();

            mostrarError(
                    error != null
                            ? error.getMessage()
                            : "No fue posible eliminar las fichas.");
        });

        Thread hilo = new Thread(tarea);

        hilo.setDaemon(true);

        hilo.start();
    }

    // ==========================================
    // RESULTADO DE ELIMINACIÓN
    // ==========================================

    private static class ResultadoEliminacion {

        private final List<FichaDescripcion> eliminadas =
                new ArrayList<>();

        private final List<String> errores =
                new ArrayList<>();
    }

    // ==========================================
    // ESTADO DE CARGA
    // ==========================================

    private void setEstadoCarga(boolean activo, String mensaje) {

        cargando = activo;

        piCargando.setVisible(activo);

        btnActualizar.setDisable(activo);

        btnEliminarSeleccionadas.setDisable(
                activo ||
                listaMaestra.stream()
                        .noneMatch(FichaDescripcion::isSeleccionada));

        btnImprimirSeleccionadas.setDisable(
                activo ||
                listaMaestra.stream()
                        .noneMatch(FichaDescripcion::isSeleccionada));

        lblEstadoPie.setText(mensaje);

        // Actualizar los botones de las filas

        tblFichas.refresh();
    }

    // ==========================================
    // VOLVER
    // ==========================================

    @FXML
    private void onVolver() {

        // Cerrar la ventana de administración

        Stage ventanaFichas =
                (Stage) btnVolver.getScene().getWindow();

        ventanaFichas.close();

        // Mostrar nuevamente la ventana principal

        if (ventanaPrincipal != null) {

            ventanaPrincipal.show();
        }
    }

    // ==========================================
    // MENSAJES
    // ==========================================

    private void mostrarInformacion(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle("MikroTik HotSpot Manager");

        alerta.setHeaderText("Operación finalizada");

        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("MikroTik HotSpot Manager");

        alerta.setHeaderText("Se produjo un problema");

        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    public void setVentanaPrincipal(Stage ventanaPrincipal) {

        this.ventanaPrincipal = ventanaPrincipal;
    }
}