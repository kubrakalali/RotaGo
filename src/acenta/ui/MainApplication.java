package acenta.ui;

import acenta.util.DataStore;
import acenta.util.Logger;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MainApplication extends Application {

    private DataStore dataStore;

    @Override
    public void init() throws Exception {
        this.dataStore = DataStore.getInstance(); 
        this.dataStore.syncIDs(); 
        Logger.log("Uygulama başarıyla başlatıldı.");
    }

    @Override
    public void start(Stage stage) throws IOException {
        changeScene(stage, "Login", "ROTAGO Seyahat Acentesi - Giriş");
    }

    @Override
    public void stop() throws Exception {
        if (dataStore != null) {
            dataStore.saveData(); 
        }
        Logger.log("Uygulama kapatıldı. Veriler kaydedildi.");
    }

    public static void main(String[] args) {
        launch(args);
    }
    
    public static void changeScene(Stage stage, String fxmlName, String title) {
        try {
            String fxmlPath = "/fxml/" + fxmlName + ".fxml";
            URL location = MainApplication.class.getResource(fxmlPath);

            if (location == null) {
                Logger.log("KRİTİK FXML HATASI: Kaynak bulunamadı: " + fxmlPath);
                throw new IOException("FXML Dosyası Bulunamadı: " + fxmlPath);
            }
            
            FXMLLoader fxmlLoader = new FXMLLoader(location);
            Parent root = fxmlLoader.load();
            
            Scene scene;
            if (fxmlName.equals("Login") || fxmlName.equals("Register") || fxmlName.equals("SifreSifirlama")) {
                scene = new Scene(root, 600, 800);
            } else {
                scene = new Scene(root, 1280, 850);
            }
            URL css = MainApplication.class.getResource("/styles/app.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());

            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
            stage.centerOnScreen(); 
            
        } catch (Exception e) {
            Logger.log("HATA: Sahne yüklenemedi: " + e.getMessage());
            e.printStackTrace();
            
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Hata");
            alert.setHeaderText("Sayfa Yüklenemedi");
            alert.setContentText("Hata Detayı:\n" + e.getMessage());
            alert.showAndWait();
        }
    }
}