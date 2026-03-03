module akane.graphproject {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires annotations;
    requires smartgraph;

    opens akane.graphproject to javafx.fxml;
    opens akane.graphproject.controllers to javafx.fxml;
    exports akane.graphproject;
    exports akane.graphproject.controllers;
}