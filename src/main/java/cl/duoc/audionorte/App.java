
package cl.duoc.audionorte;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage escenario) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(
                App.class.getResource("/cl/duoc/audionorte/hello-view.fxml")
        );

        Scene escena = new Scene(fxmlLoader.load());

        escenario.setTitle("AudioNorte | Gestión de Estudio");
        escenario.setScene(escena);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
