package acenta.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Rezervasyon implements Identifiable {
    private static final long serialVersionUID = 1L;

    private static Long nextID = 10001L; 

    private Long id;
    private transient Kullanici kullanici; 
    private transient Tur tur;
    
    private Long kullaniciID; 
    private Long turID;

    private int kisiSayisi;
    private double toplamFiyat;
    private LocalDate rezervasyonTarihi;
    private int puan;
    
 
    private boolean odemeYapildi;
    private Long odemeID; 
    public Rezervasyon(Kullanici kullanici, Tur tur, int kisiSayisi) {
        this.id = nextID++;
        this.kullanici = kullanici;
        this.tur = tur;
        this.kisiSayisi = kisiSayisi;
        this.rezervasyonTarihi = LocalDate.now();
        this.toplamFiyat = tur.getFiyat() * kisiSayisi;
        this.puan = 0;
        this.odemeYapildi = false; 
        this.odemeID = null;
        
        this.kullaniciID = kullanici.getID();
        this.turID = tur.getID();
    }
    
    public static void setNextID(long newID) { nextID = newID; }
    
    @Override public Long getID() { return id; }
    @Override public void setID(Long id) { this.id = id; }
    
    public Long getKullaniciID() { return kullaniciID; }
    public Long getTurID() { return turID; }

    public void setKullanici(Kullanici kullanici) { this.kullanici = kullanici; }
    public void setTur(Tur tur) { this.tur = tur; }

    public Kullanici getKullanici() { return kullanici; }
    public Tur getTur() { return tur; }
    public int getKisiSayisi() { return kisiSayisi; }
    public double getToplamFiyat() { return toplamFiyat; }
    public void setToplamFiyat(double toplamFiyat) { if (toplamFiyat < 0) throw new IllegalArgumentException("Toplam fiyat negatif olamaz."); this.toplamFiyat = toplamFiyat; }
    public LocalDate getRezervasyonTarihi() { return rezervasyonTarihi; }
    public int getPuan() { return puan; }
    public void setPuan(int puan) { this.puan = puan; }
    
    
    public boolean isOdemeYapildi() { return odemeYapildi; }
    public void setOdemeYapildi(boolean odemeYapildi) { this.odemeYapildi = odemeYapildi; }
    public Long getOdemeID() { return odemeID; }
    public void setOdemeID(Long odemeID) { this.odemeID = odemeID; }
}