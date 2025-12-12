package org.example.demo5;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Slider;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class AudioController implements Initializable {

    @FXML
    private Slider volume;

    @FXML
    private ProgressBar audioProgress;

    @FXML
    private Label label_audio;

    private File file;
    private File[] files;
    private Media media;
    private MediaPlayer mediaPlayer;
    private List<File> songs;
    private int songNumber;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Папка "music" у корені проєкту (на одному рівні з src) :contentReference[oaicite:3]{index=3}
        file = new File("music");
        files = file.listFiles();
        songs = new ArrayList<>();

        if (files != null) {
            for (File f : files) {
                // можна фільтрувати тільки *.mp3, *.wav тощо
                songs.add(f);
                System.out.println("Знайдено файл: " + f.getName());
            }
        }

        if (!songs.isEmpty()) {
            songNumber = 0;
            createMediaPlayerForCurrentSong();
        }

        // Слухач для регулювання гучності, як у лекції :contentReference[oaicite:4]{index=4}
        volume.valueProperty().addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> observableValue,
                                Number oldVal, Number newVal) {
                if (mediaPlayer != null) {
                    mediaPlayer.setVolume(newVal.doubleValue() * 0.01);
                }
            }
        });
    }

    private void createMediaPlayerForCurrentSong() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }

        media = new Media(songs.get(songNumber).toURI().toString());
        mediaPlayer = new MediaPlayer(media);
        label_audio.setText(songs.get(songNumber).getName());

        // Оновлення прогрес-бара
        mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (mediaPlayer.getTotalDuration() != null &&
                    mediaPlayer.getTotalDuration().toMillis() > 0) {
                double progress = newTime.toMillis() /
                        mediaPlayer.getTotalDuration().toMillis();
                audioProgress.setProgress(progress);
            }
        });
    }

    @FXML
    void play(ActionEvent event) {
        if (mediaPlayer != null) {
            mediaPlayer.play();
            label_audio.setText(songs.get(songNumber).getName());
        }
    }

    @FXML
    void pause(ActionEvent event) {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }

    @FXML
    void next(ActionEvent event) {
        if (songs == null || songs.isEmpty()) {
            return;
        }
        songNumber++;
        if (songNumber >= songs.size()) {
            songNumber = 0;
        }
        createMediaPlayerForCurrentSong();
        mediaPlayer.play();
    }

    @FXML
    void previous(ActionEvent event) {
        if (songs == null || songs.isEmpty()) {
            return;
        }
        songNumber--;
        if (songNumber < 0) {
            songNumber = songs.size() - 1;
        }
        createMediaPlayerForCurrentSong();
        mediaPlayer.play();
    }
}

