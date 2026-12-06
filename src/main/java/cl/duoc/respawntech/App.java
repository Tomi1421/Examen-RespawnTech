package cl.duoc.respawntech;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/respawntech/view/main-view.fxml"));
        stage.setTitle("RespawnTech — Servicio Técnico Gamer");
        stage.setScene(new Scene(loader.load()));
        stage.show();
    }
}
