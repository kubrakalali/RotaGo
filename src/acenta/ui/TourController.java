package acenta.ui;

import acenta.model.Tur;
import acenta.model.Rezervasyon;
import acenta.persistence.TurRepository;
import acenta.util.DataStore;
import acenta.util.SessionManager;
import acenta.util.Validator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class TourController {

    @FXML private StackPane rootPane;
    @FXML private TableView<Tur> tableTour;
    @FXML private TableColumn<Tur, String> colTurAd;
    @FXML private TableColumn<Tur, String> colKategori;
    @FXML private TableColumn<Tur, String> colBolge;
    @FXML private TableColumn<Tur, LocalDate> colBaslangicTarihi;
    @FXML private TableColumn<Tur, String> colKapasite;
    @FXML private TableColumn<Tur, Double> colFiyat;

    @FXML private TextField txtTurAd;
    @FXML private ComboBox<String> comboKategori;
    @FXML private DatePicker datePickerBaslangic;
    @FXML private TextField txtKapasite;
    @FXML private TextField txtFiyat;
    @FXML private TextArea txtAciklama;
    @FXML private VBox hBoxAdminButtons;
    
    @FXML private TextField txtSearchTour;

    private ObservableList<Tur> turListesi;
    private TurRepository turRepository;
    private Tur selectedTur;
    private String selectedKategori = null;

    @FXML
    public void initialize() {
        turRepository = DataStore.getInstance().getTurRepository();
        tableTour.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        if (txtKapasite != null) {
            txtKapasite.textProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.matches("\\d*")) {
                    txtKapasite.setText(newValue.replaceAll("[^\\d]", ""));
                }
            });
        }
        
        if (txtFiyat != null) {
            txtFiyat.textProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.matches("\\d*\\.?\\d*")) {
                    txtFiyat.setText(oldValue);
                }
            });
        }
  
        colTurAd.setCellValueFactory(new PropertyValueFactory<>("ad"));
        colKategori.setCellValueFactory(new PropertyValueFactory<>("kategori"));
        colBolge.setCellValueFactory(new PropertyValueFactory<>("bolge"));
        colBaslangicTarihi.setCellValueFactory(new PropertyValueFactory<>("baslangicTarihi"));
        
        colKapasite.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getKapasite() + " kişi"
            )
        );
        
        colFiyat.setCellValueFactory(new PropertyValueFactory<>("fiyat"));

        boolean isAdmin = SessionManager.getInstance().isAdmin();
        if (hBoxAdminButtons != null) {
            hBoxAdminButtons.setVisible(isAdmin);
            hBoxAdminButtons.setManaged(isAdmin);
        }

        if (comboKategori != null) {
            comboKategori.setItems(FXCollections.observableArrayList(
                "Yaz", "Kış", "Kültür", "Macera", "Yurt Dışı"
            ));
        }

        tableTour.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            selectedTur = newSelection;
            if (newSelection != null && isAdmin) {
                populateForm(newSelection);
            }
        });

        turListesi = FXCollections.observableArrayList();
        tableTour.setItems(turListesi);

        loadTurlarByKategori(null);
    }

    @FXML
    public void handleKategoriClick(MouseEvent event) {
        if (event.getSource() instanceof VBox) {
            VBox vbox = (VBox) event.getSource();
            selectedKategori = (String) vbox.getUserData();
            loadTurlarByKategori(selectedKategori);
            
            if (txtSearchTour != null) {
                txtSearchTour.clear();
            }
        }
    }

    private void loadTurlarByKategori(String kategori) {
        turListesi.clear();
        
        if (kategori == null || kategori.isEmpty()) {
            turListesi.addAll(turRepository.getAll());
        } else {
            turRepository.getAll().forEach(tur -> {
                if (tur.getKategori().equalsIgnoreCase(kategori)) {
                    turListesi.add(tur);
                }
            });
        }
        
        tableTour.setItems(turListesi);
    }
   
    @FXML
    public void handleSearchTour(ActionEvent event) {
        if (txtSearchTour == null) return;
        
        String query = txtSearchTour.getText().trim().toLowerCase();
        
        if (query.isEmpty()) {
            loadTurlarByKategori(selectedKategori);
            return;
        }
        
        turListesi.clear();
        turRepository.getAll().forEach(tur -> {
            if (tur.getAd().toLowerCase().contains(query) || 
                tur.getKategori().toLowerCase().contains(query)) {
                
                if (selectedKategori == null || selectedKategori.isEmpty() || 
                    tur.getKategori().equalsIgnoreCase(selectedKategori)) {
                    turListesi.add(tur);
                }
            }
        });
        tableTour.setItems(turListesi);
    }

    private void populateForm(Tur tur) {
        if (txtTurAd != null) txtTurAd.setText(tur.getAd());
        if (comboKategori != null) comboKategori.setValue(tur.getKategori());
        if (datePickerBaslangic != null) datePickerBaslangic.setValue(tur.getBaslangicTarihi());
        if (txtKapasite != null) txtKapasite.setText(String.valueOf(tur.getKapasite()));
        if (txtFiyat != null) txtFiyat.setText(String.valueOf(tur.getFiyat()));
        if (txtAciklama != null) txtAciklama.setText(tur.getBolge());
    }

    @FXML
    public void handleAddTour(ActionEvent event) {
        try {
            String turAdi = txtTurAd.getText().trim();
            if (!Validator.isValidTurAdi(turAdi)) {
                showAlert("Hata", "Tur adı en az 3, en fazla 100 karakter olmalı ve sayı içermemelidir!");
                return;
            }

            String kategori = comboKategori.getValue();
            if (kategori == null || kategori.isEmpty()) {
                showAlert("Hata", "Lütfen bir kategori seçiniz!");
                return;
            }

            LocalDate tarih = datePickerBaslangic.getValue();
            if (tarih == null) {
                showAlert("Hata", "Lütfen başlangıç tarihini seçiniz!");
                return;
            }
        
            if (tarih.isBefore(LocalDate.now())) {
                showAlert("Hata", "Başlangıç tarihi bugünden önce olamaz!");
                return;
            }
            
            if (tarih.isAfter(LocalDate.now().plusYears(2))) {
                showAlert("Hata", "Başlangıç tarihi 2 yıldan fazla ileride olamaz!");
                return;
            }

            int kapasite = Integer.parseInt(txtKapasite.getText().trim());
            if (kapasite < 1 || kapasite > 100) {
                 showAlert("Hata", "Kapasite 1 ile 100 arasında olmalıdır!");
                 return;
            }

            double fiyat = Double.parseDouble(txtFiyat.getText().trim());
            if (!Validator.isValidFiyat(fiyat)) {
                showAlert("Hata", "Fiyat 0'dan büyük ve 50.000 TL'den küçük olmalıdır!");
                return;
            }

            String aciklama = txtAciklama.getText().trim();
            if (aciklama.isEmpty()) {
                aciklama = "Açıklama eklenmemiş.";
            }

            Tur yeniTur = new Tur(turAdi, kategori, aciklama, fiyat, tarih, kapasite); 
            
            if (turRepository.add(yeniTur)) {
                DataStore.getInstance().saveData();
                loadTurlarByKategori(selectedKategori);
                clearForm();
                showAlert("Başarılı", "Yeni tur başarıyla eklendi!");
                tableTour.scrollTo(yeniTur);
            } else {
                showAlert("Hata", "Tur eklenirken bir hata oluştu!");
            }

        } catch (NumberFormatException e) {
            showAlert("Hata", "Lütfen fiyat ve kapasite alanlarına sadece sayı giriniz!");
        } catch (Exception e) {
            showAlert("Hata", "Beklenmeyen bir hata oluştu: " + e.getMessage());
        }
    }

    @FXML
    public void handleUpdateTour(ActionEvent event) {
        if (selectedTur == null) {
            showAlert("Hata", "Lütfen güncellenecek turu seçiniz!");
            return;
        }

        try {
            String turAdi = txtTurAd.getText().trim();
            if (!Validator.isValidTurAdi(turAdi)) {
                showAlert("Hata", "Tur adı en az 3, en fazla 100 karakter olmalı ve sayı içermemelidir!");
                return;
            }
            
            LocalDate tarih = datePickerBaslangic.getValue();
            if (tarih == null) {
                showAlert("Hata", "Lütfen başlangıç tarihini seçiniz!");
                return;
            }
            if (tarih.isBefore(LocalDate.now())) {
                showAlert("Hata", "Başlangıç tarihi bugünden önce olamaz!");
                return;
            }
           
             if (tarih.isAfter(LocalDate.now().plusYears(2))) {
                showAlert("Hata", "Başlangıç tarihi 2 yıldan fazla ileride olamaz!");
                return;
            }

            int kapasite = Integer.parseInt(txtKapasite.getText().trim());
            if (kapasite < 1 || kapasite > 100) {
                 showAlert("Hata", "Kapasite 1 ile 100 arasında olmalıdır!");
                 return;
            }

            double fiyat = Double.parseDouble(txtFiyat.getText().trim());
            if (!Validator.isValidFiyat(fiyat)) {
                showAlert("Hata", "Fiyat 0'dan büyük ve 50.000 TL'den küçük olmalıdır!");
                return;
            }

            Tur guncelTur = new Tur(
                turAdi,
                comboKategori.getValue(),
                txtAciklama.getText().trim(),
                fiyat,
                datePickerBaslangic.getValue(),
                kapasite
            );
            guncelTur.setID(selectedTur.getID());

            if (turRepository.update(guncelTur)) {
                DataStore.getInstance().saveData();
                loadTurlarByKategori(selectedKategori);
                showAlert("Başarılı", "Tur başarıyla güncellendi!");
            }

        } catch (NumberFormatException e) {
            showAlert("Hata", "Lütfen fiyat ve kapasite alanlarına sadece sayı giriniz!");
        }
    }

    @FXML
    public void handleDeleteTour(ActionEvent event) {
        if (selectedTur == null) {
            showAlert("Hata", "Lütfen silinecek turu seçiniz!");
            return;
        }
        
        List<Rezervasyon> tumRezervasyonlar = DataStore.getInstance()
            .getRezervasyonRepository().getAll();
        
        long rezervasyonSayisi = tumRezervasyonlar.stream()
            .filter(r -> r.getTur() != null && r.getTur().getID().equals(selectedTur.getID()))
            .count();
        
        if (rezervasyonSayisi > 0) {
            showAlert("Uyarı", 
                "⚠️ Bu tura ait " + rezervasyonSayisi + " rezervasyon var!\n\n" +
                "Önce rezervasyonları iptal edin veya tur silindiğinde " +
                "tüm rezervasyonları da silinecektir.\n\n" +
                "Devam etmek istiyor musunuz?");
            
            Alert confirmWithReservations = new Alert(Alert.AlertType.CONFIRMATION);
            confirmWithReservations.setTitle("Aktif Rezervasyonlar Var!");
            confirmWithReservations.setHeaderText("Tur ve Tüm Rezervasyonları Silinecek");
            confirmWithReservations.setContentText("Bu işlem geri alınamaz. Emin misiniz?");
            
            if (confirmWithReservations.showAndWait().get() != ButtonType.OK) {
                return;
            }
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Onay");
        confirm.setHeaderText("Tur Silme");
        confirm.setContentText("Bu turu (" + selectedTur.getAd() + ") silmek istediğinizden emin misiniz?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            if (turRepository.remove(selectedTur)) {
                DataStore.getInstance().saveData();
                loadTurlarByKategori(selectedKategori);
                clearForm();
                showAlert("Başarılı", "Tur başarıyla silindi!");
            }
        }
    }

    @FXML
    public void clearForm() {
        if (txtTurAd != null) txtTurAd.clear();
        if (comboKategori != null) comboKategori.setValue(null);
        if (datePickerBaslangic != null) datePickerBaslangic.setValue(null);
        if (txtKapasite != null) txtKapasite.clear();
        if (txtFiyat != null) txtFiyat.clear();
        if (txtAciklama != null) txtAciklama.clear();
        selectedTur = null;
        tableTour.getSelectionModel().clearSelection();
    }

    @FXML
    public void handleGeri(ActionEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "MainMenu", "ROTAGO Seyahat Acentesi - Ana Menü");
    }

    private void showAlert(String title, String content) {
        Alert.AlertType type = title.equals("Hata") ? Alert.AlertType.ERROR : 
                              (title.equals("Uyarı") ? Alert.AlertType.WARNING : Alert.AlertType.INFORMATION);
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}