package acenta.ui;

import acenta.model.Kullanici;
import acenta.persistence.KullaniciRepository;
import acenta.util.DataStore;
import acenta.util.Logger;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SifreSifirlamaController {

    @FXML private StackPane rootPane;
    @FXML private VBox step1Box;
    @FXML private TextField txtEposta;
    @FXML private TextField txtTelefon;
    @FXML private Button btnVerify;

    @FXML private VBox step2Box;
    @FXML private PasswordField pwNewPassword;
    @FXML private PasswordField pwConfirmPassword;
    @FXML private Button btnReset;
    
    @FXML private Label lblStatus;

    private KullaniciRepository kullaniciRepository;
    private Kullanici targetUser;

    public SifreSifirlamaController() {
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
        
        if (step1Box != null) {
            step1Box.setVisible(true);
            step1Box.setManaged(true);
        }
        
        if (step2Box != null) {
            step2Box.setVisible(false);
            step2Box.setManaged(false);
        }
    }

    @FXML
    private void verifyIdentity() {
        String eposta = txtEposta != null ? txtEposta.getText().trim() : "";
        String telefon = txtTelefon != null ? txtTelefon.getText().trim() : "";

        if (eposta.isEmpty() || telefon.isEmpty()) {
            showAlert("Hata", "Lütfen e-posta ve telefon numaranızı giriniz.");
            return;
        }

        Kullanici user = kullaniciRepository.findByEmail(eposta);

        if (user != null) {
            String cleanInputPhone = telefon.replaceAll("[^0-9]", "");
            if (cleanInputPhone.startsWith("0")) {
                cleanInputPhone = cleanInputPhone.substring(1);
            }
            
            if (user.getTelefon().equals(cleanInputPhone)) {
                targetUser = user;
                showStep2();
            } else {
                showAlert("Hata", "Telefon numarası sistemdeki ile uyuşmuyor.");
            }
        } else {
            showAlert("Hata", "Bu e-posta adresiyle kayıtlı kullanıcı bulunamadı.");
        }
    }

    private void showStep2() {
        if (step1Box != null) {
            step1Box.setVisible(false);
            step1Box.setManaged(false);
        }
        
        if (step2Box != null) {
            step2Box.setVisible(true);
            step2Box.setManaged(true);
        }
        
        if (lblStatus != null) {
            lblStatus.setText("Lütfen yeni şifrenizi belirleyin.");
        }
    }

    @FXML
    private void handleSifreSifirla() {
        if (targetUser == null) {
            showAlert("Hata", "Kullanıcı bilgisi bulunamadı. Lütfen adımları baştan uygulayınız.");
            return;
        }
        
        String newPass = pwNewPassword != null ? pwNewPassword.getText() : "";
        String confirmPass = pwConfirmPassword != null ? pwConfirmPassword.getText() : "";

        if (newPass.isEmpty()) {
            showAlert("Hata", "Lütfen yeni şifrenizi giriniz.");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            showAlert("Hata", "Şifreler birbiriyle eşleşmiyor.");
            return;
        }

        try {
            if (targetUser.getSifre().equals(newPass)) {
                showAlert("Hata", "Yeni şifre, mevcut şifrenizle aynı olamaz.");
                return;
            }
            
            targetUser.setSifre(newPass);

            if (kullaniciRepository.updateKullanici(targetUser)) {
                DataStore.getInstance().saveData();
                Logger.log("Şifre sıfırlandı: " + targetUser.getEposta());
                
                showAlert("Başarılı", "Şifreniz başarıyla güncellendi. Giriş yapabilirsiniz.");
                handleGeri(); 
            } else {
                showAlert("Hata", "Şifre güncellenirken sistemsel bir hata oluştu.");
            }
        } catch (IllegalArgumentException e) {
            showAlert("Hata", e.getMessage());
        }
    }

    @FXML
    private void handleGeri() {
        if (rootPane != null && rootPane.getScene() != null) {
            Stage stage = (Stage) rootPane.getScene().getWindow();
            MainApplication.changeScene(stage, "Login", "RotaGo Seyahat Acentesi- Giriş");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(title.equals("Hata") ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}