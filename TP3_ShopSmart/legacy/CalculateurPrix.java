
public class CalculateurPrix {

    public TotalCommande calculer(int quantite, double prixUnitaire, int seuilRemise, double tauxRemise, double tauxTVA) {
        double totalHT = quantite * prixUnitaire;
        double remise = 0;

        if (quantite >= seuilRemise) {
            remise = totalHT * tauxRemise;
        }

        double apresRemise = totalHT - remise;
        double tva = apresRemise * tauxTVA;
        double totalTTC = apresRemise + tva;
        return new TotalCommande(totalHT, totalTTC);
    }

    public TotalCommande calculerPourCategorie(int quantite, double prixUnitaire, String categorie) {
        if (categorie.equals("ELECTRONIQUE")) {
            return calculer(quantite, prixUnitaire, 3, 0.05, 0.20);

        } else if (categorie.equals("VETEMENT")) {
            return calculer(quantite, prixUnitaire, 2, 0.10, 0.20);

        } else if (categorie.equals("ALIMENTAIRE")) {
            return calculer(quantite, prixUnitaire, 5, 0.02, 0.055);

        } else {
            throw new IllegalArgumentException("Catégorie inconnue : " + categorie);
        }
    }
}
