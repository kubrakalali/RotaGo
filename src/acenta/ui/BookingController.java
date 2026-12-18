package acenta.ui;

import acenta.model.Kullanici;
import acenta.model.Rezervasyon;
import acenta.model.Tur;
import acenta.persistence.KullaniciRepository;
import acenta.persistence.RezervasyonRepository;
import acenta.persistence.TurRepository;
import acenta.util.DataStore;
import acenta.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BookingController {

    @FXML private StackPane rootPane;
    @FXML private TableView<Rezervasyon> tableBooking;
    @FXML private TableColumn<Rezervasyon, String> colCustomer;
    @FXML private TableColumn<Rezervasyon, String> colTour;
    @FXML private TableColumn<Rezervasyon, LocalDate> colTourDate;
    @FXML private TableColumn<Rezervasyon, Integer> colPeople;
    @FXML private TableColumn<Rezervasyon, Double> colPrice;
    @FXML private TableColumn<Rezervasyon, LocalDate> colReservationDate;
    @FXML private TableColumn<Rezervasyon, String> colRating;
    
    @FXML private TextField txtCustomer;
    @FXML private ComboBox<Tur> cbTour;
    @FXML private TextField txtPeople;
    @FXML private TextField txtKuponKodu;
    @FXML private Button btnPuanla;
    @FXML private Button btnDetaylar;

    private RezervasyonRepository rezervasyonRepository;
    private TurRepository turRepository;
    private KullaniciRepository kullaniciRepository;
    private Rezervasyon selectedRezervasyon;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML
    public void initialize() {
        try {
            this.rezervasyonRepository = DataStore.getInstance().getRezervasyonRepository();
            this.turRepository = DataStore.getInstance().getTurRepository();
            this.kullaniciRepository = DataStore.getInstance().getKullaniciRepository();
            
            boolean isAdmin = SessionManager.getInstance().isAdmin();
            
            if (txtCustomer != null) {
                txtCustomer.setVisible(isAdmin);
                txtCustomer.setManaged(isAdmin);
            }
            
            if (btnPuanla != null) {
                btnPuanla.setVisible(!isAdmin);
                btnPuanla.setManaged(!isAdmin);
            }
            
            if (txtPeople != null) {
                txtPeople.textProperty().addListener((observable, oldValue, newValue) -> {
                    if (!newValue.matches("\\d*")) {
                        txtPeople.setText(newValue.replaceAll("[^\\d]", ""));
                    }
                });
            }

            setupTableColumns();
            
            if (cbTour != null) {
                loadTurComboBox();
            }
            
            tableBooking.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
                selectedRezervasyon = newSelection;
            });
            
            loadRezervasyonData();
            
        } catch (Exception e) {
            System.err.println("BookingController initialize hatası: " + e.getMessage());
            e.printStackTrace();
            showAlert("Hata", "Rezervasyon ekranı yüklenirken bir hata oluştu: " + e.getMessage());
        }
    }
    
    private void setupTableColumns() {
        tableBooking.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colCustomer.setPrefWidth(180);
        colTour.setPrefWidth(210);
        colTourDate.setPrefWidth(120);
        colPeople.setPrefWidth(90);
        colPrice.setPrefWidth(130);
        colReservationDate.setPrefWidth(140);
        colRating.setPrefWidth(140);

        colCustomer.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getKullanici() != null ? 
                cellData.getValue().getKullanici().getAdSoyad() : "Bilinmiyor"
            )
        );
        
        colTour.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getTur() != null ? 
                cellData.getValue().getTur().getAd() : "Bilinmiyor"
            )
        );
        
        colTourDate.setCellValueFactory(cellData -> {
            LocalDate turTarihi = cellData.getValue().getTur() != null ? 
                                  cellData.getValue().getTur().getBaslangicTarihi() : null;
            return new javafx.beans.property.SimpleObjectProperty<>(turTarihi);
        });
        
        colTourDate.setCellFactory(column -> new TableCell<Rezervasyon, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(date.format(DATE_FORMATTER));
                
                    if (date.isBefore(LocalDate.now())) {
                        setStyle("-fx-text-fill: #95a5a6; -fx-font-style: italic;");
                    } else {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    }
                }
            }
        });
        
        colPeople.setCellValueFactory(new PropertyValueFactory<>("kisiSayisi"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("toplamFiyat"));
        
        colReservationDate.setCellValueFactory(new PropertyValueFactory<>("rezervasyonTarihi"));
        colReservationDate.setCellFactory(column -> new TableCell<Rezervasyon, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(date.format(DATE_FORMATTER));
                }
            }
        });
        
        // ✅ DÜZELTİLDİ: Rating kolonunu dinamik yap
        boolean isAdmin = SessionManager.getInstance().isAdmin();
        colRating.setCellValueFactory(cellData -> {
            Rezervasyon rez = cellData.getValue();
            int puan = rez.getPuan();
            String durum;
            
            if (isAdmin) {
                // Admin için: Puan numarasını göster
                durum = puan > 0 ? "⭐ " + puan : "Puanlanmadı";
            } else {
                // Kullanıcı için: Puanlandı/Puanlanmadı
                durum = puan > 0 ? "✅ Puanlandı (" + puan + ")" : "❌ Puanlanmadı";
            }
            return new javafx.beans.property.SimpleStringProperty(durum);
        });
    }

    private void loadTurComboBox() {
        try {
            ObservableList<Tur> turlar = FXCollections.observableArrayList();
            turlar.addAll(turRepository.getAll());
            cbTour.setItems(turlar);
            
            cbTour.setCellFactory(new Callback<ListView<Tur>, ListCell<Tur>>() {
                @Override
                public ListCell<Tur> call(ListView<Tur> param) {
                    return new ListCell<Tur>() {
                        @Override
                        protected void updateItem(Tur item, boolean empty) {
                            super.updateItem(item, empty);
                            if (empty || item == null) {
                                setText(null);
                            } else {
                                setText(item.getAd() + " (" + item.getBaslangicTarihi().format(DATE_FORMATTER) + 
                                       ") - Kalan: " + item.getKapasite() + " kişi");
                            }
                        }
                    };
                }
            });
            
            cbTour.setButtonCell(new ListCell<Tur>() {
                @Override
                protected void updateItem(Tur item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getAd() + " (" + item.getBaslangicTarihi().format(DATE_FORMATTER) + 
                               ") - Kalan: " + item.getKapasite() + " kişi");
                    }
                }
            });
        } catch (Exception e) {
            System.err.println("Tur ComboBox yükleme hatası: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadRezervasyonData() {
        try {
            ObservableList<Rezervasyon> list = FXCollections.observableArrayList();
            
            if (rezervasyonRepository != null) {
                if (SessionManager.getInstance().isAdmin()) {
                    list.addAll(rezervasyonRepository.getAll());
                } else {
                    Kullanici aktif = SessionManager.getInstance().getLoggedInUser();
                    if (aktif != null) {
                        rezervasyonRepository.getAll().forEach(r -> {
                            if (r.getKullanici() != null && 
                                r.getKullanici().getID().equals(aktif.getID())) {
                                list.add(r);
                            }
                        });
                    }
                }
            }
            tableBooking.setItems(list);
            
            // ✅ YENİ: Tabloyu zorla yenile
            tableBooking.refresh();
            
        } catch (Exception e) {
            System.err.println("Rezervasyon verisi yükleme hatası: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRezervasyonYap(ActionEvent event) {
        if (cbTour == null || cbTour.getValue() == null) {
            showAlert("Hata", "Lütfen bir tur seçiniz!");
            return;
        }

        if (txtPeople == null || txtPeople.getText().trim().isEmpty()) {
            showAlert("Hata", "Lütfen kişi sayısı giriniz!");
            return;
        }

        try {
            int kisiSayisi = Integer.parseInt(txtPeople.getText().trim());
            
            if (kisiSayisi < 1 || kisiSayisi > 20) {
                showAlert("Hata", "Kişi sayısı 1 ile 20 arasında olmalıdır!");
                return;
            }

            Tur secilenTur = cbTour.getValue();
            Kullanici kullanici;

            if (SessionManager.getInstance().isAdmin()) {
                if (txtCustomer == null || txtCustomer.getText().trim().isEmpty()) {
                    showAlert("Hata", "Lütfen kullanıcı email adresi giriniz!");
                    return;
                }
                kullanici = kullaniciRepository.findByEmail(txtCustomer.getText().trim());
                if (kullanici == null) {
                    showAlert("Hata", "Bu email ile kayıtlı kullanıcı bulunamadı!");
                    return;
                }
            } else {
                kullanici = SessionManager.getInstance().getLoggedInUser();
            }

            if (secilenTur.getBaslangicTarihi().isBefore(LocalDate.now())) {
                showAlert("Hata", "Bu turun tarihi geçmiş!");
                return;
            }

            Rezervasyon yeniRez = new Rezervasyon(kullanici, secilenTur, kisiSayisi);
            String couponEntry = null;
            int discountPercent = 0;
            String couponCode = txtKuponKodu == null ? "" : txtKuponKodu.getText().trim().toUpperCase(java.util.Locale.ROOT);
            if (!couponCode.isEmpty()) {
                for (String entry : DataStore.getInstance().kuponStack.snapshot()) {
                    String[] parts = entry.split("\\|", 2);
                    String storedCode = parts[0].trim().toUpperCase(java.util.Locale.ROOT);
                    if (storedCode.equals(couponCode)) {
                        couponEntry = entry;
                        if (parts.length == 2) {
                            discountPercent = Integer.parseInt(parts[1]);
                        } else if (storedCode.startsWith("IND30_")) {
                            discountPercent = 30;
                        } else {
                            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d{1,2})$").matcher(storedCode);
                            discountPercent = matcher.find() ? Integer.parseInt(matcher.group(1)) : 10;
                        }
                        break;
                    }
                }
                if (couponEntry == null) {
                    showAlert("Hata", "Bu kupon kodu tanımlı değil veya daha önce kullanılmış.");
                    return;
                }
                yeniRez.setToplamFiyat(yeniRez.getToplamFiyat() * (100 - discountPercent) / 100.0);
            }

            if (rezervasyonRepository.addRezervasyon(yeniRez)) {
                if (couponEntry != null) {
                    DataStore.getInstance().kuponStack.remove(couponEntry);
                }
                DataStore.getInstance().saveData();
                showAlert("Başarılı", "Rezervasyon başarıyla oluşturuldu!");
                loadRezervasyonData();
                loadTurComboBox();
                clearForm();
            } else {
                showAlert("Hata", "Rezervasyon oluşturulamadı! Kapasite yetersiz veya aynı tarihte başka rezervasyonunuz var.");
            }

        } catch (NumberFormatException e) {
            showAlert("Hata", "Lütfen geçerli bir kişi sayısı giriniz!");
        }
    }

    @FXML
    private void handleRezervasyonIptal(ActionEvent event) {
        if (selectedRezervasyon == null) {
            showAlert("Hata", "Lütfen iptal edilecek rezervasyonu seçiniz!");
            return;
        }

        LocalDate turTarihi = selectedRezervasyon.getTur().getBaslangicTarihi();
        if (turTarihi.isBefore(LocalDate.now())) {
            showAlert("Hata", "Geçmiş tarihli rezervasyonlar iptal edilemez!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Onay");
        confirm.setHeaderText("Rezervasyon İptali");
        confirm.setContentText("Bu rezervasyonu iptal etmek istediğinizden emin misiniz?\n\n" +
                              "Tur: " + selectedRezervasyon.getTur().getAd() + "\n" +
                              "Tarih: " + turTarihi.format(DATE_FORMATTER));

        if (confirm.showAndWait().get() == ButtonType.OK) {
            if (rezervasyonRepository.deleteRezervasyon(selectedRezervasyon.getID())) {
                DataStore.getInstance().saveData();
                showAlert("Başarılı", "Rezervasyon başarıyla iptal edildi!");
                loadRezervasyonData();
                loadTurComboBox();
                clearForm();
            } else {
                showAlert("Hata", "Rezervasyon iptal edilirken bir hata oluştu!");
            }
        }
    }

    // ✅ DÜZELTİLDİ: Puanlama sonrası tablo yenileme
    @FXML
    private void handleRateTour(ActionEvent event) {
        if (selectedRezervasyon == null) {
            showAlert("Hata", "Lütfen puanlanacak rezervasyonu seçiniz!");
            return;
        }

        if (selectedRezervasyon.getPuan() > 0) {
            showAlert("Bilgi", "Bu rezervasyon zaten puanlandı! (Puan: " + selectedRezervasyon.getPuan() + ")");
            return;
        }

        LocalDate turTarihi = selectedRezervasyon.getTur().getBaslangicTarihi();
        if (turTarihi.isAfter(LocalDate.now())) {
            showAlert("Hata", "Henüz gerçekleşmemiş turları puanlayamazsınız!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Tur Puanlama");
        dialog.setHeaderText("Tur: " + selectedRezervasyon.getTur().getAd());
        dialog.setContentText("Puan (1-10):");

        dialog.showAndWait().ifPresent(puan -> {
            try {
                int puanDeger = Integer.parseInt(puan.trim());
                if (puanDeger < 1 || puanDeger > 10) {
                    showAlert("Hata", "Puan 1 ile 10 arasında olmalıdır!");
                    return;
                }

                if (rezervasyonRepository.rateRezervasyon(selectedRezervasyon.getID(), puanDeger)) {
                    // ✅ YENİ: Puanı lokal objeye de uygula
                    selectedRezervasyon.setPuan(puanDeger);
                    
                    DataStore.getInstance().saveData();
                    
                    // ✅ YENİ: Tabloyu yenile
                    loadRezervasyonData();
                    tableBooking.refresh();
                    
                    // ✅ YENİ: Seçimi koru
                    tableBooking.getSelectionModel().select(selectedRezervasyon);
                    
                    showAlert("Başarılı", "Puanınız kaydedildi! Teşekkür ederiz.\n\nVerdiğiniz puan: ⭐ " + puanDeger + "/10");
                } else {
                    showAlert("Hata", "Puanlama sırasında bir hata oluştu!");
                }

            } catch (NumberFormatException e) {
                showAlert("Hata", "Lütfen geçerli bir sayı giriniz!");
            }
        });
    }

    @FXML
    private void handleDetaylar(ActionEvent event) {
        if (selectedRezervasyon == null) {
            showAlert("Hata", "Lütfen detaylarını görmek istediğiniz rezervasyonu seçiniz!");
            return;
        }

        StringBuilder detay = new StringBuilder();
        detay.append("REZERVASYON DETAYLARI\n");
        detay.append("═══════════════════════\n\n");
        detay.append("Rezervasyon ID: ").append(selectedRezervasyon.getID()).append("\n");
        detay.append("Müşteri: ").append(selectedRezervasyon.getKullanici().getAdSoyad()).append("\n");
        detay.append("E-posta: ").append(selectedRezervasyon.getKullanici().getEposta()).append("\n\n");
        detay.append("Tur: ").append(selectedRezervasyon.getTur().getAd()).append("\n");
        detay.append("Kategori: ").append(selectedRezervasyon.getTur().getKategori()).append("\n");
        detay.append("Tur Tarihi: ").append(selectedRezervasyon.getTur().getBaslangicTarihi().format(DATE_FORMATTER)).append("\n\n");
        detay.append("Kişi Sayısı: ").append(selectedRezervasyon.getKisiSayisi()).append(" kişi\n");
        detay.append("Birim Fiyat: ").append(String.format("%.2f", selectedRezervasyon.getTur().getFiyat())).append(" TL\n");
        detay.append("Toplam Fiyat: ").append(String.format("%.2f", selectedRezervasyon.getToplamFiyat())).append(" TL\n\n");
        detay.append("Rezervasyon Tarihi: ").append(selectedRezervasyon.getRezervasyonTarihi().format(DATE_FORMATTER)).append("\n");
        
        if (selectedRezervasyon.getPuan() > 0) {
            detay.append("Puan: ⭐ ").append(selectedRezervasyon.getPuan()).append(" / 10\n");
        } else {
            detay.append("Puan: Henüz puanlanmadı\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Rezervasyon Detayları");
        alert.setHeaderText(null);
        alert.setContentText(detay.toString());
        alert.showAndWait();
    }

    @FXML
    private void clearForm() {
        if (cbTour != null) cbTour.setValue(null);
        if (txtPeople != null) txtPeople.clear();
        if (txtCustomer != null) txtCustomer.clear();
        if (txtKuponKodu != null) txtKuponKodu.clear();
        selectedRezervasyon = null;
        tableBooking.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleGeri(ActionEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        MainApplication.changeScene(stage, "MainMenu", "RotaGo Seyahat Acentesi - Ana Menü");
    }

    private void showAlert(String title, String content) {
        Alert.AlertType type;
        if (title.equals("Hata")) {
            type = Alert.AlertType.ERROR;
        } else if (title.equals("Bilgi")) {
            type = Alert.AlertType.INFORMATION;
        } else {
            type = Alert.AlertType.INFORMATION;
        }
        
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}