package ci.immoconnect.commun.erreurs;

public enum CodeErreur {
    CHAMP_INVALIDE(400, "Vérifiez le champ indiqué en rouge."),
    ROLE_INTERDIT(400, "Ce type de compte ne peut pas être créé."),
    CODE_INCORRECT(400, "Code incorrect. Il vous reste {n} essais."),
    CODE_EXPIRE(400, "Ce code a expiré. Demandez un nouveau code."),
    CODE_INVALIDE(400, "Ce code n’est plus valable. Demandez un nouveau code au propriétaire."),
    CAUTION_TROP_ELEVEE(400, "La caution ne peut pas dépasser 2 mois de loyer."),
    BIEN_INCOMPLET(400, "Complétez le bien avant de le publier : il manque {champ}."),
    MESSAGE_TROP_LONG(400, "Le message ne peut pas dépasser 1 000 caractères."),
    FORMAT_FICHIER(400, "Format non accepté. Choisissez un fichier PDF, JPG ou PNG."),
    NON_CONNECTE(401, "Votre session a expiré. Reconnectez-vous."),
    IDENTIFIANTS_INCORRECTS(401, "Téléphone ou mot de passe incorrect."),
    PAIEMENT_REFUSE(402, "Paiement refusé par l’opérateur. Aucun montant n’a été débité."),
    ACCES_REFUSE(403, "Vous n’avez pas accès à cet élément."),
    ESPACE_INTERDIT(403, "Ce compte ne peut pas se connecter à cette application."),
    COMPTE_SUSPENDU(403, "Ce compte est suspendu. Contactez le service client."),
    LIMITE_DU_PLAN(403, "Votre plan permet {n} biens publiés. Passez à un plan supérieur."),
    INTROUVABLE(404, "Cet élément n’existe pas ou a été retiré."),
    TELEPHONE_DEJA_UTILISE(409, "Ce numéro a déjà un compte. Connectez-vous."),
    NOM_DEJA_UTILISE(409, "Ce nom est déjà utilisé."),
    LOGEMENT_OCCUPE(409, "Ce logement a déjà un locataire."),
    DEJA_PAYE(409, "Cette échéance est déjà payée."),
    CONTRAT_EN_COURS(409, "Impossible : un contrat est en cours."),
    ACTION_IMPOSSIBLE(409, "Cette action n’est plus possible dans l’état actuel."),
    PLAN_INDISPONIBLE(409, "Ce plan n’est plus proposé."),
    TROP_DE_FICHIERS(409, "Nombre maximal de photos atteint."),
    FICHIER_TROP_GROS(413, "Fichier trop lourd : {max} Mo au plus."),
    COMPTE_VERROUILLE(423, "Trop d’essais. Compte verrouillé jusqu’à {heure}."),
    TROP_D_ESSAIS(429, "Trop d’essais. Demandez un nouveau code."),
    TROP_TOT(429, "Patientez une minute avant de demander un nouveau code."),
    ERREUR_SERVEUR(500, "Un problème est survenu. Réessayez dans un instant."),
    CONNEXION_IMPOSSIBLE(503, "IMMOConnect n’arrive pas à se connecter. Vérifiez le réseau, puis réessayez."),
    MOT_DE_PASSE_PROVISOIRE(403, "Choisissez d’abord votre nouveau mot de passe.");

    private final int statutHttp;
    private final String message;

    CodeErreur(int statutHttp, String message) { this.statutHttp = statutHttp; this.message = message; }

    public int statutHttp() { return statutHttp; }
    public String message() { return message; }
}
