module ci.immoconnect.client {
    requires transitive javafx.controls;
    requires java.desktop;
    requires java.prefs;
    requires java.net.http;
    requires transitive ci.immoconnect.commun;
    requires jakarta.json.bind;

    exports ci.immoconnect.client;
    exports ci.immoconnect.client.ui;
    exports ci.immoconnect.client.services;
    exports ci.immoconnect.client.ecrans.compte;
    exports ci.immoconnect.client.ecrans.espace;
}
