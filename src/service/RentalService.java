package service;

import model.AlatOutdoor;
import model.TransaksiSewa;
import repository.CsvRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;

public class RentalService {
    private static final double DENDA_PER_HARI = 15000.0;

    private final CsvRepository repo;
    private final ArrayList<AlatOutdoor> daftarAlat;
    private final ArrayList<TransaksiSewa> daftarTransaksi;

    public RentalService() {
        this.repo = new CsvRepository();
        this.daftarAlat = repo.loadAlat();
        this.daftarTransaksi = repo.loadTransaksi();
    }

    public ArrayList<AlatOutdoor> getDaftarAlat() { return daftarAlat; }
    public ArrayList<TransaksiSewa> getDaftarTransaksi() { return daftarTransaksi; }

    public AlatOutdoor findAlatById(String id) {
        for (AlatOutdoor a : daftarAlat) {
            if (a.getId().equalsIgnoreCase(id.trim())) return a;
        }
        return null;
    }

    public void tambahAlat(AlatOutdoor alat) throws IOException {
        if (findAlatById(alat.getId()) != null) {
            throw new IllegalArgumentException("ID Alat sudah digunakan: " + alat.getId());
        }
        daftarAlat.add(alat);
        repo.saveAlat(daftarAlat);
    }

    public void updateAlat(AlatOutdoor updated) throws IOException {
        AlatOutdoor existing = findAlatById(updated.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Alat tidak ditemukan: " + updated.getId());
        }
        existing.setNama(updated.getNama());
        existing.setKategori(updated.getKategori());
        existing.setTarifHarian(updated.getTarifHarian());
        existing.setStok(updated.getStok());
        existing.setKondisi(updated.getKondisi());
        repo.saveAlat(daftarAlat);
    }

    public void hapusAlat(String id) throws IOException {
        AlatOutdoor target = findAlatById(id);
        if (target == null) {
            throw new IllegalArgumentException("Alat tidak ditemukan: " + id);
        }
        daftarAlat.remove(target);
        repo.saveAlat(daftarAlat);
    }

    public ArrayList<AlatOutdoor> searchAndSortAlat(String keyword, String sortBy) {
        ArrayList<AlatOutdoor> result = new ArrayList<>();
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        for (AlatOutdoor a : daftarAlat) {
            if (q.isEmpty()
                    || a.getId().toLowerCase().contains(q)
                    || a.getNama().toLowerCase().contains(q)
                    || a.getKategori().toLowerCase().contains(q)) {
                result.add(a);
            }
        }
        if ("Tarif Termurah".equals(sortBy)) {
            result.sort(Comparator.comparingDouble(AlatOutdoor::getTarifHarian));
        } else if ("Tarif Termahal".equals(sortBy)) {
            result.sort(Comparator.comparingDouble(AlatOutdoor::getTarifHarian).reversed());
        } else if ("Stok Terbanyak".equals(sortBy)) {
            result.sort(Comparator.comparingInt(AlatOutdoor::getStok).reversed());
        } else {
            result.sort(Comparator.comparing(AlatOutdoor::getNama, String.CASE_INSENSITIVE_ORDER));
        }
        return result;
    }

    public TransaksiSewa buatTransaksiSewa(String kode, String idAlat, String penyewa,
                                           LocalDate tglPinjam, LocalDate tglKembali) throws IOException {
        AlatOutdoor alat = findAlatById(idAlat);
        if (alat == null) throw new IllegalArgumentException("Alat tidak ditemukan: " + idAlat);
        if (alat.getStok() <= 0) throw new IllegalStateException("Stok alat habis untuk: " + alat.getNama());

        long hari = ChronoUnit.DAYS.between(tglPinjam, tglKembali);
        if (hari <= 0) throw new IllegalArgumentException("Tanggal kembali harus setelah tanggal pinjam.");

        double total = hari * alat.getTarifHarian();
        TransaksiSewa trx = new TransaksiSewa(
                kode, alat.getId(), alat.getNama(), penyewa, tglPinjam, tglKembali, 0.0, total, "DISEWA"
        );
        alat.setStok(alat.getStok() - 1);
        daftarTransaksi.add(trx);
        repo.saveAlat(daftarAlat);
        repo.saveTransaksi(daftarTransaksi);
        return trx;
    }

    public void kembalikanAlat(String kodeTransaksi, LocalDate tglAktual) throws IOException {
        TransaksiSewa target = null;
        for (TransaksiSewa t : daftarTransaksi) {
            if (t.getKode().equalsIgnoreCase(kodeTransaksi.trim())) {
                target = t;
                break;
            }
        }
        if (target == null) throw new IllegalArgumentException("Transaksi tidak ditemukan: " + kodeTransaksi);
        if ("DIKEMBALIKAN".equalsIgnoreCase(target.getStatus().trim())) {
            throw new IllegalStateException("Transaksi sudah dikembalikan.");
        }

        long telat = ChronoUnit.DAYS.between(target.getTglKembali(), tglAktual);
        double denda = telat > 0 ? telat * DENDA_PER_HARI : 0.0;
        target.setDenda(denda);
        target.setTotal(target.getTotal() + denda);
        target.setStatus("DIKEMBALIKAN");

        AlatOutdoor alat = findAlatById(target.getIdAlat());
        if (alat != null) alat.setStok(alat.getStok() + 1);

        repo.saveAlat(daftarAlat);
        repo.saveTransaksi(daftarTransaksi);
    }

    public int getTotalJenisAlat() { return daftarAlat.size(); }

    public int getTotalStokTersedia() {
        int sum = 0;
        for (AlatOutdoor a : daftarAlat) sum += a.getStok();
        return sum;
    }

    public long getJumlahSedangDisewa() {
        return daftarTransaksi.stream()
                .filter(t -> t.getStatus() != null && "DISEWA".equalsIgnoreCase(t.getStatus().trim()))
                .count();
    }

    public double getTotalPendapatan() {
        double sum = 0;
        for (TransaksiSewa t : daftarTransaksi) sum += t.getTotal();
        return sum;
    }
}
