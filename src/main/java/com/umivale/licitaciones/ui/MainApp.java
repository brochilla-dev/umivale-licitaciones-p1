package com.umivale.licitaciones.ui;

import com.umivale.licitaciones.model.Licitacion;
import com.umivale.licitaciones.model.ResultadoBusqueda;
import com.umivale.licitaciones.service.CsvLicitacionLoader;
import com.umivale.licitaciones.service.SimilitudService;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * Interfaz gráfica de escritorio en JavaFX para el buscador de licitaciones de UMivale (Sprint 2).
 */
public class MainApp extends Application {

    private static final String ANIO_2024 = "Desde 2024 (defecto)";
    private static final String ANIO_2023 = "Desde 2023";
    private static final String ANIO_2022 = "Desde 2022";
    private static final String ANIO_TODOS = "Todos los años";

    private List<Licitacion> baseLicitaciones;
    private final SimilitudService similitudService = new SimilitudService();
    private TableView<ResultadoBusqueda> tablaResultados;
    private TextArea txtDetalle;
    private Label lblEstado;

    @Override
    public void start(Stage stage) {
        cargarDatosIniciales();

        // Panel superior de búsqueda
        Label lblTitulo = new Label("Buscador de Licitaciones Comparables · UMivale (Sprint 2)");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField txtConsulta = new TextField();
        txtConsulta.setPromptText("Describe el servicio (ej. soporte a usuarios y puestos de trabajo)...");
        HBox.setHgrow(txtConsulta, Priority.ALWAYS);

        TextField txtVeRef = new TextField();
        txtVeRef.setPromptText("VE ref. € (opc.)");
        txtVeRef.setPrefWidth(130);

        ComboBox<String> cmbTipoContrato = new ComboBox<>();
        cmbTipoContrato.getItems().addAll("Servicios", "Suministros", "Obras", "Todos");
        cmbTipoContrato.setValue("Servicios");

        ComboBox<String> cmbAnioMinimo = new ComboBox<>();
        cmbAnioMinimo.getItems().addAll(ANIO_2024, ANIO_2023, ANIO_2022, ANIO_TODOS);
        cmbAnioMinimo.setValue(ANIO_2024);

        Button btnBuscar = new Button("Buscar");
        btnBuscar.setDefaultButton(true);
        btnBuscar.setStyle("-fx-background-color: #005A9C; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnLimpiar = new Button("Limpiar");

        HBox barraBusqueda = new HBox(
                10,
                new Label("Servicio:"), txtConsulta,
                new Label("VE (€):"), txtVeRef,
                new Label("Tipo:"), cmbTipoContrato,
                new Label("Horizonte:"), cmbAnioMinimo,
                btnBuscar, btnLimpiar
        );
        barraBusqueda.setAlignment(Pos.CENTER_LEFT);

        VBox panelSuperior = new VBox(10, lblTitulo, barraBusqueda);
        panelSuperior.setPadding(new Insets(15));
        panelSuperior.setStyle("-fx-background-color: #F4F6F8; -fx-border-color: #D0D7DE; -fx-border-width: 0 0 1 0;");

        // Tabla central de resultados
        tablaResultados = construirTabla();

        // Panel de justificación clara de la licitación seleccionada
        Label lblDetalleTitulo = new Label("Justificación de similitud y ficha resumida:");
        lblDetalleTitulo.setStyle("-fx-font-weight: bold;");

        txtDetalle = new TextArea("Selecciona una licitación en la tabla para ver por qué se considera comparable.");
        txtDetalle.setEditable(false);
        txtDetalle.setWrapText(true);
        txtDetalle.setPrefRowCount(5);

        tablaResultados.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            mostrarDetalle(seleccionado);
        });

        // Barra inferior de estado
        lblEstado = new Label(mensajeEstadoInicial());
        lblEstado.setPadding(new Insets(6, 0, 0, 0));

        VBox panelInferior = new VBox(6, lblDetalleTitulo, txtDetalle, lblEstado);
        panelInferior.setPadding(new Insets(10, 15, 12, 15));
        panelInferior.setStyle("-fx-background-color: #F9FAFB; -fx-border-color: #D0D7DE; -fx-border-width: 1 0 0 0;");

