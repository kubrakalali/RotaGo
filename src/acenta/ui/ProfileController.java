package acenta.ui;

import acenta.model.Kullanici;
import acenta.persistence.KullaniciRepository;
import acenta.util.DataStore;
import acenta.util.Logger;
import acenta.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class ProfileController {

    @FXML private StackPane rootPane;
    @FXML private TextField txtAd;
    @FXML private TextField txtSoyad;
    @FXML private TextField txtEposta;
    @FXML private TextField txtTelefon;
    @FXML private PasswordField pwSifreYeni;
    @FXML private Label lblRezervasyonSayisi;

    private KullaniciRepository kullaniciRepository;
    private Kullanici currentUser;

    public ProfileController() {
        this.kullaniciRepository = DataStore.getInstance().getKullaniciRepository();
    }

    @FXML
    public void initialize() {
        if (txtTelefon != null) {
            txtTelefon.textProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.matches("\\d*")) {
                    txtTelefon.setText(newValue.replaceAll("[^\\d]", ""));
                }
            });
        }
        
        this.currentUser = SessionManager.getInstance().getLoggedInUser();
        
        if (currentUser != null) {
            if (txtAd != null) txtAd.setText(currentUser.getAd());
            if (txtSoyad != null) txtSoyad.setText(currentUser.getSoyad());
            if (txtEposta != null) {
                txtEposta.setText(currentUser.getEposta());
                txtEposta.setDisable(true);
            }
            if (txtTelefon != null) txtTelefon.setText(currentUser.getTelefon());
            
            if (lblRezervasyonSayisi != null) {
                lblRezervasyonSayisi.setText("📊 Toplam Rezervasyonunuz: " + currentUser.getRezervasyonSayisi());
            }
        }
    }

    @FXML
    private void handleUpdateProfil() {
        if (currentUser == null) {
            showAlert("Hata", "Oturum bilgisi bulunamadı. Lütfen tekrar giriş yapın.");
            return;
        }

        String yeniAd = txtAd.getText().trim();
        String yeniSoyad = txtSoyad.getText().trim();
        String yeniTelefon = txtTelefon.getText().trim();
        String yeniSifre = pwSifreYeni != null ? pwSifreYeni.getText() : "";

        if (yeniAd.isEmpty() || yeniSoyad.isEmpty()) {
            showAlert("Hata", "Ad ve Soyad boş bırakılamaz.");
            return;
        }

        try {
            currentUser.setAd(yeniAd);
            currentUser.setSoyad(yeniSoyad);
            
            if (!yeniTelefon.isEmpty()) {
                currentUser.setTelefonNo(yeniTelefon);
            }

            if (!yeniSifre.isEmpty()) {
                currentUser.setSifre(yeniSifre);
            }

            if (kullaniciRepository.updateKullanici(currentUser)) {
                DataStore.getInstance().saveData();
                Logger.log("Profil güncellendi: " + currentUser.getEposta());
                showAlert("Başarılı", "Profil bilgileriniz güncellendi.");
                if (pwSifreYeni != null) pwSifreYeni.clear();
                
                if (lblRezervasyonSayisi != null) {
                    lblRezervasyonSayisi.setText("📊 Toplam Rezervasyonunuz: " + currentUser.getRezervasyonSayisi());
                }
            } else {
                showAlert("Hata", "Güncelleme sırasında bir sorun oluştu.");
            }

        } catch (IllegalArgumentException e) {
            showAlert("Hata", e.getMessage());
        }
    }

    @FXML
    private void handleGeri() {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "MainMenu", "RotaGo Seyahat Acentesi- Ana Menü");
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(title.equals("Hata") ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}