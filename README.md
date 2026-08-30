# DIKA Hadir — Mobile Attendance Automation Testing

Proyek automation testing untuk fitur presensi mobile pada platform DIKA Hadir Web Attendance System, dikembangkan sebagai final project Bootcamp Software Quality Assurance – Automation (Dicoding Juara Coding).

## Ruang Lingkup Pengujian
Fokus pengujian pada modul **User (Mobile)**:
- **History Absensi** — navigasi & tampilan riwayat kehadiran
- **Koreksi Absen** — pengajuan koreksi jam masuk/keluar
- **Absen Masuk/Keluar** — proses clock-in/clock-out termasuk permission 
  kamera & lokasi

## Tech Stack
| Layer | Teknologi |
|---|---|
| Automation Framework | Selenium WebDriver + Appium |
| Bahasa | Java |
| Test Runner | TestNG |
| Design Pattern | Page Object Model (POM) |
| Build Tool | Maven |

## Arsitektur Automation Framework
```mermaid
flowchart TD
    A[DIKA Hadir Web Attendance System] --> B[Selenium + Appium WebDriver]
    B --> C["BaseTest
    1. Driver Configuration
    2. WebView Context
    3. Permission Handling
    4. Wait Configuration
    5. Setup & Teardown"]
    C --> D[Page Object Layer]
    C --> E[Test Classes]
    D --> F[TestNG Runner
    Assertions, Test Execution, Test Suite]
    E --> F
    F --> G[Pass / Fail / Skip]
```

`BaseTest` menangani konfigurasi driver, WebView context switching, Android permission handling (kamera & lokasi), serta setup/teardown — dipakai bersama oleh Page Object Layer dan Test Classes agar tidak ada duplikasi kode inisialisasi.

## Project Structure
```
Selenium-Hadir/
├── .github/ # CI config
├── src/
│ ├── main/
│ └── test/
│ └── java/com/bella/juaracoding/
│ ├── pages/ # Page Object Layer
│ │ ├── LoginPage.java
│ │ ├── AbsenPage.java # Halaman absen masuk/keluar
│ │ ├── AbsenPage.java
│ │ ├── HistoryPage.java # Halaman riwayat absensi
│ │ ├── KoreksiAbsenPage.java # Halaman pengajuan koreksi
│ │ └── KoreksiFail.java # Skenario koreksi gagal/invalid
│ └── tests/ # Test Classes (TestNG)
│ ├── AbsenTest.java
│ ├── AbsenFailTest.java
│ ├── AbsenKeluarTest.java
│ ├── HistoryTest.java
│ ├── KoreksiAbsenTest.java
│ ├── KoreksiFailTest.java
│ └── BaseTest.java
└── pom.xml
```


## Skenario Pengujian
**History Absensi**
- Navigasi ke halaman history absensi melalui tombol Absensi
- Kembali ke halaman awal (home) dari halaman history

**Koreksi Absen**
- Navigasi ke halaman koreksi absen
- Pengajuan koreksi dengan data lengkap (tanggal, jam masuk/keluar, tipe absen) — *positif*
- Pengajuan koreksi tanpa mengisi data wajib — validasi warning muncul — *negatif*
- Kembali ke halaman awal dari halaman koreksi

**Absen Masuk**
- Permission handling kamera (Allow while visiting / Allow this time / Never allow)
- Validasi UI setelah izin kamera diberikan (jam auto, dropdown tipe absen, field note)
- Dropdown Tipe Absen terbatas pada 2 opsi: Work From Office (WFO) & Work From Home (WFH)
- Submit absen masuk dengan/tanpa Note terisi — keduanya harus tetap berhasil
- Skenario negatif: akses kamera ditolak (Never allow) → sistem menampilkan pesan gagal, tidak lanjut ke proses capture
- Skenario negatif: akses lokasi ditolak → absen gagal diproses dengan pesan error

**Absen Keluar**
- Navigasi ke halaman Absen Pulang
- Submit absen keluar dengan/tanpa Note — keduanya berhasil
- Validasi: tombol Keluar tidak tersedia jika user belum melakukan Absen Masuk

## Ringkasan Hasil Pengujian
23 test case dieksekusi untuk modul mobile (TCC.Hadir.138–160), mencakup 
skenario positif dan negatif (permission handling kamera/lokasi, validasi form, 
dan navigasi). Seluruh test case berstatus **Passed**.

## Peran Saya
QA Automation Engineer — merancang dan mengimplementasikan Page Object Model untuk modul mobile (Login, Absen, History, Koreksi Absen), menulis 23 test case mencakup skenario positif & negatif, serta menangani automation untuk Android permission handling (kamera & lokasi) dan WebView context switching menggunakan Selenium, Appium, dan TestNG.
