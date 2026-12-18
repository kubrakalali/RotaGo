package acenta.util;

import acenta.ds.MyBST;
import acenta.ds.MyLinkedList;
import acenta.ds.MyQueue;
import acenta.ds.MyStack;
import acenta.model.Kullanici;
import acenta.model.Tur;
import acenta.model.Rezervasyon;
import acenta.persistence.KullaniciRepository;
import acenta.persistence.RezervasyonRepository;
import acenta.persistence.TurRepository;

import java.io.*;
import java.time.LocalDate;
import java.util.Comparator;

public class DataStore implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static DataStore instance;
    private static final String FILE_NAME = "data.ser";
    
    public MyBST<Kullanici> kullanicilar;
    public MyLinkedList<Tur> turlar;
    public MyLinkedList<Rezervasyon> rezervasyonlar;
    public MyStack<String> kuponStack;
    public MyQueue<String> notificationQueue;
    
    private transient KullaniciRepository kullaniciRepository;
    private transient TurRepository turRepository;
    private transient RezervasyonRepository rezervasyonRepository;

    private static class KullaniciComparator implements Comparator<Kullanici>, Serializable {
        private static final long serialVersionUID = 1L;
        @Override
        public int compare(Kullanici k1, Kullanici k2) {
            int res = k1.getSoyad().compareToIgnoreCase(k2.getSoyad());
            if (res == 0) {
                res = k1.getAd().compareToIgnoreCase(k2.getAd());
            }
            // Aynı ad-soyada sahip kullanıcılar BST içinde kaybolmasın.
            if (res == 0) {
                return Long.compare(k1.getID(), k2.getID());
            }
            return res;
        }
    }

    private DataStore() {
        kullanicilar = new MyBST<>(new KullaniciComparator());
        turlar = new MyLinkedList<>();
        rezervasyonlar = new MyLinkedList<>();
        kuponStack = new MyStack<>();
        notificationQueue = new MyQueue<>();
        
        initializeRepositories();
        loadInitialData();
    }
    
    private void initializeRepositories() {
        this.kullaniciRepository = new KullaniciRepository(kullanicilar, kuponStack, notificationQueue);
        this.turRepository = new TurRepository(turlar);
        this.rezervasyonRepository = new RezervasyonRepository(rezervasyonlar, kullaniciRepository, turRepository);
    }
    
    public static DataStore getInstance() {
        if (instance == null) {
            instance = loadDataFromFile();
            if (instance == null) {
                instance = new DataStore();
            } else {
                instance.initializeRepositories();
                
                // ✅ YENİ: Admin kontrolü yap, yoksa veya yanlış email ile varsa düzelt
                if (!instance.checkAndFixAdmin()) {
                    Logger.log("UYARI: Admin kullanıcısı düzeltildi veya eklendi.");
                    instance.saveData();
                }
                
                instance.syncIDs();
            }
        }
        return instance;
    }
    
    // ✅ YENİ METOD: Admin kullanıcısını kontrol et ve düzelt
    private boolean checkAndFixAdmin() {
        KullaniciRepository repo = getKullaniciRepository();
        
        // Doğru admin var mı kontrol et
        Kullanici adminWithCorrectEmail = repo.findByEmail(SessionManager.ADMIN_EMAIL);
        
        if (adminWithCorrectEmail != null) {
            // Admin doğru email ile mevcut
            return true;
        }
        
        // Eski/yanlış admin emaillerini kontrol et
        String[] possibleOldEmails = {
            "yonetici@rotago.com",
            "admin@sistem.com",
            "sistem@rotago.com"
        };
        
        // Eski admin varsa sil
        for (String oldEmail : possibleOldEmails) {
            Kullanici oldAdmin = repo.findByEmail(oldEmail);
            if (oldAdmin != null) {
                Logger.log("Eski admin siliniyor: " + oldEmail);
                repo.delete(oldAdmin.getID());
            }
        }
        
        // Doğru admin oluştur
        try {
            Kullanici admin = new Kullanici(
                "Yönetici",
                "Sistem",
                SessionManager.ADMIN_EMAIL,
                "5551234567",
                System.getenv("ROTAGO_ADMIN_PASSWORD")
            );
            repo.add(admin);
            Logger.log("Admin kullanıcısı oluşturuldu: " + SessionManager.ADMIN_EMAIL);
            return false; // Değişiklik yapıldı
        } catch (Exception e) {
            Logger.log("HATA: Admin oluşturulamadı: " + e.getMessage());
            return false;
        }
    }
    
    public void syncIDs() {
        if (kullanicilar.getSortedList().size() > 0) {
            long maxKullaniciID = kullanicilar.getSortedList().stream()
                .mapToLong(Kullanici::getID).max().orElse(0L);
            Kullanici.setNextID(maxKullaniciID + 1);
        }
        
        if (turlar.size() > 0) {
            long maxTurID = turlar.getMaxID();
            Tur.setNextID(maxTurID + 1);
        }
        
        if (rezervasyonlar.size() > 0) {
            long maxRezID = rezervasyonlar.getMaxID();
            Rezervasyon.setNextID(maxRezID + 1);
        }
        
        getKullaniciRepository().bindTransientObjects(kuponStack, notificationQueue);
        getRezervasyonRepository().bindTransientObjects(
            getKullaniciRepository(), 
            getTurRepository(), 
            kuponStack, 
            notificationQueue
        );
        
        Logger.log("Uygulama başarıyla başlatıldı.");
    }
    
    public boolean saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(this);
            Logger.log("Veri deposu başarıyla kaydedildi.");
            return true;
        } catch (IOException e) {
            Logger.log("KRİTİK HATA (saveData): " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private static DataStore loadDataFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            DataStore loaded = (DataStore) ois.readObject();
            Logger.log("Veri deposu başarıyla yüklendi.");
            return loaded;
        } catch (FileNotFoundException e) {
            Logger.log("Veri dosyası bulunamadı. Test verileri başlatılıyor.");
            return null;
        } catch (IOException | ClassNotFoundException e) {
            Logger.log("Veri yüklenirken hata oluştu. Test verileri başlatılıyor. Hata: " + e.getMessage());
            return null;
        }
    }
    
    private void loadInitialData() {
        // ✅ Admin kullanıcısı - SessionManager.ADMIN_EMAIL kullanılıyor
        try {
            Kullanici admin = new Kullanici(
                "Yönetici",  
                "Sistem",    
                SessionManager.ADMIN_EMAIL, // admin@rotago.com
                "5551234567", 
                System.getenv("ROTAGO_ADMIN_PASSWORD")
            );
            kullaniciRepository.add(admin);
            Logger.log("Admin kullanıcısı oluşturuldu: " + SessionManager.ADMIN_EMAIL);
        } catch (Exception e) {
            Logger.log("Admin kullanıcısı oluşturulamadı: " + e.getMessage());
        }
        
        // Test kullanıcıları
        try {
            Kullanici user1 = new Kullanici("Ahmet", "Yılmaz", "ahmet@rotago.com", "5551111111", "Ahmet123!");
            Kullanici user2 = new Kullanici("Deniz", "Kaya", "deniz@rotago.com", "5552222222", "Deniz123!");
            Kullanici user3 = new Kullanici("Cem", "Demir", "cem@rotago.com", "5553333333", "Cem123!");
            Kullanici user4 = new Kullanici("Zeynep", "Aksoy", "zeynep@rotago.com", "5554444444", "Zeynep123!");
            Kullanici user5 = new Kullanici("Mehmet", "Şahin", "mehmet@rotago.com", "5555555555", "Mehmet123!"); 
            
            kullaniciRepository.add(user1);
            kullaniciRepository.add(user2);
            kullaniciRepository.add(user3);
            kullaniciRepository.add(user4); 
            kullaniciRepository.add(user5); 
            Logger.log("Kullanıcı test verileri eklendi.");
        } catch (Exception e) {
            Logger.log("Test kullanıcıları eklenirken hata: " + e.getMessage());
        }
        
        // Test turları - Dinamik tarihler
        try {
            LocalDate bugün = LocalDate.now();
            
            Tur tur1 = new Tur(
                "Kapadokya Balon Turu", 
                "Macera", 
                "Peri bacaları manzarası eşliğinde balon turu ve mağara otel deneyimi.", 
                25000.0, 
                bugün.plusMonths(6),
                20
            );
            
            Tur tur2 = new Tur(
                "Ege Mavi Yolculuk", 
                "Yaz", 
                "Bodrum'dan başlayan 7 günlük lüks yat turu.", 
                35000.0, 
                bugün.plusMonths(7),
                15
            );
            
            Tur tur3 = new Tur(
                "Karadeniz Yayla Gezisi", 
                "Kültür", 
                "Ayder Yaylası, Çamlıhemşin ve Fırtına Vadisi turu.", 
                12000.0, 
                bugün.plusMonths(8),
                30
            );
            
            Tur tur4 = new Tur( 
                "Pamukkale Termal Turu",
                "Kültür",
                "Pamukkale travertenleri ve Hierapolis antik kenti gezisi.",
                8500.0,
                bugün.plusMonths(5),
                25
            );
            
            Tur tur5 = new Tur( 
                "Uludağ Kayak Tatili",
                "Kış",
                "5 yıldızlı otelde konaklama ve kayak keyfi.",
                18000.0,
                bugün.plusMonths(2),
                40
            );
            
            Tur tur6 = new Tur( 
                "Antalya Sahil Turu",
                "Yaz",
                "Kemer, Kaş ve Kalkan koylarında deniz tatili.",
                15000.0,
                bugün.plusMonths(7),
                35
            );
            
            turRepository.add(tur1);
            turRepository.add(tur2);
            turRepository.add(tur3);
            turRepository.add(tur4); 
            turRepository.add(tur5); 
            turRepository.add(tur6); 
            Logger.log("Tur test verileri eklendi (Dinamik tarihlerle).");
        } catch (Exception e) {
            Logger.log("Test turları eklenirken hata: " + e.getMessage());
        }
        
        // Test kuponları
        kuponStack.push("YAZ40");
        kuponStack.push("KIS25");
        kuponStack.push("ILKBAHAR30"); 
        
        Logger.log("Test verileri yüklendi.");
        syncIDs();
    }

    public KullaniciRepository getKullaniciRepository() { 
        return kullaniciRepository; 
    }
    
    public TurRepository getTurRepository() { 
        return turRepository; 
    }
    
    public RezervasyonRepository getRezervasyonRepository() { 
        return rezervasyonRepository; 
    }

    private Object readResolve() {
        return this;
    }
}