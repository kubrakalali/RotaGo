package acenta.ui;

import acenta.model.Kullanici;
import acenta.model.Rezervasyon;
import acenta.persistence.KullaniciRepository;
import acenta.util.DataStore;
import acenta.util.Logger;
import acenta.util.SessionManager;
import acenta.util.KullaniciSearchType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.List;

public class KullaniciController {

    @FXML private StackPane rootPane;
    @FXML private TextField txtAd;
    @FXML private TextField txtSoyad;
    @FXML private TextField txtEposta;
    @FXML private TextField txtTelefon;
    @FXML private PasswordField txtSifre;
    
    @FXML private TextField txtSearch;
    @FXML private ComboBox<KullaniciSearchType> comboSearchType;

    @FXML private TableView<Kullanici> tableKullanici;
    @FXML private TableColumn<Kullanici, String> colAd;
    @FXML private TableColumn<Kullanici, String> colSoyad;
    @FXML private TableColumn<Kullanici, String> colEposta;
    @FXML private TableColumn<Kullanici, String> colTelefon;
    @FXML private TableColumn<Kullanici, Integer> colRezervasyonSayisi;
    
    private KullaniciRepository kullaniciRepository;
    private ObservableList<Kullanici> kullaniciList;
    private Kullanici selectedKullanici;

