package acenta.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public class Validator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,6}$"
    );

    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@#$%^&+=!.*?]).{8,}$"
    );

    private static final Pattern NAME_CHARS_PATTERN = Pattern.compile(
        "^[a-zA-ZğüşöçİĞÜŞÖÇıİ ]+$"
    );

    private static final Set<String> INVALID_NAMES = new HashSet<>(Arrays.asList(
        "asdf", "qwerty", "aaa", "bbb", "ccc", "ddd", "eee", "fff", 
        "abcd", "abcde", "abc", "test", "deneme", "qwe", "asd", "zxc",
        "aaaa", "bbbb", "cccc", "dddd", "eeee", "ffff", "gggg", 
        "user", "root", "null", "none", "unknown", "anonim",
        "qwert", "asdfg", "zxcvb", "1234", "12345", "9876", "qweqwe",
        "sxdc", "dfgh", "ghjk", "cvbn", "dfg", "fgh", "ghj", "hjk",
        "zxcv", "qazxsw", "qawsedrf", "qwertz", "dfghj", "cvbnm",
        "sxdcfghjk", "fdsa", "jkl", "mnb", "vbn", "bnm"
    ));

    private static final Set<String> INVALID_EMAIL_DOMAINS = new HashSet<>(Arrays.asList(
        "test.com", "example.com", "temp.com", "fake.com", "asdf.com",
        "qwerty.com", "aaa.com", "bbb.com", "deneme.com"
    ));

    // ✅ GÜÇLENDİRİLMİŞ: QWERTY klavye dizilimleri (Türkçe Q klavye)
    private static final String[] KEYBOARD_SEQUENCES = {
        // Üst sıra
        "qwertyuıopğü", "qwert", "werty", "ertyu", "rtyuı", "tyuıo", "yuıop", "uıopğ", "ıopğü",
        // Orta sıra  
        "asdfghjklşi", "asdfg", "sdfgh", "dfghj", "fghjk", "ghjkl", "hjklş", "jklşi",
        // Alt sıra
        "zxcvbnmöç", "zxcvb", "xcvbn", "cvbnm", "vbnmö", "bnmöç",
        // Ters yönler
        "üğpoıu", "poıuy", "oıuyt", "ıuytr", "iüğpo", "lkjhg", "kjhgf", "jhgfd", "hgfds", "gfdsa",
        "mnbvc", "nbvcx", "bvcxz", "çömnb", "ömnbv",
        // Dikey dizilimler
        "qaz", "wsx", "edc", "rfv", "tgb", "yhn", "ujm", "ıkö", "olç",
        // Özel kombinasyonlar
        "qweqwe", "asdasd", "zxczxc", "qweasd", "asdqwe", "zxcasd"
    };

    // ✅ YENİ: Anlamsız harf tekrarı kontrolü
    private static final Pattern MEANINGLESS_PATTERN = Pattern.compile(
        "(.)\\1{2,}|" +  // 3+ aynı harf tekrarı: aaa, bbb
        "([a-z]{2,})\\2{2,}"  // 2+ karakter bloğu tekrarı: abab, 123123
    );

    public static boolean isValidName(String name) {
        return performNameValidation(name, 2, 30, true); 
    }

    public static boolean isValidSurname(String surname) {
        return performNameValidation(surname, 2, 40, true);
    }
    
    private static boolean performNameValidation(String text, int minLength, int maxLength, boolean checkVowel) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }

        String trimmed = text.trim();

        if (trimmed.length() < minLength || trimmed.length() > maxLength) {
            return false;
        }

        // Rakam kontrolü
        if (trimmed.matches(".*\\d.*")) {
             return false;
        }

        // Karakter kontrolü (sadece harf ve boşluk)
        if (!NAME_CHARS_PATTERN.matcher(trimmed).matches()) {
            return false;
        }

        String lowerText = trimmed.toLowerCase().replaceAll("\\s+", "");

        // Yasaklı kelime kontrolü
        if (INVALID_NAMES.contains(lowerText)) {
            return false;
        }

        // ✅ GÜÇLENDİRİLDİ: Aynı harften 3+ tekrar kontrolü
        if (hasConsecutiveChars(lowerText, 3)) {
            return false;
        }

        // ✅ GÜÇLENDİRİLDİ: Anlamsız tekrar kontrolü
        if (MEANINGLESS_PATTERN.matcher(lowerText).find()) {
            return false;
        }

        // ✅ GÜÇLENDİRİLDİ: Klavye dizilimi kontrolü
        if (containsKeyboardSequence(lowerText, 4)) {
            return false;
        }

        // ✅ YENİ: Aşırı uzun tek kelime kontrolü
        if (lowerText.length() > 15 && !lowerText.contains(" ")) {
            // 15+ karakter tek kelime ise sesli harf oranı kontrolü
            if (!hasReasonableVowelRatio(lowerText)) {
                return false;
            }
        }

        // Sesli harf kontrolü
        if (checkVowel && !hasVowel(lowerText)) {
            return false;
        }

        return true;
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;

        String trimmed = email.trim();
        
        // Admin email'i için özel kontrol
        if (trimmed.equalsIgnoreCase("admin@rotago.com")) {
            return true;
        }
        
        // Büyük harf kontrolü
        if (trimmed.matches(".*[A-Z].*")) {
            return false;
        }

        if (trimmed.length() > 50) return false;

        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            return false;
        }

        int atIndex = trimmed.indexOf('@');
        
        if (atIndex == -1 || trimmed.substring(0, atIndex).length() < 2) {
            return false;
        }

        String localPart = trimmed.substring(0, atIndex).toLowerCase();
        String domain = trimmed.substring(atIndex + 1).toLowerCase();

        // Admin kontrolü
        if (localPart.equals("admin") && domain.equals("rotago.com")) {
            return true;
        }

        if (localPart.length() >= 4 && INVALID_NAMES.contains(localPart)) {
            return false;
        }

        if (INVALID_EMAIL_DOMAINS.contains(domain)) {
            return false;
        }

        return true;
    }

    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public static boolean isValidTelefon(String telefon) {
        if (telefon == null) return false;
        String cleanPhone = telefon.replaceAll("[^0-9]", "");
        return cleanPhone.length() == 10 && cleanPhone.charAt(0) == '5';
    }

    // ✅ GÜÇLENDİRİLDİ: Tur adı validasyonu - daha sıkı kontrol
    public static boolean isValidTurAdi(String turAdi) {
        if (turAdi == null || turAdi.trim().isEmpty()) {
            return false;
        }

        String trimmed = turAdi.trim();

        // Karakter sınırı: 3-50 (100 çok uzun!)
        if (trimmed.length() < 3 || trimmed.length() > 50) {
            return false;
        }

        // Rakam kontrolü
        if (trimmed.matches(".*\\d.*")) {
            return false;
        }

        // Karakter kontrolü
        if (!NAME_CHARS_PATTERN.matcher(trimmed).matches()) {
            return false;
        }

        String lowerText = trimmed.toLowerCase().replaceAll("\\s+", "");

        // Yasaklı kelime kontrolü
        if (INVALID_NAMES.contains(lowerText)) {
            return false;
        }

        // Aynı harften 4+ tekrar kontrolü (tur adı için daha toleranslı)
        if (hasConsecutiveChars(lowerText, 4)) {
            return false;
        }

        // Anlamsız tekrar kontrolü
        if (MEANINGLESS_PATTERN.matcher(lowerText).find()) {
            return false;
        }

        // ✅ GÜÇLENDİRİLDİ: Klavye dizilimi kontrolü (5+ karakter)
        if (containsKeyboardSequence(lowerText, 5)) {
            return false;
        }

        // ✅ YENİ: Çok uzun tek kelime kontrolü
        if (lowerText.length() > 20) {
            if (!hasReasonableVowelRatio(lowerText)) {
                return false;
            }
        }

        return true;
    }

    public static boolean isValidFiyat(double fiyat) {
        return fiyat > 0 && fiyat < 50000;
    }

    // ✅ GÜÇLENDİRİLDİ: Ardışık karakter kontrolü
    private static boolean hasConsecutiveChars(String text, int count) {
        if (text == null || text.length() < count) return false;
        
        for (int i = 0; i <= text.length() - count; i++) {
            char c = text.charAt(i);
            boolean allSame = true;
            for (int j = 1; j < count; j++) {
                if (text.charAt(i + j) != c) {
                    allSame = false;
                    break;
                }
            }
            if (allSame) return true;
        }
        return false;
    }

    // ✅ YENİ: Gelişmiş klavye dizilimi kontrolü
    private static boolean containsKeyboardSequence(String text, int minLength) {
        if (text == null || text.length() < minLength) return false;
        
        String lowerText = text.toLowerCase();
        
        // Tüm klavye dizilimlerini kontrol et
        for (String sequence : KEYBOARD_SEQUENCES) {
            // İleri yön kontrolü
            for (int i = 0; i <= sequence.length() - minLength; i++) {
                String subSeq = sequence.substring(i, i + minLength);
                if (lowerText.contains(subSeq)) {
                    return true;
                }
            }
            
            // Geri yön kontrolü
            String reversed = new StringBuilder(sequence).reverse().toString();
            for (int i = 0; i <= reversed.length() - minLength; i++) {
                String subSeq = reversed.substring(i, i + minLength);
                if (lowerText.contains(subSeq)) {
                    return true;
                }
            }
        }
        
        return false;
    }

    // Sesli harf kontrolü
    private static boolean hasVowel(String text) {
        if (text == null) return false;
        String lower = text.toLowerCase();
        return lower.matches(".*[aeıioöuü].*");
    }

    // ✅ YENİ: Sesli harf oranı kontrolü (çok uzun anlamsız kelimeler için)
    private static boolean hasReasonableVowelRatio(String text) {
        if (text == null || text.isEmpty()) return false;
        
        int vowelCount = 0;
        int consonantCount = 0;
        
        String lower = text.toLowerCase();
        for (char c : lower.toCharArray()) {
            if ("aeıioöuü".indexOf(c) >= 0) {
                vowelCount++;
            } else if (Character.isLetter(c)) {
                consonantCount++;
            }
        }
        
        int totalLetters = vowelCount + consonantCount;
        if (totalLetters == 0) return false;
        
        double vowelRatio = (double) vowelCount / totalLetters;
        
        // Sesli harf oranı %20-%60 arasında olmalı (Türkçe ortalama %43)
        return vowelRatio >= 0.20 && vowelRatio <= 0.60;
    }

    // ========== MESAJ METODLARİ ==========

    private static String getNameValidationMessageInternal(String text, String fieldName, int minLength, int maxLength, boolean checkVowel) {
        if (text == null || text.trim().isEmpty()) {
            return fieldName + " boş olamaz.";
        }
        String trimmed = text.trim();
        
        if (trimmed.length() < minLength) {
            return fieldName + " en az " + minLength + " karakter olmalıdır.";
        }
        if (trimmed.length() > maxLength) {
            return fieldName + " en fazla " + maxLength + " karakter olmalıdır.";
        }
        
        if (trimmed.matches(".*\\d.*")) {
            return fieldName + " rakam içeremez.";
        }
        
        if (!NAME_CHARS_PATTERN.matcher(trimmed).matches()) {
            return fieldName + " sadece harf ve boşluk içermelidir (özel karakter kullanılamaz).";
        }
        
        String lowerText = trimmed.toLowerCase().replaceAll("\\s+", "");

        if (INVALID_NAMES.contains(lowerText)) {
            return "Lütfen gerçek bir " + fieldName.toLowerCase() + " giriniz.";
        }

        if (hasConsecutiveChars(lowerText, 3)) {
            return fieldName + " içinde ardışık aynı harfler kullanılamaz (örn: aaa, bbb).";
        }

        if (MEANINGLESS_PATTERN.matcher(lowerText).find()) {
            return fieldName + " anlamsız tekrar içeremez.";
        }

        if (containsKeyboardSequence(lowerText, 4)) {
            return "Lütfen anlamlı bir " + fieldName.toLowerCase() + " giriniz (klavye dizilimi kullanılamaz).";
        }

        if (lowerText.length() > 15 && !hasReasonableVowelRatio(lowerText)) {
            return "Lütfen anlamlı bir " + fieldName.toLowerCase() + " giriniz.";
        }

        if (checkVowel && !hasVowel(lowerText)) {
            return fieldName + " en az bir sesli harf içermelidir.";
        }

        return "Geçerli " + fieldName.toLowerCase() + ".";
    }

    public static String getNameValidationMessage(String name) {
        return getNameValidationMessageInternal(name, "İsim", 2, 30, true);
    }

    public static String getSurnameValidationMessage(String surname) {
        return getNameValidationMessageInternal(surname, "Soyadı", 2, 40, true);
    }
    
    public static String getEmailValidationMessage(String email) {
        if (email == null || email.trim().isEmpty()) return "E-posta boş olamaz.";

        String trimmed = email.trim();
        
        if (trimmed.equalsIgnoreCase("admin@rotago.com")) {
            return "Geçerli e-posta (Admin).";
        }
        
        if (trimmed.matches(".*[A-Z].*")) {
            return "E-posta adresi büyük harf içeremez. Lütfen küçük harf kullanınız.";
        }
        
        int atIndex = trimmed.indexOf('@');

        if (trimmed.length() > 50) return "E-posta en fazla 50 karakter olmalıdır.";
        
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            return "Geçerli bir e-posta adresi giriniz (örn: ahmet@gmail.com).";
        }

        if (atIndex == -1 || trimmed.substring(0, atIndex).length() < 2) {
            return "E-posta adresi @ işaretinden önce en az 2 karakter içermelidir.";
        }
        
        String localPart = trimmed.substring(0, atIndex).toLowerCase();
        
        if (localPart.length() >= 4 && INVALID_NAMES.contains(localPart)) {
            return "E-posta kullanıcı adı kısmı anlamsız kelime içeremez.";
        }

        String domain = trimmed.substring(atIndex + 1).toLowerCase();
        if (INVALID_EMAIL_DOMAINS.contains(domain)) {
            return "Lütfen geçerli bir e-posta domaini kullanınız.";
        }

        return "Geçerli e-posta.";
    }

    public static String getTurAdiValidationMessage(String turAdi) {
        if (turAdi == null || turAdi.trim().isEmpty()) {
            return "Tur adı boş olamaz.";
        }
        
        String trimmed = turAdi.trim();
        
        if (trimmed.length() < 3) {
            return "Tur adı en az 3 karakter olmalıdır.";
        }
        if (trimmed.length() > 50) {
            return "Tur adı en fazla 50 karakter olmalıdır.";
        }
        
        if (trimmed.matches(".*\\d.*")) {
            return "Tur adı rakam içeremez.";
        }
        
        if (!NAME_CHARS_PATTERN.matcher(trimmed).matches()) {
            return "Tur adı sadece harf ve boşluk içermelidir (özel karakter kullanılamaz).";
        }
        
        String lowerText = trimmed.toLowerCase().replaceAll("\\s+", "");

        if (INVALID_NAMES.contains(lowerText)) {
            return "Lütfen gerçek bir tur adı giriniz.";
        }

        if (hasConsecutiveChars(lowerText, 4)) {
            return "Tur adı içinde ardışık aynı harfler kullanılamaz.";
        }

        if (MEANINGLESS_PATTERN.matcher(lowerText).find()) {
            return "Tur adı anlamsız tekrar içeremez.";
        }

        if (containsKeyboardSequence(lowerText, 5)) {
            return "Lütfen anlamlı bir tur adı giriniz (klavye dizilimi kullanılamaz).";
        }

        if (lowerText.length() > 20 && !hasReasonableVowelRatio(lowerText)) {
            return "Lütfen anlamlı bir tur adı giriniz.";
        }

        return "Geçerli tur adı.";
    }
}