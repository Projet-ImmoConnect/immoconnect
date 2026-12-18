package ci.immoconnect.client.services;

import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.application.Platform;

public final class Taches {
    private Taches() { }

    public static <T> void lancer(Supplier<T> travail, Consumer<T> succes, Consumer<ServiceException> echec) {
        Thread.ofVirtual().name("echange-immoconnect").start(() -> {
            try {
                T r = travail.get();
                Platform.runLater(() -> succes.accept(r));
            } catch (ServiceException e) {
                Platform.runLater(() -> echec.accept(e));
            } catch (RuntimeException e) {
                Platform.runLater(() -> echec.accept(new ServiceException("ERREUR_SERVEUR",
                        "Une erreur inattendue est survenue (" + e.getClass().getSimpleName() + "). Réessayez dans un instant.", null)));
            }
        });
    }

    public static void lancer(Runnable travail, Runnable succes, Consumer<ServiceException> echec) {
        lancer(() -> { travail.run(); return Boolean.TRUE; }, r -> succes.run(), echec);
    }
}
