public class PaketMakanan extends Paket {
    public PaketMakanan(String resi, String zona, double berat, boolean isReguler) {
        super(resi, zona, berat, isReguler);
    }
    @Override
    public double hitungOngkir() {
        double base = 10000;
        if (!isReguler) base += 5000;
        return base + (berat * 2000);
    }
    @Override
    public String getJenis() { return "Makanan"; }
}