package acenta.ui;

import acenta.model.Kullanici;
import acenta.persistence.KullaniciRepository;
import acenta.util.DataStore;
import acenta.util.Validator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private StackPane rootPane;
    @FXML private TextField txtAd;
    @FXML private TextField txtSoyad;
    @FXML private TextField txtEposta;
    @FXML private TextField txtTelefonNo;
    @FXML private PasswordField txtSifre;
    @FXML private PasswordField txtSifreTekrar;
    
    private KullaniciRepository kullaniciRepository;

    public RegisterController() {
        this.kullaniciRepository = DataStore.getInstance().getKullaniciRepository();
    }

    @FXML
    public void initialize() {
        if (txtTelefonNo != null) {
            txtTelefonNo.textProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.matches("\\d*")) {
                    txtTelefonNo.setText(newValue.replaceAll("[^\\d]", ""));
                }
            });
        }
    }

    @FXML
    public void handleKayitOl(ActionEvent event) {
        String ad = txtAd.getText().trim();
        String soyad = txtSoyad.getText().trim();
        String email = txtEposta.getText().trim();
        String tel = txtTelefonNo.getText().trim();
        String sifre = txtSifre.getText();
        String sifreTekrar = txtSifreTekrar.getText();

        if (ad.isEmpty()) {
            showAlert("Hata", "Ad alanı boş bırakılamaz!");
            return;
        }
        if (!Validator.isValidName(ad)) {
            String message = Validator.getNameValidationMessage(ad);
            showAlert("Ad Hatası", message);
            return;
        }
        
        if (soyad.isEmpty()) {
            showAlert("Hata", "Soyad alanı boş bırakılamaz!");
            return;
        }
        if (!Validator.isValidSurname(soyad)) {
            String message = Validator.getSurnameValidationMessage(soyad);
            showAlert("Soyad Hatası", message);
            return;
        }
        
        if (email.isEmpty()) {
            showAlert("Hata", "E-posta alanı boş bırakılamaz!");
            return;
        }
        if (!Validator.isValidEmail(email)) {
            String message = Validator.getEmailValidationMessage(email);
            showAlert("E-posta Hatası", message);
            return;
        }
        
        if (tel.isEmpty()) {
            showAlert("Hata", "Telefon numarası boş bırakılamaz!");
            return;
        }
        if (!Validator.isValidTelefon(tel)) {
            showAlert("Telefon Hatası", "Telefon numarası geçersiz! Lütfen 10 haneli (başında 0 olmadan) giriniz (örn: 5551234567).");
            return;
        }
        
        if (sifre.isEmpty()) {
            showAlert("Hata", "Şifre alanı boş bırakılamaz!");
            return;
        }
        if (!Validator.isValidPassword(sifre)) {
            showAlert("Şifre Hatası", "Şifre en az 8 karakter, 1 büyük harf, 1 rakam ve 1 özel karakter (!@#$%^&+=) içermelidir.");
            return;
        }
        
        if (!sifre.equals(sifreTekrar)) {
            showAlert("Hata", "Şifreler eşleşmiyor! Lütfen aynı şifreyi tekrar giriniz.");
            return;
        }

        try {
            Kullanici yeniKullanici = new Kullanici(ad, soyad, email, tel, sifre);
            
            if (kullaniciRepository.add(yeniKullanici)) {
                DataStore.getInstance().saveData();
                
                showAlert("Başarılı", "✓ Kayıt başarıyla oluşturuldu!\n\nŞimdi " + email + " ile giriş yapabilirsiniz.");
                handleGeri(null);
            } else {
                showAlert("Hata", "✗ Kayıt oluşturulamadı!\n\nBu e-posta veya telefon numarası zaten kullanımda olabilir.");
            }
            
        } catch (IllegalArgumentException e) {
            showAlert("Kayıt Hatası", e.getMessage());
        }
    }

    @FXML
    public void handleGeri(ActionEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "Login", "RotaGo Seyahat Acentesi - Giriş");
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(title.equals("Başarılı") || title.contains("Kayıt Başarılı") ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}