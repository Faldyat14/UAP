package model;

import java.time.LocalDate;

public class TransaksiSewa {
    private String kode;
    private String idAlat;
    private String namaAlat;
    private String penyewa;
    private LocalDate tglPinjam;
    private LocalDate tglKembali;
    private double denda;
    private double total;
    private String status;

    public TransaksiSewa(String kode, String idAlat, String namaAlat, String penyewa,
                         LocalDate tglPinjam, LocalDate tglKembali, double denda, double total, String status) {
        this.kode = kode;
        this.idAlat = idAlat;
        this.namaAlat = namaAlat;
        this.penyewa = penyewa;
        this.tglPinjam = tglPinjam;
        this.tglKembali = tglKembali;
        this.denda = denda;
        this.total = total;
        this.status = status;
    }

    public String getKode() { return kode; }
    public String getIdAlat() { return idAlat; }
    public String getNamaAlat() { return namaAlat; }
    public String getPenyewa() { return penyewa; }
    public LocalDate getTglPinjam() { return tglPinjam; }
    public LocalDate getTglKembali() { return tglKembali; }
    public double getDenda() { return denda; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }
    public void setDenda(double denda) { this.denda = denda; }
    public void setTotal(double total) { this.total = total; }

    public String toCsvRow() {
        return kode + "," + idAlat + "," + namaAlat + "," + penyewa + ","
                + tglPinjam + "," + tglKembali + "," + denda + "," + total + "," + status;
    }

    public static TransaksiSewa fromCsvRow(String line) {
        String[] p = line.split(",", -1);
        if (p.length < 9) {
            throw new IllegalArgumentException("Format baris CSV transaksi tidak valid: " + line);
        }
        return new TransaksiSewa(
            p[0].trim(),
            p[1].trim(),
            p[2].trim(),
            p[3].trim(),
            LocalDate.parse(p[4].trim()),
            LocalDate.parse(p[5].trim()),
            Double.parseDouble(p[6].trim()),
            Double.parseDouble(p[7].trim()),
            p[8].trim()
        );
    }
}
