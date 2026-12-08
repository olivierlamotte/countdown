module fr.utbm.crunch.crunchcountdownv2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires eu.hansolo.tilesfx;
    requires javafx.media;

    opens fr.utbm.crunch.crunchcountdownv2 to javafx.fxml;
    exports fr.utbm.crunch.crunchcountdownv2;
}