        // Eventos de búsqueda y limpieza
        btnBuscar.setOnAction(e -> ejecutarBusqueda(
                txtConsulta.getText(),
                txtVeRef.getText(),
                cmbTipoContrato.getValue(),
                cmbAnioMinimo.getValue()
        ));

        btnLimpiar.setOnAction(e -> {
            txtConsulta.clear();
            txtVeRef.clear();
            cmbTipoContrato.setValue("Servicios");
            cmbAnioMinimo.setValue(ANIO_2024);
            similitudService.setAnioMinimo(2024);
            tablaResultados.setItems(FXCollections.observableArrayList());
            txtDetalle.setText("Selecciona una licitación en la tabla para ver por qué se considera comparable.");
            lblEstado.setText(mensajeEstadoInicial());
        });

        BorderPane root = new BorderPane();
        root.setTop(panelSuperior);
        root.setCenter(tablaResultados);
        root.setBottom(panelInferior);

        Scene scene = new Scene(root, 1280, 700);
        stage.setTitle("UMivale · Comparador de Licitaciones (P1 - Sprint 2)");
        stage.setScene(scene);
        stage.show();
    }

    private String mensajeEstadoInicial() {
        return "Datos cargados: " + baseLicitaciones.size()
                + " licitaciones disponibles en muestra local (horizonte configurable desde "
                + similitudService.getAnioMinimo() + ").";
    }

    private int resolverAnioMinimo(String seleccionHorizonte) {
        if (ANIO_2023.equals(seleccionHorizonte)) {
            return 2023;
        }
        if (ANIO_2022.equals(seleccionHorizonte)) {
            return 2022;
        }
        if (ANIO_TODOS.equals(seleccionHorizonte)) {
            return 0;
        }
        return 2024;
    }

    private void cargarDatosIniciales() {
        CsvLicitacionLoader loader = new CsvLicitacionLoader();
        try {
            baseLicitaciones = loader.cargarDesdeRecurso("/data/mock.csv");
        } catch (Exception e) {
            baseLicitaciones = List.of();
            System.err.println("Error cargando mock.csv: " + e.getMessage());
        }
    }

    private void ejecutarBusqueda(String consulta, String veRefTexto, String tipoContrato, String seleccionHorizonte) {
        if (consulta == null || consulta.trim().isEmpty()) {
            lblEstado.setText("Aviso: Introduce una descripción libre del servicio antes de buscar.");
            tablaResultados.setItems(FXCollections.observableArrayList());
            txtDetalle.setText("Introduce una descripción libre del servicio para obtener resultados comparables.");
            return;
        }

        Double veRef = Licitacion.parsearDouble(veRefTexto);
        if (veRefTexto != null && !veRefTexto.trim().isEmpty() && veRef == null) {
            lblEstado.setText("Aviso: El Valor Estimado (VE) debe ser un número positivo (ej. 150000).");
            return;
        }

        int anioMinimo = resolverAnioMinimo(seleccionHorizonte);
        similitudService.setAnioMinimo(anioMinimo);
        String etiquetaHorizonte = (anioMinimo > 0) ? ("desde " + anioMinimo) : "todos los años";
        String etiquetaVe = (veRef != null) ? (" · VE ref.: " + String.format("%.0f €", veRef)) : "";

        List<ResultadoBusqueda> resultados = similitudService.buscarSimilares(
                consulta, tipoContrato, veRef, null, baseLicitaciones
        );
        tablaResultados.setItems(FXCollections.observableArrayList(resultados));

        if (resultados.isEmpty()) {
            lblEstado.setText("No se encontraron licitaciones similares para '" + consulta
                    + "' · Tipo: " + tipoContrato + " · Horizonte: " + etiquetaHorizonte + etiquetaVe + ".");
            txtDetalle.setText("Sin coincidencias relevantes para esta búsqueda.");
        } else {
            long relevantes = resultados.stream().filter(ResultadoBusqueda::isRelevante).count();
            long menosParecidas = resultados.size() - relevantes;
            String avisoTodos = "Todos".equalsIgnoreCase(tipoContrato)
                    ? " (Aviso: 'Todos' muestra distintos tipos sin afirmar comparabilidad entre ellos)"
                    : "";
            lblEstado.setText("Encontradas " + resultados.size() + " licitaciones (" + relevantes
                    + " relevantes, " + menosParecidas + " menos parecidas) · Tipo: " + tipoContrato
                    + " · Horizonte: " + etiquetaHorizonte + etiquetaVe + "." + avisoTodos);
            tablaResultados.getSelectionModel().selectFirst();
        }
    }

    private void mostrarDetalle(ResultadoBusqueda resultado) {
        if (resultado == null) {
            txtDetalle.setText("Selecciona una licitación en la tabla para ver por qué se considera comparable.");
            return;
        }
        String detalle = String.format(
                "Expediente: %s (%s) | Tipo: %s | Organismo: %s (%s)%n"
                        + "Objeto: %s%n"
                        + "CPV: %s | PBL: %s | VE: %s | Duración: %s | Fecha: %s%n"
                        + "PLACSP: %s%n"
                        + "Similitud (%s): %s",
                resultado.getExpediente(),
                resultado.getLote(),
                resultado.getTipoContrato(),
                resultado.getOrganismo(),
                resultado.getTipoOrganismo(),
                resultado.getObjeto(),
                resultado.getCpv(),
                resultado.getImporteFormateado(),
                resultado.getValorEstimadoFormateado(),
                resultado.getDuracionFormateada(),
                resultado.getFechaPublicacion(),
                resultado.getEnlacePlacsp(),
                resultado.getSimilitudFormateada(),
                resultado.getExplicacion()
        );
        txtDetalle.setText(detalle);
    }

    private TableView<ResultadoBusqueda> construirTabla() {
        TableView<ResultadoBusqueda> tabla = new TableView<>();
        tabla.setPlaceholder(new Label("Introduce una descripción arriba y pulsa 'Buscar' para ver resultados."));

        TableColumn<ResultadoBusqueda, String> colSim = new TableColumn<>("Similitud");
        colSim.setCellValueFactory(new PropertyValueFactory<>("similitudFormateada"));
        colSim.setPrefWidth(75);

        TableColumn<ResultadoBusqueda, String> colRel = new TableColumn<>("Relevancia");
        colRel.setCellValueFactory(new PropertyValueFactory<>("etiquetaRelevancia"));
        colRel.setPrefWidth(100);

        TableColumn<ResultadoBusqueda, String> colObjeto = new TableColumn<>("Objeto del contrato");
        colObjeto.setCellValueFactory(new PropertyValueFactory<>("objeto"));
        colObjeto.setPrefWidth(290);

        TableColumn<ResultadoBusqueda, String> colLote = new TableColumn<>("Lote");
        colLote.setCellValueFactory(new PropertyValueFactory<>("lote"));
        colLote.setPrefWidth(60);

        TableColumn<ResultadoBusqueda, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoContrato"));
        colTipo.setPrefWidth(75);

        TableColumn<ResultadoBusqueda, String> colCpv = new TableColumn<>("CPV");
        colCpv.setCellValueFactory(new PropertyValueFactory<>("cpv"));
        colCpv.setPrefWidth(80);

        TableColumn<ResultadoBusqueda, String> colOrg = new TableColumn<>("Organismo");
        colOrg.setCellValueFactory(new PropertyValueFactory<>("organismo"));
        colOrg.setPrefWidth(175);

        TableColumn<ResultadoBusqueda, String> colImporte = new TableColumn<>("PBL");
        colImporte.setCellValueFactory(new PropertyValueFactory<>("importeFormateado"));
        colImporte.setPrefWidth(105);

        TableColumn<ResultadoBusqueda, String> colVe = new TableColumn<>("VE");
        colVe.setCellValueFactory(new PropertyValueFactory<>("valorEstimadoFormateado"));
        colVe.setPrefWidth(105);

        TableColumn<ResultadoBusqueda, String> colDuracion = new TableColumn<>("Duración");
        colDuracion.setCellValueFactory(new PropertyValueFactory<>("duracionFormateada"));
        colDuracion.setPrefWidth(85);

        TableColumn<ResultadoBusqueda, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaPublicacion"));
        colFecha.setPrefWidth(85);

        tabla.getColumns().addAll(List.of(
                colSim, colRel, colObjeto, colLote, colTipo, colCpv, colOrg, colImporte, colVe, colDuracion, colFecha
        ));
        return tabla;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
