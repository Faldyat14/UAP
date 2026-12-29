package repository;

import model.AlatOutdoor;
import model.TransaksiSewa;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

public class CsvRepository {
    private static final String DATA_DIR = "data";
    private static final String ALAT_FILE = DATA_DIR + "/alat_outdoor.csv";
    private static final String TRANSAKSI_FILE = DATA_DIR + "/riwayat_sewa.csv";
    private static final String ALAT_HEADER = "id,nama,kategori,tarif_harian,stok,kondisi";
    private static final String TRANSAKSI_HEADER = "kode,id_alat,nama_alat,penyewa,tgl_pinjam,tgl_kembali,denda,total,status";

    public CsvRepository() {
        ensureFilesExist();
    }

    private void ensureFilesExist() {
        try {
            Path dirPath = Paths.get(DATA_DIR);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            Path alatPath = Paths.get(ALAT_FILE);
            if (!Files.exists(alatPath)) {
                Files.write(
                        alatPath,
                        (ALAT_HEADER + System.lineSeparator()).getBytes(StandardCharsets.UTF_8)
                );
            }
            Path trxPath = Paths.get(TRANSAKSI_FILE);
            if (!Files.exists(trxPath)) {
                Files.write(
                        trxPath,
                        (TRANSAKSI_HEADER + System.lineSeparator()).getBytes(StandardCharsets.UTF_8)
                );
            }
        } catch (IOException e) {
            System.err.println("Gagal menyiapkan file data CSV: " + e.getMessage());
        }
    }

    public ArrayList<AlatOutdoor> loadAlat() {
        ArrayList<AlatOutdoor> list = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(Paths.get(ALAT_FILE), StandardCharsets.UTF_8)) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                if (line.trim().isEmpty()) continue;
                try {
                    list.add(AlatOutdoor.fromCsvRow(line));
                } catch (Exception ex) {
                    System.err.println("Lewati baris alat rusak: " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca file alat: " + e.getMessage());
        }
        return list;
    }

    public void saveAlat(ArrayList<AlatOutdoor> list) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(ALAT_FILE), StandardCharsets.UTF_8)) {
            bw.write(ALAT_HEADER);
            bw.newLine();
            for (AlatOutdoor a : list) {
                bw.write(a.toCsvRow());
                bw.newLine();
            }
        }
    }

    public ArrayList<TransaksiSewa> loadTransaksi() {
        ArrayList<TransaksiSewa> list = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(Paths.get(TRANSAKSI_FILE), StandardCharsets.UTF_8)) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                if (line.trim().isEmpty()) continue;
                try {
                    list.add(TransaksiSewa.fromCsvRow(line));
                } catch (Exception ex) {
                    System.err.println("Lewati baris transaksi rusak: " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca file transaksi: " + e.getMessage());
        }
        return list;
    }

    public void saveTransaksi(ArrayList<TransaksiSewa> list) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(TRANSAKSI_FILE), StandardCharsets.UTF_8)) {
            bw.write(TRANSAKSI_HEADER);
            bw.newLine();
            for (TransaksiSewa t : list) {
                bw.write(t.toCsvRow());
                bw.newLine();
            }
        }
    }
}
