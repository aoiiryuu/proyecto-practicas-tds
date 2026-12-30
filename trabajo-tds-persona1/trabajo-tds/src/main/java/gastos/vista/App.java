package gastos.vista;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override public void start(Stage stage) throws Exception {
        Parent raiz = FXMLLoader.load(getClass().getResource("/gastos/principal.fxml"));
        stage.setScene(new Scene(raiz, 900, 600));
        stage.setTitle("Gestión de Gastos");
        stage.show();
    }
    public static void main(String[] args) { launch(args); }
}
