package org.example.view;

import javafx.application.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.scene.control.cell.*;
import org.example.controller.*;
import org.example.model.*;
import java.util.*;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        TabPane tabPane = new TabPane();

        Tab tabLibros    = new Tab("📚 Libros");
        Tab tabUsuarios  = new Tab("👤 Usuarios");
        Tab tabPrestamos = new Tab("🔖 Préstamos");
        Tab tabInformes  = new Tab("📊 Informes");

        tabLibros.setClosable(false);
        tabUsuarios.setClosable(false);
        tabPrestamos.setClosable(false);
        tabInformes.setClosable(false);

        // primero asignamos el contenido y luego añadimos — solo una vez
        tabLibros.setContent(construirTabLibros());
        tabUsuarios.setContent(construirTabUsuarios());
        tabPrestamos.setContent(construirTabPrestamos());
        tabInformes.setContent(construirTabInformes());

        tabPane.getTabs().addAll(tabLibros, tabUsuarios, tabPrestamos, tabInformes);

        Scene scene = new Scene(tabPane, 900, 600);
        stage.setTitle("Biblioteca Escolar — Manga");
        stage.setScene(scene);
        stage.show();
    }

    // cada método construye el contenido de su pestaña
    // de momento devuelven un placeholder — los rellenamos luego
    private VBox construirTabLibros() {

        // ── TABLA ──────────────────────────────────────────────
        TableView<Libro> tabla = new TableView<>();
        tabla.setMaxWidth(Double.MAX_VALUE);
        tabla.setMaxHeight(Double.MAX_VALUE);

        TableColumn<Libro, Integer> colId   = new TableColumn<>("ID");
        TableColumn<Libro, String>  colTit  = new TableColumn<>("Título");
        TableColumn<Libro, String>  colAut  = new TableColumn<>("Autor");
        TableColumn<Libro, String>  colGen  = new TableColumn<>("Género");
        TableColumn<Libro, Integer> colAnio = new TableColumn<>("Año");
        TableColumn<Libro, String>  colDisp = new TableColumn<>("Disponible");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTit.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colAut.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colGen.setCellValueFactory(new PropertyValueFactory<>("genero"));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anioPublicacion"));

        // disponible es boolean — lo convertimos a Sí/No para mostrarlo
        colDisp.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().isDisponible() ? "✅ Sí" : "❌ No"
                )
        );

        tabla.getColumns().addAll(colId, colTit, colAut, colGen, colAnio, colDisp);

        // ── BUSCADOR ───────────────────────────────────────────
        TextField campBuscar = new TextField();
        campBuscar.setPromptText("Buscar por título o autor...");
        campBuscar.setMaxWidth(Double.MAX_VALUE);

        // ── FORMULARIO ─────────────────────────────────────────
        TextField campTitulo = new TextField();
        TextField campAutor  = new TextField();
        TextField campGenero = new TextField();
        TextField campAnio   = new TextField();

        campTitulo.setPromptText("Título");
        campAutor.setPromptText("Autor");
        campGenero.setPromptText("Género");
        campAnio.setPromptText("Año");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Título:"),  0, 0); form.add(campTitulo, 1, 0);
        form.add(new Label("Autor:"),   0, 1); form.add(campAutor,  1, 1);
        form.add(new Label("Género:"),  0, 2); form.add(campGenero, 1, 2);
        form.add(new Label("Año:"),     0, 3); form.add(campAnio,   1, 3);

        // ── BOTONES ────────────────────────────────────────────
        Button btnInsertar   = new Button("Insertar");
        Button btnActualizar = new Button("Actualizar");
        Button btnEliminar   = new Button("Eliminar");

        HBox botones = new HBox(10, btnInsertar, btnActualizar, btnEliminar);

        // ── CONTROLADOR ────────────────────────────────────────
        LibroController controller = new LibroController();

        // carga inicial de la tabla
        ObservableList<Libro> listaLibros = FXCollections.observableArrayList(controller.obtenerLibros());
        FilteredList<Libro> listaFiltrada = new FilteredList<>(listaLibros, p -> true);
        tabla.setItems(listaFiltrada);

        // autocompleta el formulario al seleccionar una fila
        tabla.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        campTitulo.setText(seleccionado.getTitulo());
                        campAutor.setText(seleccionado.getAutor());
                        campGenero.setText(seleccionado.getGenero());
                        campAnio.setText(String.valueOf(seleccionado.getAnioPublicacion()));
                    }
                }
        );

        // filtro en tiempo real por título o autor
        campBuscar.textProperty().addListener((obs, anterior, nuevo) ->
                listaFiltrada.setPredicate(libro -> {
                    if (nuevo == null || nuevo.isEmpty()) return true;
                    String filtro = nuevo.toLowerCase();
                    return libro.getTitulo().toLowerCase().contains(filtro)
                            || libro.getAutor().toLowerCase().contains(filtro);
                })
        );

        // INSERT
        btnInsertar.setOnAction(e -> {
            if (campTitulo.getText().isEmpty() || campAutor.getText().isEmpty()) {
                mostrarError("Título y autor son obligatorios");
                return;
            }
            try {
                controller.insertar(campTitulo.getText(), campAutor.getText(),
                        campGenero.getText(), Integer.parseInt(campAnio.getText()));
                listaLibros.setAll(controller.obtenerLibros());
                limpiarCampos(campTitulo, campAutor, campGenero, campAnio);
            } catch (NumberFormatException ex) {
                mostrarError("El año debe ser un número");
            }
        });

        // UPDATE
        btnActualizar.setOnAction(e -> {
            Libro seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) { mostrarError("Selecciona un libro de la tabla"); return; }
            try {
                controller.actualizar(seleccionado.getId(), campTitulo.getText(),
                        campAutor.getText(), campGenero.getText(),
                        Integer.parseInt(campAnio.getText()));
                listaLibros.setAll(controller.obtenerLibros());
                limpiarCampos(campTitulo, campAutor, campGenero, campAnio);
            } catch (NumberFormatException ex) {
                mostrarError("El año debe ser un número");
            }
        });

        // DELETE
        btnEliminar.setOnAction(e -> {
            Libro seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) { mostrarError("Selecciona un libro de la tabla"); return; }
            controller.eliminar(seleccionado.getId());
            listaLibros.setAll(controller.obtenerLibros());
            limpiarCampos(campTitulo, campAutor, campGenero, campAnio);
        });

        // ── LAYOUT FINAL ───────────────────────────────────────
        VBox root = new VBox(10, campBuscar, tabla, form, botones);
        root.setPadding(new Insets(10));
        VBox.setVgrow(tabla, Priority.ALWAYS);
        return root;
    }

    private VBox construirTabUsuarios() {

        // ── TABLA ──────────────────────────────────────────────
        TableView<Usuario> tabla = new TableView<>();
        tabla.setMaxWidth(Double.MAX_VALUE);
        tabla.setMaxHeight(Double.MAX_VALUE);

        TableColumn<Usuario, Integer> colId     = new TableColumn<>("ID");
        TableColumn<Usuario, String>  colNombre = new TableColumn<>("Nombre");
        TableColumn<Usuario, String>  colEmail  = new TableColumn<>("Email");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        tabla.getColumns().addAll(colId, colNombre, colEmail);

        // ── FORMULARIO ─────────────────────────────────────────
        TextField campNombre = new TextField();
        TextField campEmail  = new TextField();

        campNombre.setPromptText("Nombre");
        campEmail.setPromptText("Email");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Nombre:"), 0, 0); form.add(campNombre, 1, 0);
        form.add(new Label("Email:"),  0, 1); form.add(campEmail,  1, 1);

        // ── BOTONES ────────────────────────────────────────────
        Button btnInsertar   = new Button("Insertar");
        Button btnActualizar = new Button("Actualizar");
        Button btnEliminar   = new Button("Eliminar");

        HBox botones = new HBox(10, btnInsertar, btnActualizar, btnEliminar);

        // ── CONTROLADOR ────────────────────────────────────────
        UsuarioController controller = new UsuarioController();

        ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList(controller.obtenerUsuarios());
        tabla.setItems(listaUsuarios);

        // autocompleta el formulario al seleccionar una fila
        tabla.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        campNombre.setText(seleccionado.getNombre());
                        campEmail.setText(seleccionado.getEmail());
                    }
                }
        );

        // INSERT
        btnInsertar.setOnAction(e -> {
            if (campNombre.getText().isEmpty()) {
                mostrarError("El nombre es obligatorio");
                return;
            }
            controller.insertar(campNombre.getText(), campEmail.getText());
            listaUsuarios.setAll(controller.obtenerUsuarios());
            limpiarCampos(campNombre, campEmail);
        });

        // UPDATE
        btnActualizar.setOnAction(e -> {
            Usuario seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) { mostrarError("Selecciona un usuario de la tabla"); return; }
            controller.actualizar(seleccionado.getId(), campNombre.getText(), campEmail.getText());
            listaUsuarios.setAll(controller.obtenerUsuarios());
            limpiarCampos(campNombre, campEmail);
        });

        // DELETE
        btnEliminar.setOnAction(e -> {
            Usuario seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) { mostrarError("Selecciona un usuario de la tabla"); return; }
            controller.eliminar(seleccionado.getId());
            listaUsuarios.setAll(controller.obtenerUsuarios());
            limpiarCampos(campNombre, campEmail);
        });

        // ── LAYOUT FINAL ───────────────────────────────────────
        VBox root = new VBox(10, tabla, form, botones);
        root.setPadding(new Insets(10));
        VBox.setVgrow(tabla, Priority.ALWAYS);
        return root;
    }

    private VBox construirTabPrestamos() {

        // ── TABLA DE PRÉSTAMOS ACTIVOS ─────────────────────────
        TableView<String[]> tabla = new TableView<>();
        tabla.setMaxWidth(Double.MAX_VALUE);
        tabla.setMaxHeight(Double.MAX_VALUE);

        TableColumn<String[], String> colId     = new TableColumn<>("ID");
        TableColumn<String[], String> colLibro  = new TableColumn<>("Libro");
        TableColumn<String[], String> colUsuario = new TableColumn<>("Usuario");
        TableColumn<String[], String> colFecha  = new TableColumn<>("Fecha préstamo");

        // cada columna coge su posición del array de Strings
        colId.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[0]));
        colLibro.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[1]));
        colUsuario.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[2]));
        colFecha.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[3]));

        tabla.getColumns().addAll(colId, colLibro, colUsuario, colFecha);

        // ── FORMULARIO PARA NUEVO PRÉSTAMO ─────────────────────
        // ComboBox para elegir libro y usuario disponibles
        ComboBox<String> comboLibro   = new ComboBox<>();
        ComboBox<String> comboUsuario = new ComboBox<>();

        comboLibro.setPromptText("Selecciona un libro disponible");
        comboUsuario.setPromptText("Selecciona un usuario");
        comboLibro.setMaxWidth(Double.MAX_VALUE);
        comboUsuario.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Libro:"),   0, 0); form.add(comboLibro,   1, 0);
        form.add(new Label("Usuario:"), 0, 1); form.add(comboUsuario, 1, 1);

        // ── BOTONES ────────────────────────────────────────────
        Button btnPrestar  = new Button("Prestar");
        Button btnDevolver = new Button("Devolver seleccionado");

        HBox botones = new HBox(10, btnPrestar, btnDevolver);

        // ── CONTROLADORES ──────────────────────────────────────
        PrestamoController prestamoController = new PrestamoController();
        LibroController    libroController    = new LibroController();
        UsuarioController  usuarioController  = new UsuarioController();

        // listas para mapear nombre → id en los ComboBox
        Map<String, Integer> mapaLibros   = new LinkedHashMap<>();
        Map<String, Integer> mapaUsuarios = new LinkedHashMap<>();

        // método local para recargar todo
        Runnable recargar = () -> {
            // recarga la tabla de préstamos activos
            tabla.getItems().setAll(prestamoController.obtenerPrestamosDetalle());

            // recarga el ComboBox de libros — solo los disponibles
            mapaLibros.clear();
            comboLibro.getItems().clear();
            libroController.obtenerLibros().stream()
                    .filter(Libro::isDisponible)
                    .forEach(l -> {
                        mapaLibros.put(l.getTitulo(), l.getId());
                        comboLibro.getItems().add(l.getTitulo());
                    });

            // recarga el ComboBox de usuarios
            mapaUsuarios.clear();
            comboUsuario.getItems().clear();
            usuarioController.obtenerUsuarios().forEach(u -> {
                mapaUsuarios.put(u.getNombre(), u.getId());
                comboUsuario.getItems().add(u.getNombre());
            });
        };

        // carga inicial
        recargar.run();

        // PRESTAR — coge el libro y usuario seleccionados en los ComboBox
        btnPrestar.setOnAction(e -> {
            String libroSel   = comboLibro.getValue();
            String usuarioSel = comboUsuario.getValue();

            if (libroSel == null || usuarioSel == null) {
                mostrarError("Selecciona un libro y un usuario");
                return;
            }

            prestamoController.prestar(mapaLibros.get(libroSel), mapaUsuarios.get(usuarioSel));
            recargar.run();
            comboLibro.setValue(null);
            comboUsuario.setValue(null);
        });

        // DEVOLVER — coge el préstamo seleccionado en la tabla
        btnDevolver.setOnAction(e -> {
            String[] seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mostrarError("Selecciona un préstamo de la tabla");
                return;
            }

            int idPrestamo = Integer.parseInt(seleccionado[0]);
            // buscamos el id del libro directamente por su título en la base de datos
            int idLibro = libroController.obtenerIdPorTitulo(seleccionado[1]);

            if (idLibro == -1) {
                mostrarError("No se pudo identificar el libro");
                return;
            }

            prestamoController.devolver(idPrestamo, idLibro);
            recargar.run();
        });

        // ── LAYOUT FINAL ───────────────────────────────────────
        VBox root = new VBox(10, tabla, form, botones);
        root.setPadding(new Insets(10));
        VBox.setVgrow(tabla, Priority.ALWAYS);
        return root;
    }

    public static void main(String[] args) {
        launch();
    }

    // muestra un Alert de error con el mensaje indicado
    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // limpia los campos del formulario
    private void limpiarCampos(TextField... campos) {
        for (TextField campo : campos) campo.setText("");
    }
    private VBox construirTabInformes() {

        PrestamoController controller = new PrestamoController();

        // ── INFORME 1 — libros más prestados ───────────────────
        TableView<String[]> tablaLibros = new TableView<>();
        TableColumn<String[], String> colTitulo = new TableColumn<>("Título");
        TableColumn<String[], String> colAutor  = new TableColumn<>("Autor");
        TableColumn<String[], String> colVeces  = new TableColumn<>("Veces prestado");

        colTitulo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[0]));
        colAutor.setCellValueFactory(d  -> new javafx.beans.property.SimpleStringProperty(d.getValue()[1]));
        colVeces.setCellValueFactory(d  -> new javafx.beans.property.SimpleStringProperty(d.getValue()[2]));

        tablaLibros.getColumns().addAll(colTitulo, colAutor, colVeces);
        tablaLibros.setMaxWidth(Double.MAX_VALUE);

        // ── INFORME 2 — préstamos por autor ────────────────────
        TableView<String[]> tablaAutores = new TableView<>();
        TableColumn<String[], String> colNombreAutor = new TableColumn<>("Autor");
        TableColumn<String[], String> colTotal       = new TableColumn<>("Total préstamos");

        colNombreAutor.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[0]));
        colTotal.setCellValueFactory(d       -> new javafx.beans.property.SimpleStringProperty(d.getValue()[1]));

        tablaAutores.getColumns().addAll(colNombreAutor, colTotal);
        tablaAutores.setMaxWidth(Double.MAX_VALUE);

        // ── INFORME 3 — usuarios más activos ───────────────────
        TableView<String[]> tablaUsuarios = new TableView<>();
        TableColumn<String[], String> colNombreUsuario = new TableColumn<>("Usuario");
        TableColumn<String[], String> colPrestamos     = new TableColumn<>("Total préstamos");

        colNombreUsuario.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[0]));
        colPrestamos.setCellValueFactory(d     -> new javafx.beans.property.SimpleStringProperty(d.getValue()[1]));

        tablaUsuarios.getColumns().addAll(colNombreUsuario, colPrestamos);
        tablaUsuarios.setMaxWidth(Double.MAX_VALUE);

        // ── BOTÓN ACTUALIZAR ───────────────────────────────────
        Button btnActualizar = new Button("🔄 Actualizar informes");
        btnActualizar.setMaxWidth(Double.MAX_VALUE);

        btnActualizar.setOnAction(e -> {
            tablaLibros.getItems().setAll(controller.librosMasPrestados());
            tablaAutores.getItems().setAll(controller.prestamosPorAutor());
            tablaUsuarios.getItems().setAll(controller.usuariosMasActivos());
        });

        // carga inicial
        tablaLibros.getItems().setAll(controller.librosMasPrestados());
        tablaAutores.getItems().setAll(controller.prestamosPorAutor());
        tablaUsuarios.getItems().setAll(controller.usuariosMasActivos());

        // ── LAYOUT FINAL ───────────────────────────────────────
        VBox root = new VBox(15,
                new Label("📚 Top 5 libros más prestados"), tablaLibros,
                new Label("✍️ Préstamos por autor"),        tablaAutores,
                new Label("👤 Top 5 usuarios más activos"), tablaUsuarios,
                btnActualizar
        );
        root.setPadding(new Insets(10));
        return root;
    }
}