package sn.medinoise.caisse.service;

import sn.medinoise.caisse.model.LigneTicket;
import sn.medinoise.caisse.model.Vente;
import sn.medinoise.caisse.session.SessionManager;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Service de génération de tickets thermiques (format texte 42 colonnes)
 */
public class TicketService {

    private static final int LARGEUR = 42;
    private static final String SEPARATEUR = "─".repeat(LARGEUR);
    private static final String DOUBLE_SEP = "═".repeat(LARGEUR);
    private static final NumberFormat FORMAT_FCFA = NumberFormat.getInstance(new Locale("fr", "SN"));

    public String genererTicket(Vente vente) {
        StringBuilder sb = new StringBuilder();
        SessionManager sm = SessionManager.getInstance();

        // En-tête
        sb.append(centrer("LA MÉDINOISE")).append("\n");
        sb.append(centrer("Boulangerie — Pâtisserie")).append("\n");
        sb.append(centrer("Dakar, Sénégal")).append("\n");
        sb.append(centrer("Tél: +221 33 XXX XX XX")).append("\n");
        sb.append(DOUBLE_SEP).append("\n");

        // Info caisse
        if (sm.getCaisseCourante() != null) {
            sb.append(centrer(sm.getCaisseCourante().getNom())).append("\n");
        }
        sb.append(centrer("Caissier(ère): " +
            (sm.getUtilisateurConnecte() != null ? sm.getUtilisateurConnecte().getPrenom() : ""))).append("\n");
        sb.append(SEPARATEUR).append("\n");

        // N° ticket et date
        sb.append(colonnes("N° Ticket:", vente.getNumeroTicket())).append("\n");
        sb.append(colonnes("Date:", vente.getDateVente() != null ?
            vente.getDateVente().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "")).append("\n");

        if (vente.getClientNom() != null && !vente.getClientNom().isEmpty()) {
            sb.append(colonnes("Client:", vente.getClientNom())).append("\n");
        }
        sb.append(SEPARATEUR).append("\n");

        // En-tête colonnes
        sb.append(String.format("%-22s %4s %12s%n", "DÉSIGNATION", "QTÉ", "MONTANT"));
        sb.append(SEPARATEUR).append("\n");

        // Lignes
        for (LigneTicket l : vente.getLignes()) {
            String nom = tronquer(l.getProduit().getDesignation(), 22);
            String qte = formatNombre(l.getQuantite());
            String mnt = formatFcfa(l.getMontantTtc());
            sb.append(String.format("%-22s %4s %12s%n", nom, qte, mnt));
            if (l.getRemisePct().compareTo(BigDecimal.ZERO) > 0) {
                sb.append(String.format("  Remise -%s%%: %28s%n",
                    l.getRemisePct().toPlainString(), "-" + formatFcfa(l.getMontantRemise())));
            }
        }

        sb.append(SEPARATEUR).append("\n");

        // Totaux
        if (vente.getRemiseMontant().compareTo(BigDecimal.ZERO) > 0) {
            sb.append(colonnes("Sous-total:",
                formatFcfa(vente.getMontantTtc().add(vente.getRemiseMontant())))).append("\n");
            sb.append(colonnes("Remise:",
                "-" + formatFcfa(vente.getRemiseMontant()))).append("\n");
        }
        sb.append(colonnes("Montant HT:", formatFcfa(vente.getMontantHt()))).append("\n");
        sb.append(colonnes("TVA (18%):", formatFcfa(vente.getMontantTva()))).append("\n");
        sb.append(DOUBLE_SEP).append("\n");
        sb.append(colonnes("TOTAL TTC:", formatFcfa(vente.getMontantTtc()))).append("\n");
        sb.append(DOUBLE_SEP).append("\n");

        // Paiement
        sb.append(colonnes("Mode:", vente.getModePaiement().getLibelle())).append("\n");
        sb.append(colonnes("Montant payé:", formatFcfa(vente.getMontantPaye()))).append("\n");
        if (vente.getMonnaieRendue().compareTo(BigDecimal.ZERO) > 0) {
            sb.append(colonnes("Monnaie rendue:", formatFcfa(vente.getMonnaieRendue()))).append("\n");
        }
        if (vente.getReferencePaiement() != null && !vente.getReferencePaiement().isEmpty()) {
            sb.append(colonnes("Réf. Mobile:", vente.getReferencePaiement())).append("\n");
        }
        sb.append(SEPARATEUR).append("\n");

        // Pied de page
        sb.append(centrer("Merci pour votre confiance !")).append("\n");
        sb.append(centrer("À bientôt chez La Médinoise")).append("\n");
        sb.append(centrer("www.medinoise.sn")).append("\n");
        sb.append("\n\n\n"); // Espace pour découpe

        return sb.toString();
    }

    private String centrer(String texte) {
        if (texte.length() >= LARGEUR) return texte;
        int padding = (LARGEUR - texte.length()) / 2;
        return " ".repeat(padding) + texte;
    }

    private String colonnes(String gauche, String droite) {
        int espace = LARGEUR - gauche.length() - droite.length();
        if (espace < 1) espace = 1;
        return gauche + " ".repeat(espace) + droite;
    }

    private String tronquer(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    private String formatFcfa(BigDecimal montant) {
        if (montant == null) return "0 F";
        return FORMAT_FCFA.format(montant.longValue()) + " F";
    }

    private String formatNombre(BigDecimal n) {
        if (n.scale() == 0 || n.stripTrailingZeros().scale() <= 0) {
            return String.valueOf(n.intValue());
        }
        return n.toPlainString();
    }
}
