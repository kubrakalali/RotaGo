package acenta.model;

import acenta.util.Validator;
import java.io.Serializable;

public class Kullanici implements Identifiable, Serializable { 
    
    private static final long serialVersionUID = 1L;
    
    private static Long nextID = 1L;

    private Long id;
    private String ad;
    private String soyad;
    private String eposta;
    private String telefon; 
    private String sifre;
    private int rezervasyonSayisi;

    public Kullanici(String ad, String soyad, String eposta, String telefon, String sifre) {
        
       
        if (!Validator.isValidName(ad)) {
            String message = Validator.getNameValidationMessage(ad);
            throw new IllegalArgumentException("Ad HatasÄ±: " + message);
        }
            

        if (!Validator.isValidSurname(soyad)) { 
            String message = Validator.getSurnameValidationMessage(soyad);
            throw new IllegalArgumentException("Soyad HatasÄ±: " + message);
        }
            
        if (!Validator.isValidEmail(eposta)) {
            String message = Validator.getEmailValidationMessage(eposta);
            throw new IllegalArgumentException("E-posta HatasÄ±: " + message);
        }
            
        if (!Validator.isValidTelefon(telefon)) {
            throw new IllegalArgumentException("Telefon HatasÄ±: Telefon numarasÄ± 10 haneli olmalÄ±dÄ±r.");
        }
            
        if (!Validator.isValidPassword(sifre)) {
            throw new IllegalArgumentException("Åžifre HatasÄ±: Åžifre en az 8 karakter, 1 bÃ¼yÃ¼k harf, 1 rakam ve 1 Ã¶zel karakter (!@#$%^&+=) iÃ§ermelidir.");
        }

        
        this.id = nextID++;
        this.ad = ad.trim();
        this.soyad = soyad.trim();
        this.eposta = eposta.trim().toLowerCase();
            
        
        String cleanTelefon = telefon.replaceAll("[^0-9]", "");
        if (cleanTelefon.startsWith("0")) {
            cleanTelefon = cleanTelefon.substring(1);
        }
        this.telefon = cleanTelefon;
            
        this.sifre = sifre;
        this.rezervasyonSayisi = 0;
    }

    public static void setNextID(long newID) { 
        nextID = newID; 
    }
    

    @Override public Long getID() { return id; }
    @Override public void setID(Long id) { this.id = id; }
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public String getEposta() { return eposta; }
    public String getTelefon() { return telefon; } 
    public String getTelefonNo() { return telefon; } 
    public String getSifre() { return sifre; }
    public int getRezervasyonSayisi() { return rezervasyonSayisi; }
    public String getAdSoyad() { return ad + " " + soyad; }
        
  
    public void setAd(String ad) {
        if (!Validator.isValidName(ad)) {
            String message = Validator.getNameValidationMessage(ad); 
            throw new IllegalArgumentException("Ad HatasÄ±: " + message);
        }
        this.ad = ad.trim();
    }
        
    public void setSoyad(String soyad) {
        if (!Validator.isValidSurname(soyad)) { 
            String message = Validator.getSurnameValidationMessage(soyad); 
            throw new IllegalArgumentException("Soyad HatasÄ±: " + message);
        }
        this.soyad = soyad.trim();
    }

    public void setEposta(String eposta) {
        if (!Validator.isValidEmail(eposta)) {
            String message = Validator.getEmailValidationMessage(eposta);
            throw new IllegalArgumentException("E-posta HatasÄ±: " + message);
        }
        this.eposta = eposta.trim().toLowerCase();
    }
        
    
    public void setTelefonNo(String telefon) { 
        if (!Validator.isValidTelefon(telefon)) {
            throw new IllegalArgumentException("Telefon HatasÄ±: Telefon numarasÄ± 10 haneli olmalÄ±dÄ±r.");
        }
        
        String cleanTelefon = telefon.replaceAll("[^0-9]", "");
        if (cleanTelefon.startsWith("0")) {
            cleanTelefon = cleanTelefon.substring(1);
        }
        this.telefon = cleanTelefon;
    }
        
    public void setSifre(String sifre) {
        if (!Validator.isValidPassword(sifre)) {
            throw new IllegalArgumentException("Åžifre HatasÄ±: Åžifre en az 8 karakter, 1 bÃ¼yÃ¼k harf, 1 rakam ve 1 Ã¶zel karakter iÃ§ermelidir!");
        }
        this.sifre = sifre;
    }

   
    public void setRezervasyonSayisi(int sayi) {
        if (sayi < 0) {
            throw new IllegalArgumentException("Rezervasyon sayÄ±sÄ± negatif olamaz.");
        }
        this.rezervasyonSayisi = sayi;
    }

    public void increaseRezervasyonSayisi() { 
        this.rezervasyonSayisi++; 
    }
        
    public void decreaseRezervasyonSayisi() { 
        this.rezervasyonSayisi = Math.max(0, this.rezervasyonSayisi - 1); 
    }
}