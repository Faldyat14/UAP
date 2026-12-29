# Sistem Manajemen Penyewaan Alat Outdoor & Camping

Aplikasi desktop **Java Swing** untuk memenuhi **UAP Pemrograman Lanjut (Modul 1-6)**.

## Isi Proyek
- `src/model/` — `AlatOutdoor.java`, `TransaksiSewa.java`
- `src/repository/` — `CsvRepository.java` (persistensi `.csv` dengan konstanta header & `System.lineSeparator()`)
- `src/service/` — `RentalService.java` (`ArrayList`, `Comparator`, `LocalDate`, `trim()` & null-check)
- `src/ui/` — `MainFrame.java` (4 halaman Swing dengan `CardLayout` & UI modern)
- `data/` — `alat_outdoor.csv`, `riwayat_sewa.csv`

## Cara Menjalankan
1. Ekstrak `OutdoorRentalApp-v3.zip`.
2. Buka folder `OutdoorRentalApp-v3` di **IntelliJ IDEA**.
3. Pastikan folder `src` ditandai sebagai **Sources Root**.
4. Jalankan `src/ui/MainFrame.java`.
