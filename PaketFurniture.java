public class PaketFurniture extends Paket {
    private double p, l, t;
    public PaketFurniture(String resi, String zona, double berat, boolean isReguler, double p, double l, double t) {
        super(resi, zona, berat, isReguler);
        this.p = p; this.l = l; this.t = t;
    }
    @Override
    public double hitungOngkir() {
        double vol = (p * l * t) / 6000;
        double charge = Math.max(berat, vol);
        return 50000 + (charge * 5000);
    }
    @Override
    public String getJenis() { return "Furniture (Kargo)"; }
}