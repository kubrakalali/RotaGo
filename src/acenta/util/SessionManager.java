package acenta.util;

import acenta.model.Kullanici;

public class SessionManager {

    private static SessionManager instance;
    private Kullanici loggedInUser;
 
    // ✅ DÜZELTİLDİ: Email adresi tutarlı hale getirildi
    public static final String ADMIN_EMAIL = "admin@rotago.com";

    private SessionManager() {
        
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(Kullanici user) {
        this.loggedInUser = user;
        Logger.log("Kullanıcı giriş yaptı: " + user.getAdSoyad());
    }

    public void logout() {
        if (loggedInUser != null) {
            Logger.log("Kullanıcı çıkış yaptı: " + loggedInUser.getAdSoyad());
        }
        this.loggedInUser = null;
    }

    public Kullanici getLoggedInUser() {
        return loggedInUser;
    }

    public boolean isLoggedIn() {
        return loggedInUser != null;
    }
    
    public boolean isAdmin() {
        return loggedInUser != null && loggedInUser.getEposta().equalsIgnoreCase(ADMIN_EMAIL);
    }
}