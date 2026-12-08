package fr.utbm.crunch.crunchcountdownv2;

import eu.hansolo.tilesfx.Tile;
import eu.hansolo.tilesfx.TileBuilder;
import eu.hansolo.tilesfx.events.TileEvt;
import eu.hansolo.tilesfx.fonts.Fonts;
import eu.hansolo.tilesfx.tools.Helper;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

public class FlipView extends FlowPane {

    private static final int SECONDS_PER_DAY = 86_400;
    private static final int SECONDS_PER_HOUR = 3600;
    private static final int SECONDS_PER_MINUTE = 60;

    private enum COUNTDOWN_STATE {
        STARTED,
        PAUSED,
        READY,
        STOPPED;
    }

    private COUNTDOWN_STATE countdownState = COUNTDOWN_STATE.STOPPED;

    private Tile flipDaysDigit3;
    private Tile flipDaysDigit2;
    private Tile flipDaysDigit1;

    private Tile flipHoursDigit2;
    private Tile flipHoursDigit1;

    private Tile flipMinutesDigit2;
    private Tile flipMinutesDigit1;

    private Tile flipSecondsDigit2;
    private Tile flipSecondsDigit1;

    private Label daysLabel;
    private Label hoursLabel;
    private Label minutesLabel;
    private Label secondsLabel;

    private int initialDurationInSeconds;
    private Duration duration;

    private int introTicDurationInSeconds = 8;
    private final int initialIntroTicDurationInSeconds = 8;
    private int outroTicDurationInSeconds = 15;
    private final int initialOutroTicDurationInSeconds = 15;

    private static final Media ticMedia = new Media(CrunchCountdownApplication.class.getResource("wav/tic.wav").toExternalForm());
    private static final Media introMedia = new Media(CrunchCountdownApplication.class.getResource("wav/countdown.wav").toExternalForm());
    private static final Media outroMedia = new Media(CrunchCountdownApplication.class.getResource("wav/Outro.wav").toExternalForm());

    private MediaPlayer ticMediaPlayer = new MediaPlayer(ticMedia);

    private SoundPlayer ticSoundPlayer = new SoundPlayer(ticMediaPlayer);

    private MediaPlayer introMediaPlayer = new MediaPlayer(introMedia);

    private SoundPlayer introSoundPlayer = new SoundPlayer(introMediaPlayer);

    private MediaPlayer outroMediaPlayer = new MediaPlayer(outroMedia);

    private SoundPlayer outroSoundPlayer = new SoundPlayer(outroMediaPlayer);

    private Timeline timeline;

