package model;

public class AlatOutdoor {
    private String id;
    private String nama;
    private String kategori;
    private double tarifHarian;
    private int stok;
    private String kondisi;

    public AlatOutdoor(String id, String nama, String kategori, double tarifHarian, int stok, String kondisi) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.tarifHarian = tarifHarian;
        this.stok = stok;
        this.kondisi = kondisi;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public double getTarifHarian() { return tarifHarian; }
    public void setTarifHarian(double tarifHarian) { this.tarifHarian = tarifHarian; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public String getKondisi() { return kondisi; }
    public void setKondisi(String kondisi) { this.kondisi = kondisi; }

    public String toCsvRow() {
        return id + "," + nama + "," + kategori + "," + tarifHarian + "," + stok + "," + kondisi;
    }

    public static AlatOutdoor fromCsvRow(String line) {
        String[] p = line.split(",", -1);
        if (p.length < 6) {
            throw new IllegalArgumentException("Format baris CSV alat tidak valid: " + line);
        }
        return new AlatOutdoor(
            p[0].trim(),
            p[1].trim(),
            p[2].trim(),
            Double.parseDouble(p[3].trim()),
            Integer.parseInt(p[4].trim()),
            p[5].trim()
        );
    }
}
