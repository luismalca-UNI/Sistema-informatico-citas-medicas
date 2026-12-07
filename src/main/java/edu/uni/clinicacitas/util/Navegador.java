package edu.uni.clinicacitas.util;

import edu.uni.clinicacitas.HelloApplication;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
public class Navegador {
    /** Reemplaza la pantalla de la ventana que contiene a 'origen' y
     devuelve el controlador nuevo. */
    public static <T> T abrir(Node origen, String fxml, String titulo, double
            ancho, double alto)
            throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxml));
        Scene escena = new Scene(loader.load(), ancho, alto);
        Stage ventana = (Stage) origen.getScene().getWindow();
        ventana.setTitle(titulo);
        ventana.setScene(escena);
        ventana.centerOnScreen();
        return loader.getController();
    }

}
