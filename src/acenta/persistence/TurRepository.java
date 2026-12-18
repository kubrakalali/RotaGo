package acenta.persistence;

import acenta.ds.MyLinkedList;
import acenta.model.Tur;
import acenta.util.Logger;

import java.io.Serializable;
import java.util.List;

public class TurRepository implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private final MyLinkedList<Tur> list;

    public TurRepository(MyLinkedList<Tur> list) {
        this.list = list;
    }
    
    public boolean add(Tur t) {
        if (t == null) {
            Logger.log("Hata: Tur null olamaz.");
            return false;
        }
        
        if (t.getFiyat() <= 0 || t.getKapasite() <= 0) {
            Logger.log("Hata: Tur fiyatÄ±/kapasitesi sÄ±fÄ±rdan bÃ¼yÃ¼k olmalÄ±dÄ±r.");
            return false;
        }
        
        list.add(t);
        Logger.log("Yeni Tur Eklendi: " + t.getAd());
        return true;
    }
    
    public boolean update(Tur t) {
        if (t == null) return false;
        
        Tur existing = list.findById(t.getID());
        if (existing == null) {
            Logger.log("Hata: GÃ¼ncellenecek tur bulunamadÄ±. ID: " + t.getID());
            return false;
        }
        
        list.update(existing, t);
        Logger.log("Tur gÃ¼ncellendi: ID " + t.getID());
        return true;
    }
    
    public boolean remove(Tur t) {
        if (t == null) return false;
        
        Tur removed = list.removeById(t.getID());
        if (removed != null) {
            Logger.log("Tur silindi: ID " + t.getID());
            return true;
        }
        
        Logger.log("Hata: Silinecek tur bulunamadÄ±. ID: " + t.getID());
        return false;
    }

    public List<Tur> getAll() {
        return list.toList();
    }
    
    public Tur getById(long id) {
        return list.findById(id);
    }
}