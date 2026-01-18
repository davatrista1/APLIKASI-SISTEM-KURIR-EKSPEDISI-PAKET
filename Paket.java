public abstract class Paket {
    protected String resi;
    protected String zona;
    protected double berat;
    protected boolean isReguler;
    protected String status;

    public Paket(String resi, String zona, double berat, boolean isReguler) {
        this.resi = resi;
        this.zona = zona;
        this.berat = berat;
        this.isReguler = isReguler;
        this.status = "Pending";
    }

    public abstract double hitungOngkir();
    public abstract String getJenis();

    public String getLayanan() { return isReguler ? "Reguler" : "Express"; }
    public String getResi() { return resi; }
    public String getZona() { return zona; }
    public double getBerat() { return berat; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}