package acenta.persistence;

import acenta.ds.MyBST;
import acenta.ds.MyQueue;
import acenta.ds.MyStack;
import acenta.model.Kullanici;
import acenta.util.KullaniciSearchType;
import acenta.util.Logger;
import acenta.util.Validator;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class KullaniciRepository implements Serializable {

    private static final long serialVersionUID = 1L;
    private final MyBST<Kullanici> bst;
    
    private transient MyStack<String> kuponStack;
    private transient MyQueue<String> notificationQueue;

    public KullaniciRepository(MyBST<Kullanici> bst, MyStack<String> stack, MyQueue<String> queue) {
        this.bst = bst;
        this.kuponStack = stack;
        this.notificationQueue = queue;
    }
    
    public void bindTransientObjects(MyStack<String> stack, MyQueue<String> queue) {
        this.kuponStack = stack;
        this.notificationQueue = queue;
    }

 
    public boolean updatePassword(Long kullaniciID, String yeniSifre) throws IllegalArgumentException {
        if (yeniSifre == null || yeniSifre.isEmpty()) {
            throw new IllegalArgumentException("Yeni ÅŸifre boÅŸ olamaz.");
        }

        Kullanici kullanici = getByID(kullaniciID);
        if (kullanici == null) {
            throw new IllegalArgumentException("KullanÄ±cÄ± bulunamadÄ±.");
        }

        if (!Validator.isValidPassword(yeniSifre)) {
            throw new IllegalArgumentException("Yeni ÅŸifre formatÄ± geÃ§ersiz: En az 8 karakter, 1 bÃ¼yÃ¼k harf, 1 rakam, 1 Ã¶zel karakter iÃ§ermelidir.");
        }

  
        if (kullanici.getSifre().equals(yeniSifre)) {
            Logger.log("Hata: Yeni ÅŸifre mevcut ÅŸifre ile aynÄ±.");
            throw new IllegalArgumentException("Yeni ÅŸifreniz, mevcut ÅŸifrenizle aynÄ± olamaz. LÃ¼tfen farklÄ± bir ÅŸifre belirleyiniz.");
        }
        
        kullanici.setSifre(yeniSifre);
        
        Logger.log("KullanÄ±cÄ± ÅŸifresi gÃ¼ncellendi: ID " + kullaniciID);
        return true;
    }
    
    public boolean add(Kullanici k) {
        if (k == null) return false;
        
        if (findByEmail(k.getEposta()) != null) {
            Logger.log("Hata: Bu e-posta zaten kullanÄ±mda: " + k.getEposta());
            return false;
        }
        
        if (findByTelefon(k.getTelefon()) != null) {
            Logger.log("Hata: Bu telefon numarasÄ± zaten kullanÄ±mda: " + k.getTelefon());
            return false;
        }
        
        bst.insert(k);
        Logger.log("KullanÄ±cÄ± eklendi: " + k.getEposta());
        return true;
    }
    
    public boolean updateKullanici(Kullanici k) {
        if (k == null) return false;
        
        Kullanici old = bst.findById(k.getID());
        if (old == null) {
            Logger.log("Hata: GÃ¼ncellenecek kullanÄ±cÄ± bulunamadÄ±. ID: " + k.getID());
            return false;
        }
        
        if (!old.getEposta().equals(k.getEposta())) {
            Kullanici existing = findByEmail(k.getEposta());
            if (existing != null && !existing.getID().equals(k.getID())) {
                Logger.log("Hata: Bu e-posta baÅŸka bir kullanÄ±cÄ± tarafÄ±ndan kullanÄ±lÄ±yor: " + k.getEposta());
                return false;
            }
        }
        
        if (!old.getTelefon().equals(k.getTelefon())) {
            Kullanici existing = findByTelefon(k.getTelefon());
            if (existing != null && !existing.getID().equals(k.getID())) {
                Logger.log("Hata: Bu telefon numarasÄ± baÅŸka bir kullanÄ±cÄ± tarafÄ±ndan kullanÄ±lÄ±yor: " + k.getTelefon());
                return false;
            }
        }
        
        // BST sıralaması ad/soyad üzerinden yapıldığı için isim değişince
        // eski düğüm kaldırılıp güncel nesne yeniden eklenmelidir.
        if (!old.getAdSoyad().equals(k.getAdSoyad())) {
            if (!bst.update(old, k)) return false;
            old = k;
        } else {
            old.setAd(k.getAd());
            old.setSoyad(k.getSoyad());
            old.setEposta(k.getEposta());
            old.setTelefonNo(k.getTelefon());
            old.setRezervasyonSayisi(k.getRezervasyonSayisi());
        }

        Logger.log("Kullanıcı güncellendi: ID " + k.getID());
        return true;
    }
    
    public boolean delete(Long id) {
        Kullanici k = getByID(id);
        if (k == null) {
            Logger.log("Hata: Silinecek kullanÄ±cÄ± bulunamadÄ±. ID: " + id);
            return false;
        }
        
        if (bst.remove(k) != null) {
            Logger.log("KullanÄ±cÄ± silindi: ID " + id + ", Eposta: " + k.getEposta());
            return true;
        }
        
        return false;
    }
    
    public Kullanici findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) return null;
        
        for (Kullanici k : bst.getSortedList()) {
            if (k.getEposta().equalsIgnoreCase(email)) {
                return k;
            }
        }
        return null;
    }
    
    public Kullanici findByTelefon(String telefon) {
        if (telefon == null || telefon.trim().isEmpty()) return null;

        String cleanTelefon = normalizeTelefon(telefon);

        for (Kullanici k : bst.getSortedList()) {
            if (normalizeTelefon(k.getTelefon()).equals(cleanTelefon)) {
                return k;
            }
        }
        return null;
    }

    private String normalizeTelefon(String telefon) {
        if (telefon == null) return "";
        String normalized = telefon.replaceAll("[^0-9]", "");
        if (normalized.startsWith("90") && normalized.length() == 12) {
            normalized = normalized.substring(2);
        }
        if (normalized.startsWith("0") && normalized.length() == 11) {
            normalized = normalized.substring(1);
        }
        return normalized;
    }

    public Kullanici getByID(Long id) { 
        return bst.findById(id); 
    }
    
    public List<Kullanici> getAll() { 
        return bst.getSortedList(); 
    }
    
    public List<Kullanici> search(String q, KullaniciSearchType type) {
        List<Kullanici> res = new ArrayList<>();
        if (q == null || q.trim().isEmpty()) return res;
        
        String query = q.toLowerCase();
        
        String cleanQuery = q.replaceAll("[^0-9]", "");

        for (Kullanici k : bst.getSortedList()) {
            if (type == KullaniciSearchType.AD_SOYAD && k.getAdSoyad().toLowerCase().contains(query)) {
                res.add(k);
            } else if (type == KullaniciSearchType.EPOSTA && k.getEposta().toLowerCase().contains(query)) {
                res.add(k);
            } 
         
            else if (type == KullaniciSearchType.TELEFON && k.getTelefon().contains(cleanQuery)) {
                res.add(k);
            }
        }
        return res;
    }
    
    public void pushKupon(String kuponKodu) {
        if (kuponStack != null) {
            kuponStack.push(kuponKodu);
        }
    }
}