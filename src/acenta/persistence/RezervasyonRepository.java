package acenta.persistence;

import acenta.model.Rezervasyon;
import acenta.model.Kullanici;
import acenta.model.Tur;
import acenta.ds.MyLinkedList;
import acenta.ds.MyStack;
import acenta.ds.MyQueue;
import acenta.util.Logger;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

public class RezervasyonRepository implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final MyLinkedList<Rezervasyon> rezervasyonList;
    private transient KullaniciRepository kullaniciRepo;
    private transient TurRepository turRepo;
    private transient MyStack<String> kuponStack;
    private transient MyQueue<String> notificationQueue;

    public RezervasyonRepository(MyLinkedList<Rezervasyon> list, KullaniciRepository kRepo, TurRepository tRepo) {
        this.rezervasyonList = list;
        this.kullaniciRepo = kRepo;
        this.turRepo = tRepo;
    }
    
    public boolean addRezervasyon(Rezervasyon rezervasyon) {
        if (rezervasyon == null) return false;
        
        Kullanici kullanici = rezervasyon.getKullanici();
        Tur tur = rezervasyon.getTur();
        if (kullanici == null || tur == null || rezervasyon.getKisiSayisi() <= 0
                || tur.getBaslangicTarihi() == null || tur.getBaslangicTarihi().isBefore(LocalDate.now())) {
            Logger.log("HATA: Rezervasyon bilgileri geçersiz veya tur tarihi geçmiş.");
            return false;
        }
        if (tur.getKapasite() < rezervasyon.getKisiSayisi()) {
            Logger.log("HATA: Tur kapasitesi yetersiz. Tur: " + tur.getAd());
            return false;
        }
        
        
        LocalDate turTarihi = tur.getBaslangicTarihi();
        if (hasReservationOnDate(kullanici.getID(), turTarihi)) {
            Logger.log("HATA: KullanÄ±cÄ±nÄ±n " + turTarihi + " tarihinde zaten bir rezervasyonu var!");
            return false;
        }
        

        tur.setKapasite(tur.getKapasite() - rezervasyon.getKisiSayisi());
        turRepo.update(tur);
        
        
        kullanici.increaseRezervasyonSayisi();
        kullaniciRepo.updateKullanici(kullanici);
        
      
        rezervasyonList.add(rezervasyon);
        Logger.log("Rezervasyon eklendi: ID " + rezervasyon.getID() + " - Tarih: " + turTarihi);
        

        if (kullanici.getRezervasyonSayisi() % 3 == 0 && kuponStack != null && notificationQueue != null) {
            String kuponKodu = "IND30_" + kullanici.getID() + "_" + kullanici.getRezervasyonSayisi();
            kuponStack.push(kuponKodu);
            
            String bildirim = kullanici.getAdSoyad() + ", " + kullanici.getRezervasyonSayisi() + 
                            ". rezervasyonunuz iÃ§in **%30 indirim kuponu** kazandÄ±nÄ±z! Kod: **" + kuponKodu + "**";
            notificationQueue.enqueue(bildirim);
            
            Logger.log("Yeni Ä°ndirim Kuponu Stack'e Eklendi: " + kuponKodu);
            Logger.log("Yeni Bildirim KuyruÄŸa Eklendi: " + bildirim);
        }
        
        return true;
    }
    

    private boolean hasReservationOnDate(Long kullaniciID, LocalDate tarih) {
        if (kullaniciID == null || tarih == null) return false;
        
        for (Rezervasyon rez : rezervasyonList.toList()) {
            if (rez.getKullanici() != null && 
                rez.getKullanici().getID().equals(kullaniciID) &&
                rez.getTur() != null &&
                rez.getTur().getBaslangicTarihi() != null &&
                rez.getTur().getBaslangicTarihi().equals(tarih)) {
                return true;
            }
        }
        return false;
    }
 
    public Rezervasyon getReservationOnDate(Long kullaniciID, LocalDate tarih) {
        if (kullaniciID == null || tarih == null) return null;
        
        for (Rezervasyon rez : rezervasyonList.toList()) {
            if (rez.getKullanici() != null && 
                rez.getKullanici().getID().equals(kullaniciID) &&
                rez.getTur() != null &&
                rez.getTur().getBaslangicTarihi() != null &&
                rez.getTur().getBaslangicTarihi().equals(tarih)) {
                return rez;
            }
        }
        return null;
    }

    public List<Rezervasyon> getActiveReservations(Long kullaniciID) {
        List<Rezervasyon> activeReservations = new java.util.ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (Rezervasyon rez : rezervasyonList.toList()) {
            if (rez.getKullanici() != null && 
                rez.getKullanici().getID().equals(kullaniciID) &&
                rez.getTur() != null &&
                rez.getTur().getBaslangicTarihi() != null &&
                !rez.getTur().getBaslangicTarihi().isBefore(today)) {
                activeReservations.add(rez);
            }
        }
        return activeReservations;
    }
    
    public boolean deleteRezervasyon(Long rezervasyonID) {
        Rezervasyon rezervasyon = rezervasyonList.findById(rezervasyonID);
        if (rezervasyon == null) return false;
        
    
        Tur tur = rezervasyon.getTur();
        if (tur != null && turRepo != null) {
            tur.setKapasite(tur.getKapasite() + rezervasyon.getKisiSayisi());
            turRepo.update(tur);
        }
        
     
        Kullanici kullanici = rezervasyon.getKullanici();
        if (kullanici != null && kullaniciRepo != null) {
            kullanici.decreaseRezervasyonSayisi();
            kullaniciRepo.updateKullanici(kullanici);
        }
        

        rezervasyonList.removeById(rezervasyonID);
        Logger.log("Rezervasyon iptal edildi: ID " + rezervasyonID);
        return true;
    }
    

    public int deleteByKullaniciID(Long kullaniciID) {
        if (kullaniciID == null) return 0;
        int deleted = 0;
        for (Rezervasyon rez : new java.util.ArrayList<>(rezervasyonList.toList())) {
            if (kullaniciID.equals(rez.getKullaniciID())) {
                Tur tur = rez.getTur();
                if (tur != null && turRepo != null) {
                    tur.setKapasite(tur.getKapasite() + rez.getKisiSayisi());
                    turRepo.update(tur);
                }
                rezervasyonList.removeById(rez.getID());
                deleted++;
            }
        }
        return deleted;
    }

    public boolean rateRezervasyon(Long rezervasyonID, int puan) {
        Rezervasyon rezervasyon = rezervasyonList.findById(rezervasyonID);
        if (rezervasyon == null) return false;
        
        if (puan < 1 || puan > 10) {
            Logger.log("HATA: GeÃ§ersiz puan deÄŸeri: " + puan);
            return false;
        }
        
        rezervasyon.setPuan(puan);
        Logger.log("Rezervasyon puanlandÄ±: ID " + rezervasyonID + ", Puan: " + puan);
        return true;
    }

    public Rezervasyon getByID(Long id) { 
        return rezervasyonList.findById(id); 
    }
    
    public List<Rezervasyon> getAll() { 
        return rezervasyonList.toList(); 
    }
    

    public void bindTransientObjects(KullaniciRepository kRepo, TurRepository tRepo, MyStack<String> kStack, MyQueue<String> nQueue) {
        this.kullaniciRepo = kRepo; 
        this.turRepo = tRepo; 
        this.kuponStack = kStack; 
        this.notificationQueue = nQueue;
        
        
        for (Rezervasyon r : rezervasyonList.toArrayList()) {
            if (r.getKullaniciID() != null) {
                r.setKullanici(kRepo.getByID(r.getKullaniciID()));
            }
            if (r.getTurID() != null) {
                r.setTur(tRepo.getById(r.getTurID()));
            }
        }
        Logger.log("TÃ¼m rezervasyonlardaki transient alanlar baÄŸlandÄ±.");
    }
}