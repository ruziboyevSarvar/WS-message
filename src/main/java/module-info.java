module uz.dasturlash.authtest {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires org.java_websocket;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires com.almasb.fxgl.all;

    opens uz.dasturlash.authtest to javafx.fxml;
    exports uz.dasturlash.authtest;
}
