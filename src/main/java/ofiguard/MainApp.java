package ofiguard;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Parent;
import java.io.PrintWriter;
import java.io.FileNotFoundException;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/ofiguard/views/Login.fxml"));
            Scene scene = new Scene(root, 1336, 768);
            primaryStage.setTitle("OfiGuard - Iniciar Sesión");
            primaryStage.setScene(scene);
            primaryStage.show();
            primaryStage.setResizable(false);
        } catch (Exception e) {
            // Guarda el error en archivo para que puedas verlo si falla
            try (PrintWriter out = new PrintWriter("error_log.txt")) {
                e.printStackTrace(out);
            } catch (FileNotFoundException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        try {
            launch(args);
        } catch (Exception e) {
            try (PrintWriter out = new PrintWriter("error_log.txt")) {
                e.printStackTrace(out);
            } catch (FileNotFoundException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            System.exit(1);
        }
    }

}
