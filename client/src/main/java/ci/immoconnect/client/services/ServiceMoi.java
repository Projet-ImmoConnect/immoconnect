package ci.immoconnect.client.services;

import ci.immoconnect.commun.dto.*;
import java.util.List;

public final class ServiceMoi {
    private ServiceMoi() { }

    public static Profil profil() { Profil p = ApiClient.get("/moi", Profil.class); Session.mettreAJour(p); return p; }
    public static Profil modifier(ProfilModif m) { Profil p = ApiClient.put("/moi", m, Profil.class); Session.mettreAJour(p); return p; }
    public static void changerMotDePasse(String ancien, String nouveau) { ApiClient.put("/moi/mot-de-passe", new ChangementMotDePasse(ancien, nouveau)); }
    public static Resume resume() { return ApiClient.get("/moi/resume", Resume.class); }
    public static PreferencesDto preferences() { return ApiClient.get("/moi/preferences", PreferencesDto.class); }
    public static PreferencesDto modifierPreferences(PreferencesDto p) { return ApiClient.put("/moi/preferences", p, PreferencesDto.class); }
    public static List<NotificationDto> notifications(boolean nonLues) { return ApiClient.getListe("/moi/notifications?nonLues=" + nonLues, NotificationDto.class); }
    public static void marquerLue(long id) { ApiClient.put("/moi/notifications/" + id + "/lue", null); }
}
