import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * TP3 — VERSION LEGACY (à refactorer)
 *
 * Contexte : ShopSmart traite une commande de bout en bout — calcul du
 * prix, paiement, sauvegarde en base MySQL, facture, email, log — tout
 * dans une seule méthode. Deux défauts précis à corriger :
 *
 *   1. Le calcul du total (remise fidélité + TVA) est COPIÉ-COLLÉ trois
 *      fois, une fois par catégorie de produit, avec juste quelques
 *      nombres qui changent → redondance (DRY).
 *   2. Le traitement du paiement enchaîne un if/else par mode de
 *      paiement, chacun avec son propre comportement → candidat pour
 *      remplacer le if/else par une interface + polymorphisme.
 *
 * Plus, comme dans les TP précédents : persistance, facture, email et
 * log mélangés dans la même méthode (God Method).
 */
public class GestionnaireCommandeShopSmart {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/shopsmart_tp";
    private static final String DB_USER = "shopsmart";
    private static final String DB_PASSWORD = "shopsmart_pwd";

    public void traiterCommande(String client, String produit, String categorie,
                                 int quantite, double prixUnitaire, String modePaiement) throws SQLException {

        double totalHT;
        double totalTTC;

        CalculateurPrix calculateur = new CalculateurPrix();
        TotalCommande total = calculateur.calculerPourCategorie(quantite, prixUnitaire, categorie);
        totalHT = total.getTotalHT();
        totalTTC = total.getTotalTTC();

        Map<String, ModePaiement> modesPaiement = new HashMap<>();

        modesPaiement.put("CB", new PaiementCB());
        modesPaiement.put("PAYPAL", new PaiementPayPal());
        modesPaiement.put("VIREMENT", new PaiementVirement());

        ModePaiement paiement = modesPaiement.get(modePaiement);

        if (paiement == null) {
            throw new IllegalArgumentException(
                "Mode de paiement inconnu : " + modePaiement
            );
        }
        paiement.payer(totalTTC);

        CommandeRepository repository = new CommandeRepository();

        repository.enregistrerCommande(client, produit, categorie, quantite,prixUnitaire, modePaiement, totalHT, totalTTC);

        FactureService factureService = new FactureService();
        factureService.afficherFacture(client, produit, categorie, quantite, totalHT, totalTTC);

        NotificationService notificationService = new NotificationService();
        notificationService.envoyerEmail(client, produit, totalTTC);

        JournalService journalService = new JournalService();
        journalService.enregistrerLog(client, produit, modePaiement);
    }

    public static void main(String[] args) throws SQLException {
        GestionnaireCommandeShopSmart gestionnaire = new GestionnaireCommandeShopSmart();
        gestionnaire.traiterCommande("Amina", "Casque Bluetooth", "ELECTRONIQUE", 3, 40.0, "CB");
        gestionnaire.traiterCommande("Karim", "T-shirt ShopSmart", "VETEMENT", 2, 15.0, "PAYPAL");
        gestionnaire.traiterCommande("Sofia", "Panier de fruits", "ALIMENTAIRE", 6, 8.0, "VIREMENT");
    }
}
