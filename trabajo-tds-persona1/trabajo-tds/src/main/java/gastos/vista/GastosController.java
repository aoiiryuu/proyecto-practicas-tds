package gastos.vista;

import gastos.controlador.Controlador;
import gastos.modelo.Categoria;
import gastos.modelo.FiltroGastos;
import gastos.modelo.Gasto;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class GastosController {
    private static final String[] MESES_ES = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private final Controlador controlador = Controlador.getInstancia();

    @FXML private MenuButton menuMeses;
    @FXML private MenuButton menuCategorias;
    @FXML private DatePicker dpDesde;
    @FXML private DatePicker dpHasta;
    @FXML private TableView<Gasto> tablaGastos;
    @FXML private TableColumn<Gasto, LocalDate> colFecha;
    @FXML private TableColumn<Gasto, String> colCategoria;
    @FXML private TableColumn<Gasto, Number> colCantidad;
    @FXML private Label lblResumen;

    @FXML
    private void initialize() {
        colFecha.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getFecha()));
        colCategoria.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoria().getNombre()));
        colCantidad.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getCantidad()));
        colCantidad.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number val, boolean empty) {
                super.updateItem(val, empty);
                setText(empty || val == null ? null : String.format("%.2f €", val.doubleValue()));
            }
        });
        tablaGastos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        for (int i = 0; i < MESES_ES.length; i++) {
            CheckMenuItem item = new CheckMenuItem(MESES_ES[i]);
            item.setUserData(Month.of(i + 1));
            item.setOnAction(e -> actualizarTextoMenu(menuMeses, "Todos"));
            menuMeses.getItems().add(item);
        }

        recargarCategorias();
        aplicarFiltros();
    }

    private void recargarCategorias() {
        Set<String> seleccionadas = new HashSet<>();
        for (MenuItem mi : menuCategorias.getItems()) {
            if (mi instanceof CheckMenuItem cmi && cmi.isSelected()) {
                seleccionadas.add(cmi.getText().toLowerCase());
            }
        }
        menuCategorias.getItems().clear();
        for (Categoria cat : controlador.getCategorias()) {
            CheckMenuItem item = new CheckMenuItem(cat.getNombre());
            item.setUserData(cat);
            if (seleccionadas.contains(cat.getNombre().toLowerCase())) {
                item.setSelected(true);
            }
            item.setOnAction(e -> actualizarTextoMenu(menuCategorias, "Todas"));
            menuCategorias.getItems().add(item);
        }
        actualizarTextoMenu(menuCategorias, "Todas");
    }

    private void actualizarTextoMenu(MenuButton menu, String textoVacio) {
        List<String> marcadas = new ArrayList<>();
        for (MenuItem mi : menu.getItems()) {
            if (mi instanceof CheckMenuItem cmi && cmi.isSelected()) {
                marcadas.add(cmi.getText());
            }
        }
        if (marcadas.isEmpty()) {
            menu.setText(textoVacio);
        } else if (marcadas.size() == 1) {
            menu.setText(marcadas.get(0));
        } else {
            menu.setText(marcadas.size() + " selec.");
        }
    }

    @FXML
    private void aplicarFiltros() {
        try {
            FiltroGastos filtro = new FiltroGastos();
            List<Month> meses = new ArrayList<>();
            for (MenuItem mi : menuMeses.getItems()) {
                if (mi instanceof CheckMenuItem cmi && cmi.isSelected()) {
                    meses.add((Month) cmi.getUserData());
                }
            }
            List<Categoria> categorias = new ArrayList<>();
            for (MenuItem mi : menuCategorias.getItems()) {
                if (mi instanceof CheckMenuItem cmi && cmi.isSelected()) {
                    categorias.add((Categoria) cmi.getUserData());
                }
            }
            filtro.porMeses(meses)
                  .porCategorias(categorias)
                  .desde(dpDesde.getValue())
                  .hasta(dpHasta.getValue());

            List<Gasto> resultado = controlador.filtrarGastos(filtro);
            tablaGastos.setItems(FXCollections.observableArrayList(resultado));
            double total = resultado.stream().mapToDouble(Gasto::getCantidad).sum();
            lblResumen.setText(String.format("%d gasto(s) | Total: %.2f €", resultado.size(), total));
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void limpiarFiltros() {
        for (MenuItem mi : menuMeses.getItems()) {
            if (mi instanceof CheckMenuItem cmi) cmi.setSelected(false);
        }
        for (MenuItem mi : menuCategorias.getItems()) {
            if (mi instanceof CheckMenuItem cmi) cmi.setSelected(false);
        }
        dpDesde.setValue(null);
        dpHasta.setValue(null);
        actualizarTextoMenu(menuMeses, "Todos");
        actualizarTextoMenu(menuCategorias, "Todas");
        aplicarFiltros();
    }

    @FXML
    private void nuevoGasto() {
        if (abrirDialogoGasto(null)) {
            recargarCategorias();
            aplicarFiltros();
        }
    }

    @FXML
    private void editarGasto() {
        Gasto seleccionado = tablaGastos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alert alerta = new Alert(AlertType.INFORMATION);
            alerta.setHeaderText(null);
            alerta.setContentText("Selecciona un gasto para editar.");
            alerta.showAndWait();
            return;
        }
        if (abrirDialogoGasto(seleccionado)) {
            recargarCategorias();
            aplicarFiltros();
        }
    }

    private boolean abrirDialogoGasto(Gasto existente) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existente == null ? "Nuevo gasto" : "Editar gasto");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField tfCantidad = new TextField();
        DatePicker dpFecha = new DatePicker(LocalDate.now());
        ComboBox<Categoria> cbCategoria = new ComboBox<>(FXCollections.observableArrayList(controlador.getCategorias()));

        if (existente != null) {
            tfCantidad.setText(String.format("%.2f", existente.getCantidad()));
            dpFecha.setValue(existente.getFecha());
            cbCategoria.setValue(existente.getCategoria());
        } else if (!cbCategoria.getItems().isEmpty()) {
            cbCategoria.getSelectionModel().selectFirst();
        }

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        grid.addRow(0, new Label("Cantidad:"), tfCantidad);
        grid.addRow(1, new Label("Fecha:"), dpFecha);
        grid.addRow(2, new Label("Categoría:"), cbCategoria);
        dialog.getDialogPane().setContent(grid);

        Button btnOk = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        btnOk.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                String texto = tfCantidad.getText().trim().replace(',', '.');
                double cantidad = Double.parseDouble(texto);
                LocalDate fecha = dpFecha.getValue();
                Categoria categoria = cbCategoria.getValue();
                if (existente == null) {
                    controlador.registrarGasto(cantidad, fecha, categoria);
                } else {
                    controlador.editarGasto(existente.getId(), cantidad, fecha, categoria);
                }
            } catch (NumberFormatException e) {
                mostrarError("Introduce una cantidad numérica válida.");
                event.consume();
            } catch (IllegalArgumentException | NullPointerException e) {
                mostrarError(e.getMessage());
                event.consume();
            }
        });

        Optional<ButtonType> res = dialog.showAndWait();
        return res.isPresent() && res.get() == ButtonType.OK;
    }

    @FXML
    private void borrarGasto() {
        Gasto seleccionado = tablaGastos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alert alerta = new Alert(AlertType.INFORMATION);
            alerta.setHeaderText(null);
            alerta.setContentText("Selecciona un gasto para borrar.");
            alerta.showAndWait();
            return;
        }
        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Borrar gasto");
        confirm.setHeaderText(null);
        confirm.setContentText(String.format("¿Borrar el gasto de %.2f € (%s) del %s?",
                seleccionado.getCantidad(), seleccionado.getCategoria().getNombre(), seleccionado.getFecha()));
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            controlador.borrarGasto(seleccionado.getId());
            aplicarFiltros();
        }
    }

    @FXML
    private void gestionarCategorias() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Gestionar categorías");
        dialog.getDialogPane().getButtonTypes().add(new ButtonType("Cerrar", ButtonData.CANCEL_CLOSE));

        ObservableList<Categoria> items = FXCollections.observableArrayList(controlador.getCategorias());
        ListView<Categoria> lista = new ListView<>(items);
        lista.setPrefHeight(220);
        lista.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Categoria c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? null : c.getNombre() + (c.esPredefinida() ? " (predefinida)" : ""));
            }
        });

        TextField tfNombre = new TextField();
        tfNombre.setPromptText("Nombre de categoría");
        lista.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) tfNombre.setText(newVal.getNombre());
        });

        Button btnCrear = new Button("Crear");
        btnCrear.setOnAction(e -> {
            try {
                controlador.crearCategoria(tfNombre.getText());
                items.setAll(controlador.getCategorias());
                tfNombre.clear();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                mostrarError(ex.getMessage());
            }
        });

        Button btnRenombrar = new Button("Renombrar");
        btnRenombrar.setOnAction(e -> {
            Categoria sel = lista.getSelectionModel().getSelectedItem();
            if (sel == null) {
                mostrarError("Selecciona una categoría para renombrar.");
                return;
            }
            try {
                controlador.renombrarCategoria(sel.getNombre(), tfNombre.getText());
                items.setAll(controlador.getCategorias());
            } catch (IllegalArgumentException | IllegalStateException ex) {
                mostrarError(ex.getMessage());
            }
        });

        Button btnBorrar = new Button("Borrar");
        btnBorrar.setOnAction(e -> {
            Categoria sel = lista.getSelectionModel().getSelectedItem();
            if (sel == null) {
                mostrarError("Selecciona una categoría para borrar.");
                return;
            }
            try {
                controlador.borrarCategoria(sel.getNombre());
                items.setAll(controlador.getCategorias());
                tfNombre.clear();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                mostrarError(ex.getMessage());
            }
        });

        HBox botones = new HBox(8, btnCrear, btnRenombrar, btnBorrar);
        VBox contenido = new VBox(8, lista, tfNombre, botones);
        contenido.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(contenido);

        dialog.showAndWait();
        recargarCategorias();
        aplicarFiltros();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