    public FlipView() {

        super();

//        this.setHgap(20);
//        this.setVgap(20);
        this.setAlignment(Pos.CENTER);
//        this.setPadding(new Insets(10));
        this.setBackground(new Background(new BackgroundFill(Tile.BACKGROUND.brighter(), CornerRadii.EMPTY, Insets.EMPTY)));

        flipDaysDigit3 = createFlipTile("0", false, Helper.TIME_9_TO_0);
        flipDaysDigit2 = createFlipTile("0", false, Helper.TIME_9_TO_0);
        flipDaysDigit1 = createFlipTile("0", false, Helper.TIME_9_TO_0);

        flipHoursDigit2 = createFlipTile("0", false, new String[]{"2", "1", "0"});
        flipHoursDigit1 = createFlipTile("0", false, Helper.TIME_9_TO_0);

        flipMinutesDigit2 = createFlipTile("0", false, Helper.TIME_5_TO_0);
        flipMinutesDigit1 = createFlipTile("0", false, Helper.TIME_9_TO_0);

        flipSecondsDigit2 = createFlipTile("0", false, Helper.TIME_5_TO_0);
        flipSecondsDigit1 = createFlipTile("0", true, Helper.TIME_9_TO_0);

        daysLabel = createLabel("JOURS");
        hoursLabel = createLabel("HEURES");
        minutesLabel = createLabel("MINUTES");
        secondsLabel = createLabel("SECONDES");

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {

                duration = duration.subtract(Duration.seconds(1));

                int remainingSeconds = (int) duration.toSeconds();
                int d = remainingSeconds / SECONDS_PER_DAY;
                int h = (remainingSeconds % SECONDS_PER_DAY) / SECONDS_PER_HOUR;
                int m = ((remainingSeconds % SECONDS_PER_DAY) % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE;
                int s = (((remainingSeconds % SECONDS_PER_DAY) % SECONDS_PER_HOUR) % SECONDS_PER_MINUTE);

                if (d == 0 && h == 0 && m == 0 && s == 0) {
                    stop();
                    Platform.runLater(outroSoundPlayer);
                    countdownState = COUNTDOWN_STATE.READY;
                }

//                System.out.println("D : " + String.format("%03d", d) + "  H : " + String.format("%02d", h) + "  M : " + String.format("%02d", m) + "  S : " + String.format("%02d", s));

                updateFlip(flipDaysDigit3, "" + String.format("%03d", d).charAt(0));
                updateFlip(flipDaysDigit2, "" + String.format("%03d", d).charAt(1));
                updateFlip(flipDaysDigit1, "" + String.format("%03d", d).charAt(2));

                updateFlip(flipHoursDigit2, "" + String.format("%02d", h).charAt(0));
                updateFlip(flipHoursDigit1, "" + String.format("%02d", h).charAt(1));

                updateFlip(flipMinutesDigit2, "" + String.format("%02d", m).charAt(0));
                updateFlip(flipMinutesDigit1, "" + String.format("%02d", m).charAt(1));

                updateFlip(flipSecondsDigit2, "" + String.format("%02d", s).charAt(0));
                updateFlip(flipSecondsDigit1, "" + String.format("%02d", s).charAt(1));

                if (duration.greaterThanOrEqualTo(Duration.seconds(initialDurationInSeconds - initialIntroTicDurationInSeconds))) {

                    int introTicVolumeStep = 100 / initialIntroTicDurationInSeconds;
                    System.out.println("Intro : " + introTicDurationInSeconds * introTicVolumeStep);
                    ticSoundPlayer.setVolume(introTicDurationInSeconds * introTicVolumeStep);
                    introTicDurationInSeconds--;

                    Platform.runLater(ticSoundPlayer);

                } else if (duration.lessThan(Duration.seconds(outroTicDurationInSeconds))) {

                    int outroTicVolumeStep = 100 / initialOutroTicDurationInSeconds;
                    ticSoundPlayer.setVolume((initialOutroTicDurationInSeconds - outroTicDurationInSeconds) * outroTicVolumeStep);
                    outroTicDurationInSeconds--;

                    flipDaysDigit1.setForegroundColor(Color.RED);
                    flipDaysDigit2.setForegroundColor(Color.RED);
                    flipDaysDigit3.setForegroundColor(Color.RED);
                    flipHoursDigit1.setForegroundColor(Color.RED);
                    flipHoursDigit2.setForegroundColor(Color.RED);
                    flipMinutesDigit1.setForegroundColor(Color.RED);
                    flipMinutesDigit2.setForegroundColor(Color.RED);
                    flipSecondsDigit1.setForegroundColor(Color.RED);
                    flipSecondsDigit2.setForegroundColor(Color.RED);

                    Platform.runLater(ticSoundPlayer);
                }

            }
        }));

        timeline.setCycleCount(Timeline.INDEFINITE);

        countdownState = COUNTDOWN_STATE.READY;

    }

    public void start() {

        flipDaysDigit1.setForegroundColor(Color.WHITE);
        flipDaysDigit2.setForegroundColor(Color.WHITE);
        flipDaysDigit3.setForegroundColor(Color.WHITE);
        flipHoursDigit1.setForegroundColor(Color.WHITE);
        flipHoursDigit2.setForegroundColor(Color.WHITE);
        flipMinutesDigit1.setForegroundColor(Color.WHITE);
        flipMinutesDigit2.setForegroundColor(Color.WHITE);
        flipSecondsDigit1.setForegroundColor(Color.WHITE);
        flipSecondsDigit2.setForegroundColor(Color.WHITE);

        if (countdownState == COUNTDOWN_STATE.READY || countdownState == COUNTDOWN_STATE.STOPPED) {
            introSoundPlayer.onSoundStopped(() -> {
                timeline.play();
            });
            Platform.runLater(introSoundPlayer);
        } else {
            timeline.play();
        }
        countdownState = COUNTDOWN_STATE.STARTED;
    }

    public void stop() {
        countdownState = COUNTDOWN_STATE.STOPPED;
        timeline.stop();
    }

    public void pause() {

        flipDaysDigit1.setForegroundColor(Color.BLUE);
        flipDaysDigit2.setForegroundColor(Color.BLUE);
        flipDaysDigit3.setForegroundColor(Color.BLUE);
        flipHoursDigit1.setForegroundColor(Color.BLUE);
        flipHoursDigit2.setForegroundColor(Color.BLUE);
        flipMinutesDigit1.setForegroundColor(Color.BLUE);
        flipMinutesDigit2.setForegroundColor(Color.BLUE);
        flipSecondsDigit1.setForegroundColor(Color.BLUE);
        flipSecondsDigit2.setForegroundColor(Color.BLUE);

        countdownState = COUNTDOWN_STATE.PAUSED;
        timeline.pause();
    }

    public void reset() {

        flipDaysDigit1.setForegroundColor(Color.WHITE);
        flipDaysDigit2.setForegroundColor(Color.WHITE);
        flipDaysDigit3.setForegroundColor(Color.WHITE);
        flipHoursDigit1.setForegroundColor(Color.WHITE);
        flipHoursDigit2.setForegroundColor(Color.WHITE);
        flipMinutesDigit1.setForegroundColor(Color.WHITE);
        flipMinutesDigit2.setForegroundColor(Color.WHITE);
        flipSecondsDigit1.setForegroundColor(Color.WHITE);
        flipSecondsDigit2.setForegroundColor(Color.WHITE);

        int d = initialDurationInSeconds / SECONDS_PER_DAY;
        int h = (initialDurationInSeconds % SECONDS_PER_DAY) / SECONDS_PER_HOUR;
        int m = ((initialDurationInSeconds % SECONDS_PER_DAY) % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE;
        int s = (((initialDurationInSeconds % SECONDS_PER_DAY) % SECONDS_PER_HOUR) % SECONDS_PER_MINUTE);

        updateFlip(flipDaysDigit3, "" + String.format("%03d", d).charAt(0));
        updateFlip(flipDaysDigit2, "" + String.format("%03d", d).charAt(1));
        updateFlip(flipDaysDigit1, "" + String.format("%03d", d).charAt(2));

        updateFlip(flipHoursDigit2, "" + String.format("%02d", h).charAt(0));
        updateFlip(flipHoursDigit1, "" + String.format("%02d", h).charAt(1));

        updateFlip(flipMinutesDigit2, "" + String.format("%02d", m).charAt(0));
        updateFlip(flipMinutesDigit1, "" + String.format("%02d", m).charAt(1));

        updateFlip(flipSecondsDigit2, "" + String.format("%02d", s).charAt(0));
        updateFlip(flipSecondsDigit1, "" + String.format("%02d", s).charAt(1));

        introTicDurationInSeconds = initialIntroTicDurationInSeconds;
        outroTicDurationInSeconds = initialOutroTicDurationInSeconds;

        countdownState = COUNTDOWN_STATE.READY;
    }

    private Label createColonLabel() {
        Label colonLabel = new Label(":");
        colonLabel.setFont(Fonts.latoRegular(126));
        colonLabel.setTextFill(Tile.FOREGROUND);
        colonLabel.setAlignment(Pos.BASELINE_CENTER);
        colonLabel.setPrefWidth(50);
        colonLabel.setPrefHeight(150);
        return colonLabel;
    }

    public void setInitialDurationInSeconds(int initialDurationInSeconds) {

        this.getChildren().clear();

        this.initialDurationInSeconds = initialDurationInSeconds;

        if (initialDurationInSeconds >= SECONDS_PER_DAY) {

            HBox flipDaysPane = new HBox(2, flipDaysDigit3, flipDaysDigit2, flipDaysDigit1);
            VBox daysPane = new VBox(20, daysLabel, flipDaysPane);
            daysPane.setAlignment(Pos.CENTER);

            HBox flipHoursPane = new HBox(2, flipHoursDigit2, flipHoursDigit1);
            VBox hoursPane = new VBox(20, hoursLabel, flipHoursPane);
            hoursPane.setAlignment(Pos.CENTER);

            HBox flipMinutesPane = new HBox(2, flipMinutesDigit2, flipMinutesDigit1);
            VBox minutesPane = new VBox(20, minutesLabel, flipMinutesPane);
            minutesPane.setAlignment(Pos.CENTER);

            HBox flipSecondsPane = new HBox(2, flipSecondsDigit2, flipSecondsDigit1);
            VBox secondsPane = new VBox(20, secondsLabel, flipSecondsPane);
            secondsPane.setAlignment(Pos.CENTER);

            this.getChildren().addAll(daysPane, createColonLabel(), hoursPane, createColonLabel(), minutesPane, createColonLabel(), secondsPane);

        } else if (initialDurationInSeconds >= SECONDS_PER_HOUR) {

            HBox flipHoursPane = new HBox(2, flipHoursDigit2, flipHoursDigit1);
            VBox hoursPane = new VBox(20, hoursLabel, flipHoursPane);
            hoursPane.setAlignment(Pos.CENTER);

            HBox flipMinutesPane = new HBox(2, flipMinutesDigit2, flipMinutesDigit1);
            VBox minutesPane = new VBox(20, minutesLabel, flipMinutesPane);
            minutesPane.setAlignment(Pos.CENTER);

            HBox flipSecondsPane = new HBox(2, flipSecondsDigit2, flipSecondsDigit1);
            VBox secondsPane = new VBox(20, secondsLabel, flipSecondsPane);
            secondsPane.setAlignment(Pos.CENTER);

            this.getChildren().addAll(hoursPane, createColonLabel(), minutesPane, createColonLabel(), secondsPane);

        } else if (initialDurationInSeconds >= SECONDS_PER_MINUTE) {

            HBox flipMinutesPane = new HBox(2, flipMinutesDigit2, flipMinutesDigit1);
            VBox minutesPane = new VBox(20, minutesLabel, flipMinutesPane);
            minutesPane.setAlignment(Pos.CENTER);

            HBox flipSecondsPane = new HBox(2, flipSecondsDigit2, flipSecondsDigit1);
            VBox secondsPane = new VBox(20, secondsLabel, flipSecondsPane);
            secondsPane.setAlignment(Pos.CENTER);

            this.getChildren().addAll(minutesPane, createColonLabel(), secondsPane);

        } else {

            HBox flipSecondsPane = new HBox(2, flipSecondsDigit2, flipSecondsDigit1);
            VBox secondsPane = new VBox(20, secondsLabel, flipSecondsPane);
            secondsPane.setAlignment(Pos.CENTER);

            this.getChildren().add(secondsPane);

        }

        duration = Duration.seconds(initialDurationInSeconds);

        reset();
    }

    private Label createLabel(final String TEXT) {
        final Font FONT = Fonts.latoRegular(48);
        final Label LABEL = new Label(TEXT);
        LABEL.setFont(FONT);
        LABEL.setTextFill(Tile.FOREGROUND);
        LABEL.setAlignment(Pos.CENTER);
        LABEL.setPrefWidth(600);
        return LABEL;
    }

    private void updateFlip(Tile flip, String s) {
        flip.setCharacters(s, " ");
        flip.setFlipText(s);
    }

    private Tile createFlipTile(final String TEXT, boolean listener, final String... CHARACTERS) {

        Tile tile = TileBuilder.create().skinType(Tile.SkinType.FLIP)
                .prefSize(400, 400)
                .minSize(200, 200)
                .flipTimeInMS(100)
                .characters(CHARACTERS)
                .build();

        tile.setPadding(new Insets(10));
        return tile;
    }


    /**
     * A class that plays a sound and calls a runnable when the sound is stopped.
     */
    private static class SoundPlayer implements Runnable {

        private final MediaPlayer mediaPlayer;

        private ObjectProperty<Runnable> runnableProperty;

        public SoundPlayer(MediaPlayer mediaPlayer) {
            this.mediaPlayer = mediaPlayer;
            this.runnableProperty = new SimpleObjectProperty();
        }

        @Override
        public void run() {

            mediaPlayer.play();

            mediaPlayer.setOnEndOfMedia(() -> {
                mediaPlayer.stop();

                if (this.runnableProperty.get() != null) Platform.runLater(this.runnableProperty.get());
            });
        }

        public void setVolume(int volume) {
            this.mediaPlayer.setVolume((double) volume / 100);
        }

        public void onSoundStopped(Runnable runnable) {
            this.runnableProperty.set(runnable);
        }

    }

}
