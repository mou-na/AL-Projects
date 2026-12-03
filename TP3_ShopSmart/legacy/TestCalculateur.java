
public class TestCalculateur {

    public static void main(String[] args) {

        CalculateurPrix calculateur = new CalculateurPrix();
        TotalCommande t1 = calculateur.calculerPourCategorie(3, 40.0, "ELECTRONIQUE");
        TotalCommande t2 = calculateur.calculerPourCategorie(2, 15.0, "VETEMENT");
        TotalCommande t3 = calculateur.calculerPourCategorie(6, 8.0, "ALIMENTAIRE");

        System.out.println("Amina : HT = " + t1.getTotalHT() + ", TTC = " + t1.getTotalTTC());
        System.out.println("Karim : HT = " + t2.getTotalHT() + ", TTC = " + t2.getTotalTTC());
        System.out.println("Sofia : HT = " + t3.getTotalHT() + ", TTC = " + t3.getTotalTTC());
    }
}