    public KullaniciController() {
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
        
        tableKullanici.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colAd.setPrefWidth(130);
        colSoyad.setPrefWidth(140);
        colEposta.setPrefWidth(280);
        colTelefon.setPrefWidth(170);
        colRezervasyonSayisi.setPrefWidth(170);
        colAd.setCellValueFactory(new PropertyValueFactory<>("ad"));
        colSoyad.setCellValueFactory(new PropertyValueFactory<>("soyad"));
        colEposta.setCellValueFactory(new PropertyValueFactory<>("eposta"));
        colTelefon.setCellValueFactory(new PropertyValueFactory<>("telefon"));
        colRezervasyonSayisi.setCellValueFactory(new PropertyValueFactory<>("rezervasyonSayisi"));

        tableKullanici.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            selectedKullanici = newSelection;
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });
        
        if (comboSearchType != null) {
            comboSearchType.setItems(FXCollections.observableArrayList(KullaniciSearchType.values()));
            comboSearchType.setValue(KullaniciSearchType.AD_SOYAD);
        }

        loadKullanicilar();
    }
    
    private void populateForm(Kullanici k) {
        if (txtAd != null) txtAd.setText(k.getAd());
        if (txtSoyad != null) txtSoyad.setText(k.getSoyad());
        if (txtEposta != null) {
            txtEposta.setText(k.getEposta());
            txtEposta.setDisable(true);
        }
        if (txtTelefon != null) txtTelefon.setText(k.getTelefon());
        if (txtSifre != null) {
            txtSifre.clear();
            txtSifre.setPromptText("Değiştirmek için yeni şifre girin");
        }
    }
    
    private void loadKullanicilar() {
        List<Kullanici> kullanicilar = kullaniciRepository.getAll();
        kullaniciList = FXCollections.observableArrayList(kullanicilar);
        tableKullanici.setItems(kullaniciList);
    }
    
    @FXML
    private void handleYeniKullanici() {
        String ad = txtAd.getText().trim();
        String soyad = txtSoyad.getText().trim();
        String eposta = txtEposta.getText().trim();
        String telefon = txtTelefon.getText().trim();
        String sifre = txtSifre.getText();
        
        if (ad.isEmpty() || soyad.isEmpty() || eposta.isEmpty() || sifre.isEmpty()) {
            showAlert("Hata", "Ad, Soyad, E-posta ve Şifre zorunlu alanlardır.");
            return;
        }

        try {
            Kullanici yeniKullanici = new Kullanici(ad, soyad, eposta, telefon, sifre);

            if (kullaniciRepository.add(yeniKullanici)) {
                Logger.log("Kullanıcı eklendi (Admin tarafından): " + eposta);
                DataStore.getInstance().saveData(); 
                loadKullanicilar();
                clearForm();
                showAlert("Başarılı", "Kullanıcı başarıyla eklendi.");
            } else {
                showAlert("Hata", "Kullanıcı eklenirken bir hata oluştu. E-posta veya telefon numarası zaten kayıtlı olabilir.");
            }
        } catch (IllegalArgumentException e) {
            showAlert("Hata", e.getMessage());
        }
    }
    
    @FXML
    private void handleUpdateKullanici() {
        if (selectedKullanici == null) {
            showAlert("Hata", "Lütfen güncellenecek kullanıcıyı seçin.");
            return;
        }

        String ad = txtAd.getText().trim();
        String soyad = txtSoyad.getText().trim();
        String telefon = txtTelefon.getText().trim();
        String sifre = txtSifre.getText();
        
        if (ad.isEmpty() || soyad.isEmpty()) {
            showAlert("Hata", "Ad ve Soyad boş bırakılamaz.");
            return;
        }
        
        try {
            selectedKullanici.setAd(ad);
            selectedKullanici.setSoyad(soyad);
            selectedKullanici.setTelefonNo(telefon);
            
            if (!sifre.isEmpty()) {
                selectedKullanici.setSifre(sifre);
            }

            if (kullaniciRepository.updateKullanici(selectedKullanici)) {
                Logger.log("Kullanıcı güncellendi: ID " + selectedKullanici.getID());
                DataStore.getInstance().saveData(); 
                loadKullanicilar();
                tableKullanici.refresh();
                showAlert("Başarılı", "Kullanıcı başarıyla güncellendi.");
            } else {
                showAlert("Hata", "Kullanıcı güncellenirken bir hata oluştu.");
            }
        } catch (IllegalArgumentException e) {
            showAlert("Hata", "Güncelleme Başarısız: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleDeleteKullanici() {
        if (selectedKullanici == null) {
            showAlert("Hata", "Lütfen silinecek kullanıcıyı seçin.");
            return;
        }
        
        if (selectedKullanici.getEposta().equalsIgnoreCase(SessionManager.ADMIN_EMAIL)) {
            showAlert("Hata", "Ana Admin kullanıcısı silinemez!");
            return;
        }
        
        List<Rezervasyon> aktifRezervasyonlar = DataStore.getInstance()
            .getRezervasyonRepository()
            .getActiveReservations(selectedKullanici.getID());
            
        if (!aktifRezervasyonlar.isEmpty()) {
            showAlert("Uyarı", 
                "Bu kullanıcının " + aktifRezervasyonlar.size() + 
                " aktif rezervasyonu var!\n\n" +
                "Önce rezervasyonları iptal edin veya kullanıcı silindiğinde " +
                "tüm rezervasyonları da silinecektir.\n\n" +
                "Devam etmek istiyor musunuz?");
            
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Aktif Rezervasyonlar Var!");
            confirm.setHeaderText("Kullanıcı ve Tüm Rezervasyonları Silinecek");
            confirm.setContentText("Bu işlem geri alınamaz. Emin misiniz?");
            
            if (confirm.showAndWait().get() != ButtonType.OK) {
                return;
            }
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Onay");
        confirm.setHeaderText("Kullanıcı Silme");
        confirm.setContentText("Bu kullanıcıyı (" + selectedKullanici.getAdSoyad() + ") silmek istediğinizden emin misiniz?");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            Long silinecekID = selectedKullanici.getID();
            int silinenRezervasyon = DataStore.getInstance()
                .getRezervasyonRepository().deleteByKullaniciID(silinecekID);
            if (kullaniciRepository.delete(silinecekID)) {
                Logger.log("Kullanıcı Silindi: " + selectedKullanici.getAdSoyad()
                    + " | Silinen rezervasyon: " + silinenRezervasyon);
                DataStore.getInstance().saveData(); 
                loadKullanicilar();
                clearForm();
                showAlert("Başarılı", "Kullanıcı başarıyla silindi.");
            } else {
                showAlert("Hata", "Kullanıcı silinirken bir hata oluştu.");
            }
        }
    }
    
    @FXML
    private void handleSearch() {
        if (txtSearch == null || comboSearchType == null) return;
        
        String query = txtSearch.getText().trim();
        KullaniciSearchType type = comboSearchType.getValue();
        
        if (query.isEmpty()) {
            loadKullanicilar();
            return;
        }
        
        List<Kullanici> results = kullaniciRepository.search(query, type);
        kullaniciList.setAll(results);
    }

    @FXML
    private void clearForm() {
        if (txtAd != null) txtAd.clear();
        if (txtSoyad != null) txtSoyad.clear();
        if (txtEposta != null) {
            txtEposta.clear();
            txtEposta.setDisable(false);
        }
        if (txtTelefon != null) txtTelefon.clear();
        if (txtSifre != null) {
            txtSifre.clear();
            txtSifre.setPromptText("Şifre");
        }
        selectedKullanici = null;
        tableKullanici.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleGeri() {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "MainMenu", "RotaGo Seyahat Acentesi- Ana Menü");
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