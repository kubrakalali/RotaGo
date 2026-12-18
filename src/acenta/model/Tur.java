package acenta.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Tur implements Identifiable {
    private static final long serialVersionUID = 1L;
    private static Long nextID = 1001L; 

    private Long id;
    private String ad;
    private String kategori;
    private String aciklama; 
    private double fiyat;
    private LocalDate baslangicTarihi;
    private int kapasite;

    public Tur(String ad, String kategori, String aciklama, double fiyat, LocalDate baslangicTarihi, int kapasite) {
        this.id = nextID++; 
        this.ad = ad;
        this.kategori = kategori;
        this.aciklama = aciklama;
        this.fiyat = fiyat;
        this.baslangicTarihi = baslangicTarihi;
        this.kapasite = kapasite;
    }
    
    public static void setNextID(long newID) { 
        nextID = newID; 
    }
    
    @Override 
    public Long getID() { 
        return id; 
    }
    
    @Override 
    public void setID(Long id) { 
        this.id = id; 
    }


    public String getAd() { 
        return ad; 
    } 
    
    public String getKategori() { 
        return kategori; 
    }
    
   
    public String getAciklama() { 
        return aciklama; 
    }
   
    public String getBolge() { 
        return aciklama; 
    }
    
    public double getFiyat() { 
        return fiyat; 
    }
    
    public int getKapasite() { 
        return kapasite; 
    }
    
    public void setKapasite(int kapasite) { 
        this.kapasite = kapasite; 
    }
    
    public LocalDate getBaslangicTarihi() { 
        return baslangicTarihi; 
    }
    
    @Override
    public String toString() {
        return ad + " (Kalan: " + kapasite + ")"; 
    }
}