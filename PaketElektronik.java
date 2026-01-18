public class PaketElektronik extends Paket {
    private double hargaBarang;
    public PaketElektronik(String resi, String zona, double berat, boolean isReguler, double hargaBarang) {
        super(resi, zona, berat, isReguler);
        this.hargaBarang = hargaBarang;
    }
    @Override
    public double hitungOngkir() {
        double base = 25000;
        if (!isReguler) base += 10000;
        double asuransi = hargaBarang * 0.02;
        return base + (berat * 1500) + asuransi;
    }
    @Override
    public String getJenis() { return "Elektronik (+Asuransi)"; }
}