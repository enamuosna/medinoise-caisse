package sn.medinoise.caisse.session;

import sn.medinoise.caisse.model.Caisse;
import sn.medinoise.caisse.model.SessionCaisse;
import sn.medinoise.caisse.model.Utilisateur;

/**
 * Singleton — Session courante de l'application
 */
public class SessionManager {

    private static SessionManager instance;
    private Utilisateur utilisateurConnecte;
    private Caisse caisseCourante;
    private SessionCaisse sessionCaisse;
    private int numeroTicket = 1;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public Utilisateur getUtilisateurConnecte() { return utilisateurConnecte; }
    public void setUtilisateurConnecte(Utilisateur u) { this.utilisateurConnecte = u; }

    public Caisse getCaisseCourante() { return caisseCourante; }
    public void setCaisseCourante(Caisse c) { this.caisseCourante = c; }

    public SessionCaisse getSessionCaisse() { return sessionCaisse; }
    public void setSessionCaisse(SessionCaisse s) { this.sessionCaisse = s; }

    public boolean isConnecte() { return utilisateurConnecte != null; }

    public boolean hasRole(String role) {
        return utilisateurConnecte != null &&
               utilisateurConnecte.getRole().name().equalsIgnoreCase(role);
    }

    public boolean hasAnyRole(String... roles) {
        if (utilisateurConnecte == null) return false;
        String userRole = utilisateurConnecte.getRole().name();
        for (String role : roles) {
            if (userRole.equalsIgnoreCase(role)) return true;
        }
        return false;
    }

    public String genererNumeroTicket() {
        if (caisseCourante == null) return "TKT-UNKNOWN";
        return String.format("%s-%s-%04d",
            caisseCourante.getCode(),
            java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")),
            numeroTicket++
        );
    }

    public void deconnecter() {
        utilisateurConnecte = null;
        caisseCourante = null;
        sessionCaisse = null;
        numeroTicket = 1;
    }
}
