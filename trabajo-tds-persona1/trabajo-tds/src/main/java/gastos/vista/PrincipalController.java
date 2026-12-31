package gastos.vista;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class PrincipalController {
    @FXML private BorderPane raiz;

    @FXML private void initialize() { verGastos(); }

    // Sustituir cada Label por la carga del FXML de su pantalla
    @FXML private void verGastos() { cargarVista("/gastos/gastos.fxml"); }
    @FXML private void verGraficos() { mostrar("Gráficos"); } //Cambiar esto por un graficos.fxml con cargarVista
    @FXML private void verCalendario() { mostrar("Calendario"); }
    @FXML private void verAlertas() { mostrar("Alertas"); }

    private void cargarVista(String rutaFxml) {
        try {
            raiz.setCenter(FXMLLoader.load(getClass().getResource(rutaFxml)));
        } catch (IOException e) {
            mostrar("Error cargando vista");
        }
    }

    private void mostrar(String texto) { raiz.setCenter(new Label(texto)); }
}
