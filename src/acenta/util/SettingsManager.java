package acenta.util;

import java.io.*;
import java.util.Properties;

public class SettingsManager {
    private static SettingsManager instance;
    private final Properties settings;
    private static final String SETTINGS_FILE = "app_settings.properties";

    private SettingsManager() {
        settings = new Properties();
        loadSettings();
    }

    public static SettingsManager getInstance() {
        if (instance == null) {
            instance = new SettingsManager();
        }
        return instance;
    }

    private void loadSettings() {
        try (InputStream input = new FileInputStream(SETTINGS_FILE)) {
            settings.load(input);
        } catch (IOException ex) {
        
            System.out.println("Ayarlar dosyası bulunamadı. Yeni dosya oluşturulacak.");
            settings.setProperty("remember_me", "false");
            settings.setProperty("remembered_email", "");
        }
    }

    public void saveSettings() {
        try (OutputStream output = new FileOutputStream(SETTINGS_FILE)) {
            settings.store(output, "Uygulama Ayarları");
        } catch (IOException io) {
            io.printStackTrace();
        }
    }

    public String getSetting(String key) {
        return settings.getProperty(key);
    }

    public void setSetting(String key, String value) {
        settings.setProperty(key, value);
    }
}