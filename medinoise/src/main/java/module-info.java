module sn.medinoise.caisse {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires com.zaxxer.hikari;
    requires jbcrypt;
    requires itextpdf;
    requires org.slf4j;
    requires ch.qos.logback.classic;
    requires ch.qos.logback.core;
    requires static lombok;

    opens sn.medinoise.caisse to javafx.fxml;
    opens sn.medinoise.caisse.controller to javafx.fxml;
    opens sn.medinoise.caisse.model to javafx.base, javafx.fxml;

    exports sn.medinoise.caisse;
    exports sn.medinoise.caisse.controller;
    exports sn.medinoise.caisse.model;
    exports sn.medinoise.caisse.dao;
    exports sn.medinoise.caisse.service;
    exports sn.medinoise.caisse.session;
    exports sn.medinoise.caisse.util;
}
