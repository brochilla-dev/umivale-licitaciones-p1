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
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

/**
 * Interfaz gráfica de escritorio en JavaFX para el buscador de licitaciones de UMivale (Proyecto I).
 * Solo gestiona la vista y los eventos de usuario; toda la lógica de cálculo vive en SimilitudService.
 */
public class MainApp extends Application {

    // Etiquetas de los orígenes de datos seleccionables desde la barra superior
    private static final String FUENTE_MOCK = "Muestra local (mock.csv)";
    private static final String FUENTE_PLACSP = "Corpus PLACSP público (41 casos)";

    // Opciones del desplegable de horizonte temporal
    private static final String ANIO_2024 = "Desde 2024 (defecto)";
    private static final String ANIO_2023 = "Desde 2023";
    private static final String ANIO_2022 = "Desde 2022";
    private static final String ANIO_TODOS = "Todos los años";

    // Servicios y estado visual de la ventana
    private final CsvLicitacionLoader csvLoader = new CsvLicitacionLoader(); // Cargador de archivos CSV
    private List<Licitacion> baseLicitaciones;                               // Lista de licitaciones activas en memoria
    private String nombreFuenteActiva = FUENTE_MOCK;                         // Nombre del CSV cargado actualmente
    private final SimilitudService similitudService = new SimilitudService(); // Motor de búsqueda y comparación
    private TableView<ResultadoBusqueda> tablaResultados;                    // Tabla central con resultados
    private TextArea txtDetalle;                                             // Panel inferior con la justificación
    private Label lblEstado;                                                 // Barra inferior de estado y avisos

