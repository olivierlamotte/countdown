package fr.utbm.crunch.crunchcountdownv2;

import eu.hansolo.tilesfx.Tile;
import eu.hansolo.tilesfx.TileBuilder;
import eu.hansolo.tilesfx.events.TileEvt;
import eu.hansolo.tilesfx.fonts.Fonts;
import eu.hansolo.tilesfx.tools.Helper;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.FlowPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class RemoteViewController {

    @FXML
    private ComboBox comboBoxScreens;

    @FXML
    private Spinner spinnerDays;

    @FXML
    private Spinner spinnerHours;

    @FXML
    private Spinner spinnerMinutes;

    @FXML
    private Spinner spinnerSeconds;

    @FXML
    private Label labelDays;

    @FXML
    private Label labelHours;

    @FXML
    private Label labelMinutes;

    @FXML
    private Label labelSeconds;

    @FXML
    private Button buttonStart;

    @FXML
    private Button buttonPause;

    @FXML
    private Button buttonStop;

    @FXML
    private Button buttonReset;


    private Stage flipStage;
    private FlipView flipPane;

    @FXML
    public void initialize() {

        List<String> screenList = new ArrayList<>();
        int idxScreen = 1;
        for(Screen screen : Screen.getScreens()) {
            screenList.add("Ecran " + idxScreen);
            idxScreen++;
        }
        comboBoxScreens.setItems(FXCollections.observableList(screenList));
//        comboBoxScreens.getSelectionModel().select(0);

        flipPane = new FlipView();

        PerspectiveCamera camera = new PerspectiveCamera();
        camera.setFieldOfView(7);

        Scene scene = new Scene(flipPane);
        scene.setCamera(camera);

//        Screen secondScreen = Screen.getScreens().get(1);
//        Rectangle2D bounds = secondScreen.getVisualBounds();

        flipStage = new Stage();
        flipStage.setScene(scene);
        flipStage.setFullScreen(true);
        flipStage.setAlwaysOnTop(true);

        spinnerDays.setEditable(true);
        spinnerHours.setEditable(true);
        spinnerMinutes.setEditable(true);
        spinnerSeconds.setEditable(true);

        spinnerDays.setDisable(true);
        spinnerHours.setDisable(true);
        spinnerMinutes.setDisable(true);
        spinnerSeconds.setDisable(true);

        spinnerDays.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 999, 0));
        spinnerHours.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 0));
        spinnerMinutes.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 3));
        spinnerSeconds.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));

        buttonStart.setDisable(true);
        buttonPause.setDisable(true);
        buttonStop.setDisable(true);
        buttonReset.setDisable(true);
    }


//    @FXML
//    protected void onToggleButtonDisplayAction() {
//
//
//        if(toggleButtonDisplay.isSelected()) {
//
//            int idxScreen = comboBoxScreens.getSelectionModel().getSelectedIndex();
//            Screen screen = Screen.getScreens().get(idxScreen);
//            Rectangle2D bounds = screen.getVisualBounds();
//            flipStage.setX(bounds.getMinX());
//            flipStage.setY(bounds.getMinY());
//            flipStage.setWidth(bounds.getWidth());
//            flipStage.setHeight(bounds.getHeight());
//
//            flipStage.show();
//
//        } else {
//            flipStage.hide();
//        }
//    }

    @FXML
    protected void onComboBoxScreensAction() {
        flipStage.hide();
        int idxScreen = comboBoxScreens.getSelectionModel().getSelectedIndex();
        Screen screen = Screen.getScreens().get(idxScreen);
        Rectangle2D bounds = screen.getVisualBounds();
        flipStage.setX(bounds.getMinX());
        flipStage.setY(bounds.getMinY());
        flipStage.setWidth(bounds.getWidth());
        flipStage.setHeight(bounds.getHeight());
        flipStage.show();

        spinnerDays.setDisable(false);
        spinnerHours.setDisable(false);
        spinnerMinutes.setDisable(false);
        spinnerSeconds.setDisable(false);

        buttonReset.setDisable(false);
    }

    @FXML
    protected void onButtonStartAction() {
        buttonStart.setDisable(true);
        buttonPause.setDisable(false);
        buttonStop.setDisable(false);
        flipPane.start();
    }

    @FXML
    protected void onButtonPauseAction() {
        buttonPause.setDisable(true);
        buttonStart.setDisable(false);
        buttonStop.setDisable(false);
        flipPane.pause();
    }

    @FXML
    protected void onButtonStopAction() {

        comboBoxScreens.setDisable(false);

        spinnerDays.setDisable(false);
        spinnerHours.setDisable(false);
        spinnerMinutes.setDisable(false);
        spinnerSeconds.setDisable(false);

        buttonStart.setDisable(false);
        buttonPause.setDisable(true);
        buttonStop.setDisable(true);

        buttonReset.setDisable(false);
        flipPane.stop();
    }

    @FXML
    protected void onButtonResetAction() {

        comboBoxScreens.setDisable(true);
        spinnerDays.setDisable(true);
        spinnerHours.setDisable(true);
        spinnerMinutes.setDisable(true);
        spinnerSeconds.setDisable(true);

        buttonStart.setDisable(false);
        buttonReset.setDisable(true);
        buttonPause.setDisable(false);
        buttonStop.setDisable(false);

        Integer daysValue = (Integer)spinnerDays.getValue();
        Integer hoursValue = (Integer)spinnerHours.getValue();
        Integer minutesValue = (Integer)spinnerMinutes.getValue();
        Integer secondsValue = (Integer)spinnerSeconds.getValue();

        int initialDurationInSeconds = daysValue * 24 * 60 * 60 + hoursValue * 60 * 60 + minutesValue * 60 + secondsValue;

        flipPane.setInitialDurationInSeconds(initialDurationInSeconds);
    }



}