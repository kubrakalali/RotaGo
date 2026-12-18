# ✈️ RotaGo – Seyahat Acentesi Yönetim Sistemi

RotaGo, Java 21 ve JavaFX kullanılarak geliştirilmiş, seyahat acentesi operasyonlarını yönetmeye yönelik masaüstü bir uygulamadır.

Proje; kullanıcı yönetimi, tur listeleme, rezervasyon işlemleri, kupon sistemi ve yönetici işlemlerini tek bir uygulama üzerinden gerçekleştirmeyi amaçlar.

## 🚀 Özellikler

- **Kullanıcı Yönetimi:** Kullanıcı kayıt, giriş, profil ve hesap işlemleri.
- **Tur Yönetimi:** Turların listelenmesi ve yönetilmesi.
- **Rezervasyon Yönetimi:** Tur rezervasyonu oluşturma ve iptal işlemleri.
- **Kupon Sistemi:** Yönetici tarafından indirim kuponu oluşturma ve rezervasyonda kullanma.
- **Yönetici Paneli:** Kullanıcı ve rezervasyon yönetimi.
- **Veri Yönetimi:** Uygulama verilerinin yerel olarak saklanması.
- **Modern Arayüz:** JavaFX ve CSS ile tasarlanmış masaüstü arayüzü.

## 🛠️ Kullanılan Teknolojiler

| Teknoloji | Kullanım Amacı |
|---|---|
| Java 21 | Uygulama geliştirme |
| JavaFX | Masaüstü kullanıcı arayüzü |
| Maven | Proje ve bağımlılık yönetimi |
| FXML | Arayüz bileşenlerinin tanımlanması |
| CSS | Arayüz tasarımı |
| Git & GitHub | Versiyon kontrolü ve proje yönetimi |

## 🧠 Veri Yapıları

Projenin önemli özelliklerinden biri, temel veri yapılarının özel olarak uygulanmış olmasıdır.

- **Binary Search Tree (BST):** Kullanıcı kayıtlarının yönetimi.
- **Linked List:** Bağlı liste yapısı.
- **Stack:** Yığın tabanlı veri yönetimi.
- **Queue:** Kuyruk tabanlı veri yönetimi.

Bu yapılar, projenin veri yönetimi ve algoritma uygulamalarını desteklemektedir.

## 📁 Proje Yapısı

```text
RotaGo/
│
├── src/
│   └── acenta/
│       ├── ds/             # Veri yapıları
│       ├── model/          # Model sınıfları
│       ├── persistence/    # Veri erişim katmanı
│       ├── ui/             # JavaFX kontrolcüleri
│       └── util/           # Yardımcı sınıflar
│
├── resources/
│   ├── fxml/               # Arayüz dosyaları
│   ├── images/             # Görseller
│   └── styles/             # CSS dosyaları
│
├── pom.xml
├── README.md
└── .gitignore
```

## ⚙️ Kurulum ve Çalıştırma

### Gereksinimler

- JDK 21 veya üzeri
- Maven 3.9 veya üzeri
- JavaFX destekleyen masaüstü işletim sistemi

### Projeyi Klonlama

```bash
git clone https://github.com/kubrakalali/RotaGo.git
```

### Proje Dizinine Girme

```bash
cd RotaGo/AcentaProjesi
```

### Uygulamayı Çalıştırma

```bash
mvn clean javafx:run
```

Maven, gerekli bağımlılıkları indirerek uygulamayı çalıştırır.

## 🔧 Gerçekleştirilen İyileştirmeler

- BST karşılaştırmalarında aynı ad ve soyada sahip kullanıcılar için ID tabanlı ikincil sıralama eklendi.
- Kullanıcı silme ve güncelleme işlemleri iyileştirildi.
- Rezervasyon oluşturma sırasında geçersiz kişi sayısı ve geçmiş tarih kontrolleri eklendi.
- Rezervasyon iptalinde eksik nesnelerden kaynaklanabilecek hatalar önlendi.
- Kullanıcı silindiğinde ilişkili rezervasyonların temizlenmesi ve tur kapasitesinin güncellenmesi sağlandı.
- Yönetici tarafından kupon oluşturma ve rezervasyonda kullanma işlevleri eklendi.
- Tablo sütunlarının pencereye göre düzenlenmesi sağlandı.
- Ortak CSS temasıyla arayüz tasarımı yenilendi.
- Makineye özel JavaFX kütüphane yolları kaldırılarak Maven tabanlı taşınabilir proje yapısı oluşturuldu.

## 🔐 Güvenlik ve Kullanım Notları

- Bu proje eğitim ve portföy geliştirme amacıyla hazırlanmış bir masaüstü prototipidir.
- Gerçek müşteri verileri veya gerçek ödeme işlemleri için kullanılmamalıdır.
- Parola saklama mimarisi henüz uçtan uca güvenli parola hash sistemine dönüştürülmemiştir.
- Gerçek kullanım öncesinde BCrypt veya Argon2 gibi güvenli parola hash mekanizmaları uygulanmalıdır.
- Yönetici hesabı ve başlangıç parolası gibi hassas bilgiler herkese açık depolarda paylaşılmamalıdır.

## 🎯 Projenin Amacı

RotaGo projesiyle Java programlama, nesne yönelimli programlama, veri yapıları, algoritmalar, JavaFX arayüz geliştirme ve Maven proje yönetimi konularındaki bilgilerin uygulamalı olarak geliştirilmesi hedeflenmiştir.

---

**Project:** RotaGo – Travel Agency Management System  
**Language:** Java  
**UI Framework:** JavaFX  
**Build Tool:** Maven