    @Override
    public void start(Stage stage) {
        // 1. Al arrancar, cargamos por defecto la muestra local de 20 licitaciones (mock.csv)
        cargarDatosDesdeRecurso("/data/mock.csv", FUENTE_MOCK);

        // 2. Barra superior con el título, el selector de origen CSV y el botón para cargar archivo externo
        Label lblTitulo = new Label("Buscador de Licitaciones Comparables · UMivale (Proyecto I)");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<String> cmbFuente = new ComboBox<>();
        cmbFuente.getItems().addAll(FUENTE_MOCK, FUENTE_PLACSP);
        cmbFuente.setValue(FUENTE_MOCK);

        Button btnCargarCsv = new Button("Cargar CSV...");
        HBox barraTitulo = new HBox(10, lblTitulo, new javafx.scene.layout.Region(), new Label("Origen:"), cmbFuente, btnCargarCsv);
        // La región intermedia empuja el selector de origen hacia la derecha
        HBox.setHgrow(barraTitulo.getChildren().get(1), Priority.ALWAYS);
        barraTitulo.setAlignment(Pos.CENTER_LEFT);

        // 3. Campos de entrada de búsqueda (texto libre, VE opcional, tipo de contrato, horizonte y botones)
        TextField txtConsulta = new TextField();
        txtConsulta.setPromptText("Describe el servicio (ej. soporte a usuarios y puestos de trabajo)...");
        HBox.setHgrow(txtConsulta, Priority.ALWAYS); // El campo de texto ocupa todo el ancho sobrante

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
        btnBuscar.setDefaultButton(true); // Permite lanzar la búsqueda pulsando la tecla Enter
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

        // Agrupamos título y barra de búsqueda en el panel superior
        VBox panelSuperior = new VBox(10, barraTitulo, barraBusqueda);
        panelSuperior.setPadding(new Insets(15));
        panelSuperior.setStyle("-fx-background-color: #F4F6F8; -fx-border-color: #D0D7DE; -fx-border-width: 0 0 1 0;");

        // 4. Tabla central de resultados
        tablaResultados = construirTabla();

        // 5. Panel inferior con la justificación en lenguaje claro de la fila seleccionada
        Label lblDetalleTitulo = new Label("Justificación de similitud y ficha resumida:");
        lblDetalleTitulo.setStyle("-fx-font-weight: bold;");

        txtDetalle = new TextArea("Selecciona una licitación en la tabla para ver por qué se considera comparable.");
        txtDetalle.setEditable(false); // Solo lectura para evitar que el usuario edite la ficha por error
        txtDetalle.setWrapText(true);
        txtDetalle.setPrefRowCount(5);

        // Cada vez que cambia la fila seleccionada en la tabla, actualizamos la ficha inferior
        tablaResultados.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            mostrarDetalle(seleccionado);
        });

        // Barra inferior de estado con el resumen de datos cargados o resultados encontrados
        lblEstado = new Label(mensajeEstadoInicial());
        lblEstado.setPadding(new Insets(6, 0, 0, 0));

        VBox panelInferior = new VBox(6, lblDetalleTitulo, txtDetalle, lblEstado);
        panelInferior.setPadding(new Insets(10, 15, 12, 15));
        panelInferior.setStyle("-fx-background-color: #F9FAFB; -fx-border-color: #D0D7DE; -fx-border-width: 1 0 0 0;");

        // 6. Eventos de los botones y desplegables
        btnBuscar.setOnAction(e -> ejecutarBusqueda(
                txtConsulta.getText(),
                txtVeRef.getText(),
                cmbTipoContrato.getValue(),
                cmbAnioMinimo.getValue()
        ));

        // Botón Limpiar: restablece todos los filtros por defecto y vacía la tabla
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

        // Selector de origen: cambia entre la muestra de 20 filas y el corpus PLACSP de 41 casos
        cmbFuente.setOnAction(e -> {
            String seleccion = cmbFuente.getValue();
            if (FUENTE_MOCK.equals(seleccion)) {
                cargarDatosDesdeRecurso("/data/mock.csv", FUENTE_MOCK);
            } else if (FUENTE_PLACSP.equals(seleccion)) {
                cargarDatosDesdeRecurso("/data/corpus_placsp.csv", FUENTE_PLACSP);
            }
            tablaResultados.setItems(FXCollections.observableArrayList());
            txtDetalle.setText("Selecciona una licitación en la tabla para ver por qué se considera comparable.");
            lblEstado.setText(mensajeEstadoInicial());
        });

        // Botón Cargar CSV...: abre el explorador de archivos del sistema para cargar cualquier CSV local
        btnCargarCsv.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Seleccionar archivo CSV de licitaciones");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos CSV (*.csv)", "*.csv"));
            File archivo = chooser.showOpenDialog(stage);
            if (archivo != null) {
                try {
                    baseLicitaciones = csvLoader.cargarDesdeArchivo(archivo.toPath());
                    nombreFuenteActiva = archivo.getName();
                    tablaResultados.setItems(FXCollections.observableArrayList());
                    txtDetalle.setText("CSV cargado correctamente. Introduce una búsqueda arriba.");
                    lblEstado.setText(mensajeEstadoInicial());
                } catch (Exception ex) {
                    lblEstado.setText("Error cargando CSV externo: " + ex.getMessage());
                }
            }
        });

        // 7. Montamos la escena principal (BorderPane: arriba búsqueda, centro tabla, abajo ficha)
        BorderPane root = new BorderPane();
        root.setTop(panelSuperior);
        root.setCenter(tablaResultados);
        root.setBottom(panelInferior);

        Scene scene = new Scene(root, 1280, 700);
        stage.setTitle("UMivale · Comparador de Licitaciones (Proyecto I · Entrega)");
        stage.setScene(scene);
        stage.show();
    }

    // Construye el mensaje inicial de la barra de estado inferior
    private String mensajeEstadoInicial() {
        return "Origen activo: " + nombreFuenteActiva + " (" + baseLicitaciones.size()
                + " licitaciones · horizonte configurable desde "
                + similitudService.getAnioMinimo() + ").";
    }

    // Traduce la opción elegida en el combo de horizonte al año mínimo numérico (0 = sin límite)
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

    // Carga en memoria un CSV empaquetado en resources capturando errores para no cerrar la app
    private void cargarDatosDesdeRecurso(String rutaRecurso, String etiquetaFuente) {
        try {
            baseLicitaciones = csvLoader.cargarDesdeRecurso(rutaRecurso);
            nombreFuenteActiva = etiquetaFuente;
        } catch (Exception e) {
            baseLicitaciones = List.of();
            nombreFuenteActiva = etiquetaFuente + " (error)";
            System.err.println("Error cargando " + rutaRecurso + ": " + e.getMessage());
        }
    }

    /**
     * Valida las entradas del usuario, llama a SimilitudService y actualiza la tabla y la barra de estado.
     */
    private void ejecutarBusqueda(String consulta, String veRefTexto, String tipoContrato, String seleccionHorizonte) {
        // Comprobamos que haya texto de consulta antes de buscar
        if (consulta == null || consulta.trim().isEmpty()) {
            lblEstado.setText("Aviso: Introduce una descripción libre del servicio antes de buscar.");
            tablaResultados.setItems(FXCollections.observableArrayList());
            txtDetalle.setText("Introduce una descripción libre del servicio para obtener resultados comparables.");
            return;
        }

        // Si el usuario escribió algo en VE (€), validamos que sea un número positivo
        Double veRef = Licitacion.parsearDouble(veRefTexto);
        if (veRefTexto != null && !veRefTexto.trim().isEmpty() && veRef == null) {
            lblEstado.setText("Aviso: El Valor Estimado (VE) debe ser un número positivo (ej. 150000).");
            return;
        }

        // Configuramos el horizonte temporal elegido en el servicio de similitud
        int anioMinimo = resolverAnioMinimo(seleccionHorizonte);
        similitudService.setAnioMinimo(anioMinimo);
        String etiquetaHorizonte = (anioMinimo > 0) ? ("desde " + anioMinimo) : "todos los años";
        String etiquetaVe = (veRef != null) ? (" · VE ref.: " + String.format("%.0f €", veRef)) : "";

        // Ejecutamos el motor de similitud (sin CPV de referencia fijo desde la barra simple)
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
            // Regla P-02: si se elige "Todos", avisamos expresamente de que no se afirma comparabilidad entre tipos
            String avisoTodos = "Todos".equalsIgnoreCase(tipoContrato)
                    ? " (Aviso: 'Todos' muestra distintos tipos sin afirmar comparabilidad entre ellos)"
                    : "";
            lblEstado.setText("Encontradas " + resultados.size() + " licitaciones (" + relevantes
                    + " relevantes, " + menosParecidas + " menos parecidas) · Tipo: " + tipoContrato
                    + " · Horizonte: " + etiquetaHorizonte + etiquetaVe + "." + avisoTodos);
            // Seleccionamos automáticamente la primera fila para mostrar su justificación abajo
            tablaResultados.getSelectionModel().selectFirst();
        }
    }

    /**
     * Muestra en el cuadro de texto inferior todos los detalles y la explicación de la fila elegida.
     */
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

    /**
     * Crea y configura las 11 columnas de la tabla central enlazándolas con los getters de ResultadoBusqueda.
     */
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
        // Inicia el ciclo de vida de JavaFX (llama automáticamente a start(Stage))
        launch(args);
    }
}
