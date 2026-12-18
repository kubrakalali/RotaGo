package acenta.ui;

import acenta.ds.MyStack;
import acenta.util.DataStore;
import acenta.util.Logger;
import acenta.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainMenuController {

    @FXML private StackPane rootPane;
    @FXML private Button btnKullaniciYonetimi; 
    @FXML private Button btnKuponYonetimi;
    @FXML private Button btnCikis;

    @FXML
    public void initialize() {
        if (!SessionManager.getInstance().isLoggedIn()) {
            handleCikis(null);
            return;
        }

        boolean isAdmin = SessionManager.getInstance().isAdmin();

        if (btnKullaniciYonetimi != null) {
            btnKullaniciYonetimi.setVisible(isAdmin);
            btnKullaniciYonetimi.setManaged(isAdmin);
        }
        
        if (btnKuponYonetimi != null) {
            btnKuponYonetimi.setVisible(isAdmin);
            btnKuponYonetimi.setManaged(isAdmin);
        }
    }

    @FXML
    public void handleKullaniciYonetimi(ActionEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "Kullanici", "RotaGo Seyahat Acentesi - Kullanıcı Yönetimi");
    }

    @FXML
    public void handleTurIslemleri(ActionEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "Tour", "RotaGo Seyahat Acentesi - Turlar");
    }
    
    @FXML
    public void handleTurlar(ActionEvent event) {
        handleTurIslemleri(event);
    }

    @FXML
    public void handleRezervasyonlarim(ActionEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "Booking", "RotaGo Seyahat Acentesi - Rezervasyonlar");
    }
    
    @FXML
    public void handleRezervasyonlar(ActionEvent event) {
        handleRezervasyonlarim(event);
    }
    
    @FXML
    public void handleProfil(ActionEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "Profile", "RotaGo Seyahat Acentesi - Profil");
    }
    
    @FXML
    public void handleKuponEkle(ActionEvent event) {
        if (!SessionManager.getInstance().isAdmin()) {
            showAlert("Hata", "Kupon tanımlama işlemi yalnızca yöneticiye açıktır.");
            return;
        }
        TextInputDialog codeDialog = new TextInputDialog();
        codeDialog.setTitle("Kupon Yönetimi");
        codeDialog.setHeaderText("Yeni indirim kuponu oluştur");
        codeDialog.setContentText("Kupon kodu (ör. ROTAGO20):");
        codeDialog.showAndWait().ifPresent(rawCode -> {
            String code = rawCode.trim().toUpperCase(java.util.Locale.ROOT);
            if (!code.matches("[A-Z0-9_-]{4,20}")) {
                showAlert("Uyarı", "Kupon kodu 4-20 karakter olmalı; harf, rakam, - ve _ kullanın.");
                return;
            }
            TextInputDialog percentDialog = new TextInputDialog("10");
            percentDialog.setTitle("Kupon İndirimi");
            percentDialog.setHeaderText(code + " kuponunun indirim oranı");
            percentDialog.setContentText("İndirim yüzdesi (1-90):");
            percentDialog.showAndWait().ifPresent(rawPercent -> {
                try {
                    int percent = Integer.parseInt(rawPercent.trim());
                    if (percent < 1 || percent > 90) {
                        showAlert("Uyarı", "İndirim oranı 1 ile 90 arasında olmalıdır.");
                        return;
                    }
                    MyStack<String> stack = DataStore.getInstance().kuponStack;
                    if (stack == null) {
                        showAlert("Hata", "Kupon sistemi başlatılamadı.");
                        return;
                    }
                    String storedCoupon = code + "|" + percent;
                    boolean duplicate = stack.snapshot().stream().anyMatch(item ->
                        item != null && item.split("\\|", 2)[0].trim().equalsIgnoreCase(code));
                    if (duplicate) {
                        showAlert("Uyarı", "Bu kupon kodu zaten tanımlı.");
                        return;
                    }
                    stack.push(storedCoupon);
                    if (!DataStore.getInstance().saveData()) {
                        stack.pop();
                        showAlert("Hata", "Kupon kaydedilemedi. Lütfen tekrar deneyin.");
                        return;
                    }
                    Logger.log("Kupon tanımlandı: " + storedCoupon);
                    showAlert("Başarılı", code + " kuponu %" + percent + " indirimle kaydedildi.");
                } catch (NumberFormatException ex) {
                    showAlert("Uyarı", "Lütfen indirim oranını sayı olarak girin.");
                }
            });
        });
    }

    @FXML
    public void handleCikis(ActionEvent event) {
        SessionManager.getInstance().logout();
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "Login", "ROTAGO Seyahat Acentesi - Giriş");
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(title.equals("Hata") ? Alert.AlertType.ERROR : 
                               (title.equals("Uyarı") ? Alert.AlertType.WARNING : Alert.AlertType.INFORMATION));
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}