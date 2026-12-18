package acenta.ui;

import acenta.model.Kullanici;
import acenta.persistence.KullaniciRepository;
import acenta.util.DataStore;
import acenta.util.Logger;
import acenta.util.SessionManager;
import acenta.util.SettingsManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class LoginController {

    @FXML private StackPane rootPane;
    @FXML private TextField txtEposta;
    @FXML private PasswordField txtSifre;
    @FXML private CheckBox cbBeniHatirla; 
    
    private KullaniciRepository kullaniciRepository;

    public LoginController() {
        this.kullaniciRepository = DataStore.getInstance().getKullaniciRepository();
    }

    @FXML
    public void initialize() {
        loadRememberedUser();
    }

    private void loadRememberedUser() {
        SettingsManager settings = SettingsManager.getInstance();
        String rememberedEmail = settings.getSetting("remembered_email");
        boolean rememberMeStatus = Boolean.parseBoolean(settings.getSetting("remember_me"));

        if (rememberMeStatus && rememberedEmail != null && !rememberedEmail.isEmpty()) {
            cbBeniHatirla.setSelected(true); 
        } else {
             cbBeniHatirla.setSelected(false);
        }
    }

    @FXML
    public void handleGirisYap(ActionEvent event) {
        String email = txtEposta.getText().trim();
        String password = txtSifre.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Hata", "Lütfen alanları doldurunuz.");
            return;
        }

        Kullanici bulunan = kullaniciRepository.findByEmail(email);

        if (bulunan != null && bulunan.getSifre().equals(password)) {
            if (cbBeniHatirla.isSelected()) {
                rememberUser(email);
            } else {
                clearRememberedUser();
            }
            
            SessionManager.getInstance().login(bulunan);
            Logger.log("Kullanıcı giriş yaptı: " + bulunan.getAdSoyad());
            
            Stage stage = (Stage) rootPane.getScene().getWindow();
            MainApplication.changeScene(stage, "MainMenu", "RotaGo Seyahat Acentesi - Ana Menü");
        } else {
            Logger.log("Giriş başarısız: " + email);
            showAlert("Hata", "Hatalı E-posta veya Şifre!");
        }
    }
    
    private void rememberUser(String email) {
        SettingsManager settings = SettingsManager.getInstance();
        settings.setSetting("remember_me", "true");
        settings.setSetting("remembered_email", email);
        settings.saveSettings();
    }

    private void clearRememberedUser() {
        SettingsManager settings = SettingsManager.getInstance();
        settings.setSetting("remember_me", "false");
        settings.setSetting("remembered_email", "");
        settings.saveSettings();
    }

    @FXML
    public void handleKayitSayfasi(ActionEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "Register", "RotaGo Seyahat Acentesi- Kayıt Ol");
    }

    @FXML
    public void handleSifreSifirlaSayfasi(ActionEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "SifreSifirlama", "RotaGo Seyahat Acentesi- Şifre Sıfırlama");
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(title.equals("Hata") ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}