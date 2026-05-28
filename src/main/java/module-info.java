module anonymous_challenge {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    exports anonymous_challenge.client;
    exports anonymous_challenge.server;
    exports anonymous_challenge.proxy;
    exports anonymous_challenge.common;
    exports anonymous_challenge.crypto;
}