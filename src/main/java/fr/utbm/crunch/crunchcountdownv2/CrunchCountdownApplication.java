package fr.utbm.crunch.crunchcountdownv2;

import eu.hansolo.tilesfx.Tile;
import eu.hansolo.tilesfx.TileBuilder;
import eu.hansolo.tilesfx.events.TileEvt;
import eu.hansolo.tilesfx.fonts.Fonts;
import eu.hansolo.tilesfx.tools.Helper;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class CrunchCountdownApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlRemoteViewLoader = new FXMLLoader(CrunchCountdownApplication.class.getResource("remote-view.fxml"));
        Scene scene = new Scene(fxmlRemoteViewLoader.load());
        stage.setTitle("Crunch Countdown");
        stage.setScene(scene);
        stage.setAlwaysOnTop(true);
        stage.setFullScreen(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}