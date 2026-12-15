# Gezegen Robotu Simülatörü (Planetary Robot Simulator)

Java ve Swing kullanılarak geliştirilmiş, farklı gezegen zeminlerinde çeşitli gövde tiplerine sahip robotların hareketlerini ve enerji/durum yönetimini görselleştiren ızgara tabanlı bir simülasyon uygulaması.

## Özellikler

- **Görsel Simülasyon Arayüzü (Swing):** Izgara harita üzerinde robotun anlık konumunu, yönünü ve zemin tiplerini canlı olarak takip etme.
- **Adım Adım Kontrol:** Simülasyonu başlatma, duraklatma, adım adım ilerletme ve geri alma.
- **Dosyadan Yükleme ve Düzenleme:** Harita (`harita.txt`, `ornek_harita.txt`) ve komut (`komutlar.txt`, `ornek_komutlar.txt`) dosyalarını okuma ve arayüz üzerinden düzenleme.
- **Modüler Mimari:** Gövde, zemin ve komut tipleri için Factory (Fabrika) tasarım deseni.

## Robot Gövde Tipleri

- **Amfibi Gövde** (`AmfibiGovde`)
- **Havalı Gövde** (`HavaliGovde`)
- **Kızaklı Gövde** (`KizakliGovde`)
- **Paletli Gövde** (`PaletliGovde`)
- **Sıçrayan Gövde** (`SicrayanGovde`)

## Zemin Tipleri

- **Düz Zemin** (`DuzZemin`)
- **Engel** (`Engel`)
- **Buz Kabuğu** (`BuzKabugu`)
- **Çamur Deryası** (`CamurDeryasi`)
- **Kraterli Kaya** (`KraterliKaya`)
- **Metan Gölü** (`MetanGolu`)
- **Toz Fırtınası** (`TozFirtinasi`)
- **Teslim Rampası** (`TeslimRampasi`)

## Komutlar

- **İleri Git** (`IleriGitKomutu`)
- **Sağa Dön** (`SagaDonKomutu`)
- **Sola Dön** (`SolaDonKomutu`)

## Proje Yapısı

```text
src/com/gezegen/
├── Main.java                  # Uygulama giriş noktası
├── constants/                 # Simülasyon sabitleri
├── exception/                 # Özel istisna sınıfları
├── io/                        # Harita ve komut dosyası okuyucuları
├── model/
│   ├── Robot.java             # Robot modeli, yön ve durum
│   ├── body/                  # Robot gövde tipleri ve GovdeFabrikasi
│   ├── command/               # Hareket komutları ve KomutFabrikasi
│   └── terrain/               # Zemin tipleri ve ZeminFabrikasi
├── simulation/                # Izgara harita ve simülasyon yöneticisi
└── ui/                        # Swing arayüz bileşenleri ve tema
```

## Derleme ve Çalıştırma

### Windows (`calistir.bat` ile)

```bat
calistir.bat
```

### Manuel Derleme ve Çalıştırma

```bash
javac -encoding UTF-8 -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out com.gezegen.Main
```
