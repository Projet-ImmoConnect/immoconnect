package ci.immoconnect.backend.service;

import ci.immoconnect.backend.entite.*;
import ci.immoconnect.backend.erreurs.ExceptionMetier;
import ci.immoconnect.commun.dto.*;
import ci.immoconnect.commun.enums.StatutEcheance;
import ci.immoconnect.commun.erreurs.CodeErreur;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public final class Outils {
    public static final ZoneId ABIDJAN = ZoneId.of("Africa/Abidjan");
    private static final SecureRandom HASARD = new SecureRandom();
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final String[] MOIS = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet", "Août",
            "Septembre", "Octobre", "Novembre", "Décembre"};

    private Outils() { }

    public static LocalDate aujourdhui() { return LocalDate.now(ABIDJAN); }

    public static String nom(Utilisateur u) { return u == null ? null : u.getPrenom() + " " + u.getNom(); }

    public static String adresse(Bien b) {
        StringBuilder s = new StringBuilder(b.getCommune());
        if (b.getQuartier() != null && !b.getQuartier().isBlank()) s.append(", ").append(b.getQuartier());
        if (b.getRueRepere() != null && !b.getRueRepere().isBlank()) s.append(" · ").append(b.getRueRepere());
        return s.toString();
    }

    public static String logement(Logement l) { return l.getBien().getNom() + " · " + l.getNom(); }

    public static String periode(String p) {
        if (p == null || p.length() != 7) return p;
        int m = Integer.parseInt(p.substring(5));
        return MOIS[m - 1] + " " + p.substring(0, 4);
    }

    public static String montant(BigDecimal m) {
        String brut = m == null ? "0" : m.toBigInteger().toString();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < brut.length(); i++) {
            if (i > 0 && (brut.length() - i) % 3 == 0) sb.append(' ');
            sb.append(brut.charAt(i));
        }
        return sb + " FCFA";
    }

    public static String aleatoire(int n) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n; i++) s.append(ALPHABET.charAt(HASARD.nextInt(ALPHABET.length())));
        return s.toString();
    }

    public static String numero(EntityManager em, String entite, String champ, String prefixe, int largeur) {
        long n = em.createQuery("select count(x) from " + entite + " x", Long.class).getSingleResult() + 1;
        while (true) {
            String v = prefixe + String.format("%0" + largeur + "d", n);
            long existe = em.createQuery("select count(x) from " + entite + " x where x." + champ + " = :v", Long.class)
                    .setParameter("v", v).getSingleResult();
            if (existe == 0) return v;
            n++;
        }
    }

    public static <T> T trouver(EntityManager em, Class<T> c, long id) {
        T t = em.find(c, id);
        if (t == null) throw new ExceptionMetier(CodeErreur.INTROUVABLE);
        return t;
    }

    public static void verifier(boolean condition) {
        if (!condition) throw new ExceptionMetier(CodeErreur.ACCES_REFUSE);
    }

    public static void etat(boolean condition) {
        if (!condition) throw new ExceptionMetier(CodeErreur.ACTION_IMPOSSIBLE);
    }

    public static String texteFacultatif(String t, String champ, int max) {
        if (t == null || t.isBlank()) return null;
        if (t.trim().length() > max) throw new ExceptionMetier(CodeErreur.CHAMP_INVALIDE, champ);
        return t.trim();
    }

    public static void actualiser(Echeance e) {
        if (e.getStatut() == StatutEcheance.PAYE) return;
        LocalDate j = aujourdhui();
        StatutEcheance s = e.getDateLimite().isBefore(j) ? StatutEcheance.EN_RETARD
                : (!e.getDateLimite().isAfter(j.plusDays(10)) ? StatutEcheance.A_PAYER : StatutEcheance.A_VENIR);
        if (s != e.getStatut()) e.setStatut(s);
    }

    public static ContratDto contrat(Contrat c, boolean cautionPayee) {
        Logement l = c.getLogement();
        Bien b = l.getBien();
        Utilisateur p = b.getProprietaire();
        Utilisateur t = c.getLocataire();
        return new ContratDto(c.getId(), c.getNumero(), l.getId(), l.getNom(), b.getNom(), adresse(b), t.getId(), nom(t), t.getTelephone(),
                nom(p), p.getTelephone(), c.getDebut(), c.getDureeMois(), c.getLoyerFcfa(), c.getChargesFcfa(), c.getJourEcheance(),
                c.getCautionFcfa(), c.getStatut(), c.getProposeLe(), c.getAccepteLe(), cautionPayee);
    }

    public static EcheanceDto echeance(Echeance e, Long paiementId) {
        Contrat c = e.getContrat();
        return new EcheanceDto(e.getId(), c.getId(), c.getNumero(), logement(c.getLogement()), nom(c.getLocataire()), e.getPeriode(),
                e.getMontantFcfa(), e.getDateLimite(), e.getStatut(), paiementId);
    }

    public static PaiementDto paiement(Paiement p, Recu r) {
        Contrat c = p.getContrat();
        return new PaiementDto(p.getId(), p.getReference(), c.getId(), c.getNumero(), logement(c.getLogement()), nom(c.getLocataire()),
                nom(c.getLogement().getBien().getProprietaire()), p.getType(), p.getEcheance() == null ? null : p.getEcheance().getPeriode(),
                p.getMontantFcfa(), p.getOperateur(), p.getNumeroPayeur(), p.getNomPayeur(), p.getReferenceOperateur(), p.getStatut(),
                p.getInitieLe(), p.getValideLe(), r == null ? null : r.getId(), r == null ? null : r.getNumero());
    }

    public static RecuDto recu(Recu r) {
        Paiement p = r.getPaiement();
        Contrat c = p.getContrat();
        return new RecuDto(r.getId(), r.getNumero(), r.getType(), r.getCodeVerification(), r.getGenereLe(), p.getId(), p.getReference(),
                p.getMontantFcfa(), p.getEcheance() == null ? null : p.getEcheance().getPeriode(), logement(c.getLogement()),
                nom(c.getLocataire()), r.getTelechargements());
    }

    public static LogementDto logementDto(Logement l, Contrat actuel) {
        Bien b = l.getBien();
        return new LogementDto(l.getId(), b.getId(), b.getNom(), b.getType(), l.getNom(), l.getEtage(), l.getNombrePieces(), l.getSurfaceM2(),
                Boolean.TRUE.equals(l.getMeuble()), l.getLoyerFcfa(), l.getChargesFcfa(), l.getCautionMois(), l.getStatut(),
                actuel == null ? null : actuel.getLocataire().getId(), actuel == null ? null : nom(actuel.getLocataire()),
                actuel == null ? null : actuel.getId(), actuel == null ? null : actuel.getStatut());
    }

    public static <T> List<T> page(List<T> l, int max) { return l.size() > max ? l.subList(0, max) : l; }
}
