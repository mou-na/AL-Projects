
public class TotalCommande {

    private double totalHT;
    private double totalTTC;

    public TotalCommande(double totalHT, double totalTTC) {
        this.totalHT = totalHT;
        this.totalTTC = totalTTC;
    }

    public double getTotalHT() {
        return totalHT;
    }

    public double getTotalTTC() {
        return totalTTC;
    }
}
