package org.example.demo5;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class HelloController implements Initializable {

    // DATEPICKER
    @FXML private DatePicker myDatePicker;
    @FXML private Label dateLabel;

    // COLORPICKER
    @FXML private ColorPicker myColorPicker;
    @FXML private AnchorPane scenePane;

    // SLIDER
    @FXML private Slider mySlider;
    @FXML private Label sliderLabel;

    // IMAGE
    @FXML private ImageView imgView;

    // VIDEO PLAYER
    @FXML private MediaView mediaView;
    private MediaPlayer videoPlayer;

    // AUDIO PLAYER
    @FXML private Label audioLabel;
    @FXML private ProgressBar audioProgress;
    @FXML private Slider audioVolume;

    private final ArrayList<File> songs = new ArrayList<>();
    private MediaPlayer audioPlayer;
    private int songIndex = 0;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // SLIDER
        if (mySlider != null) {
            mySlider.valueProperty().addListener((obs, oldVal, newVal) ->
                    sliderLabel.setText(newVal.intValue() + " балів"));
        }

        // VIDEO
        File video = new File("video.mp4");
        if (video.exists()) {
            videoPlayer = new MediaPlayer(new Media(video.toURI().toString()));
            mediaView.setMediaPlayer(videoPlayer);
        } else {
            System.out.println("video.mp4 не знайдено у корені проєкту");
        }

        // AUDIO
        File musicFolder = new File("music");
        if (musicFolder.exists() && musicFolder.isDirectory()) {
            for (File f : musicFolder.listFiles()) {
                if (f.isFile()) {
                    songs.add(f);
                }
            }
        }

        if (!songs.isEmpty()) {
            loadSong(songIndex);
        } else {
            System.out.println("У папці music немає аудіофайлів");
        }

        audioVolume.valueProperty().addListener((obs, ov, nv) -> {
            if (audioPlayer != null) {
                audioPlayer.setVolume(nv.doubleValue() / 100.0);
            }
        });
    }

    // DATE PICKER
    @FXML
    void getDate(ActionEvent event) {
        LocalDate date = myDatePicker.getValue();
        if (date != null) {
            dateLabel.setText(date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        }
    }

    // COLOR PICKER
    @FXML
    void changeColor(ActionEvent event) {
        Color c = myColorPicker.getValue();
        if (c != null) {
            scenePane.setBackground(new Background(
                    new BackgroundFill(c, CornerRadii.EMPTY, null)
            ));
        }
    }

    // IMAGE CHOOSER
    @FXML
    void chooseImage(ActionEvent e) {
        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Обрати зображення");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
        );

        File img = fileChooser.showOpenDialog(stage);
        if (img != null) {
            imgView.setImage(new Image(img.toURI().toString()));
        }
    }

    // VIDEO BUTTONS
    @FXML
    void playVideo(ActionEvent e) {
        if (videoPlayer != null) {
            videoPlayer.play();
        }
    }

    @FXML
    void pauseVideo(ActionEvent e) {
        if (videoPlayer != null) {
            videoPlayer.pause();
        }
    }

    @FXML
    void resetVideo(ActionEvent e) {
        if (videoPlayer != null) {
            videoPlayer.seek(Duration.ZERO);
            videoPlayer.play();
        }
    }

    // AUDIO
    private void loadSong(int index) {
        if (audioPlayer != null) {
            audioPlayer.stop();
        }

        File song = songs.get(index);
        audioPlayer = new MediaPlayer(new Media(song.toURI().toString()));
        audioLabel.setText(song.getName());

        audioPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            Duration total = audioPlayer.getTotalDuration();
            if (total != null && total.toMillis() > 0) {
                double progress = newTime.toMillis() / total.toMillis();
                audioProgress.setProgress(progress);
            }
        });
    }

    @FXML
    void playAudio(ActionEvent e) {
        if (audioPlayer != null) {
            audioPlayer.play();
        }
    }

    @FXML
    void pauseAudio(ActionEvent e) {
        if (audioPlayer != null) {
            audioPlayer.pause();
        }
    }

    @FXML
    void nextAudio(ActionEvent e) {
        if (songs.isEmpty()) return;

        songIndex++;
        if (songIndex >= songs.size()) {
            songIndex = 0;
        }
        loadSong(songIndex);
        audioPlayer.play();
    }

    @FXML
    void prevAudio(ActionEvent e) {
        if (songs.isEmpty()) return;

        songIndex--;
        if (songIndex < 0) {
            songIndex = songs.size() - 1;
        }
        loadSong(songIndex);
        audioPlayer.play();
    }
}
