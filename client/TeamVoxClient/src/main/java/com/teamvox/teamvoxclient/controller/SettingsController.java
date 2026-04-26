package com.teamvox.teamvoxclient.controller;

import com.teamvox.teamvoxclient.DTO.ChangeClientData;
import com.teamvox.teamvoxclient.DTO.UserDTO;
import com.teamvox.teamvoxclient.DTO.UserStatus;
import com.teamvox.teamvoxclient.Entity.User;
import com.teamvox.teamvoxclient.events.UpdateVoiceConfigEvent;
import com.teamvox.teamvoxclient.events.UserStatusEvent;
import com.teamvox.teamvoxclient.service.HotkeyManager;
import com.teamvox.teamvoxclient.service.LocalCacheService;
import com.teamvox.teamvoxclient.service.SceneManager;
import com.teamvox.teamvoxclient.service.VoiceClientManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import javax.sound.sampled.SourceDataLine;
import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

@Slf4j
@Component
public class SettingsController {

    private final SceneManager sceneManager;

    private final ApplicationContext context;

    private final User user;
    private final LocalCacheService localCacheService;

    private final MyClient myClient;

    private final MainWindowController mainWindowController;

    private final HotkeyManager hotkeyManager;

    private final VoiceClientManager voiceClientManager;

    @FXML
    private ImageView avatar;

    @FXML
    private ImageView checkMark1;

    @FXML
    private ImageView checkMark2;

    @FXML
    private ImageView trash2;

    @FXML
    private ImageView trash1;

    @FXML
    private ImageView exit;

    @FXML
    private Pane rootPane;

    @FXML
    private Label username;

    @FXML
    private TextField usernameChangeField;

    @FXML
    private TextField bindMicro;

    @FXML
    private TextField bindHeadphone;

    @FXML
    private TextField avatarChangeField;

    @FXML
    private Label email;

    @FXML
    private ComboBox<String> microChoice;

    @FXML
    private ComboBox<String> headPhoneChoice;


    @FXML
    private Slider microSlider;

    @FXML
    private Slider headphoneSlider;

    private final Image chackMarkImage = new Image(getClass().getResourceAsStream("/images/checkMark.png"));
    private final Image trash = new Image(getClass().getResourceAsStream("/images/trash.png"));
    private final Image exitImage = new Image(getClass().getResourceAsStream("/images/exit.png"));
     private final ApplicationEventPublisher eventPublisher;


    public SettingsController(SceneManager sceneManager, User user, ApplicationContext context, LocalCacheService localCacheService, MyClient myClient, MainWindowController mainWindowController, HotkeyManager hotkeyManager, VoiceClientManager voiceClientManager, ApplicationEventPublisher eventPublisher) {
        this.sceneManager = sceneManager;
        this.user = user;

        this.context = context;
        this.localCacheService = localCacheService;
        this.myClient = myClient;
        this.mainWindowController = mainWindowController;
        this.hotkeyManager = hotkeyManager;
        this.voiceClientManager = voiceClientManager;
        this.eventPublisher = eventPublisher;
    }
    private double findFontSize(Text helper, double availableWidth){
        double fontSize = 24;
        while (fontSize >= 8){
            helper.setFont(Font.font(fontSize));
            double textWidth = helper.getLayoutBounds().getWidth();
            if(textWidth < availableWidth){
                return fontSize-1;
            }
            fontSize--;
        }
        return 8;
    }
    @FXML
    public void initialize() {

        username.setText(user.getUsername());

        Platform.runLater(() -> {
            double availableWidth = username.getWidth() - username.getPadding().getLeft() - username.getPadding().getRight();
            if (availableWidth <= 0) {
                availableWidth = username.getPrefWidth();
            }
            Text helper = new Text(user.getUsername());
            helper.setFont(username.getFont());
            double textWidth = helper.getLayoutBounds().getWidth();
            if (textWidth > availableWidth && availableWidth > 0) {
                double newSize = findFontSize(helper, availableWidth);
                username.setFont(Font.font(username.getFont().getFamily(), newSize));
            }
        });
        double headphoneVolume = localCacheService.getHeadphoneVolume();
        double microSensitive = localCacheService.getMicroSensitive();

        setupSlider(microSlider, microSensitive);
        setupSlider(headphoneSlider, headphoneVolume);
        microSlider.setShowTickLabels(false);
        headphoneSlider.setShowTickLabels(false);
        microSlider.setShowTickMarks(false);
        headphoneSlider.setShowTickMarks(false);

        email.setText(user.getEmail());
        if(user.getAvatar() == null) {
            setAvatar("");
        }
        else{
            setAvatar(user.getAvatar());
        }

        checkMark1.setImage(chackMarkImage);
        checkMark2.setImage(chackMarkImage);
        trash1.setImage(trash);
        trash2.setImage(trash);
        exit.setImage(exitImage);

        if (user.getSelectedMicrophone() != null) {
            microChoice.setValue(user.getSelectedMicrophone());
        }
        if (user.getSelectedHeadphone() != null) {
            headPhoneChoice.setValue(user.getSelectedHeadphone());
        }

        if(user.getMicroHotkey() != null){
            bindMicro.setText(user.getMicroHotkey());
        }

        if(user.getHeadphoneHotkey() != null){
            bindHeadphone.setText(user.getHeadphoneHotkey());
        }

        fillAudioDevices();
        Platform.runLater(() -> {
            rootPane.getScene().setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    handleEscape();
                }
            });
        });


        microChoice.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                user.setSelectedMicrophone(newValue);
                localCacheService.setMicro(user);
                eventPublisher.publishEvent(new UpdateVoiceConfigEvent());
            }
        });


        headPhoneChoice.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {

                user.setSelectedHeadphone(newValue);
                localCacheService.setHeadphone(user);
                eventPublisher.publishEvent(new UpdateVoiceConfigEvent());
            }
        });

    }



    public void handleEscape() {
        sceneManager.showScene("/view/MainWindowPage.fxml", "TeamVox");
    }

    public void setAvatar(String url){
        String imageUrl = "https://www.perunica.ru/uploads/posts/2011-10/1319832745_0_6065c_b70de565_l.jpg";

        Image img;
        try {
            img = new Image(url, true);
        }catch (IllegalArgumentException e){
            img = new Image(imageUrl, true);
        }

        Image finalImg = img;
        finalImg.progressProperty().addListener((obs, oldProgress, newProgress) -> {
            if (newProgress.doubleValue() == 1.0) {
                double width = finalImg.getWidth();
                double height = finalImg.getHeight();
                double size = Math.min(width, height);
                double x = (width - size) / 2;
                double y = (height - size) / 2;

                avatar.setViewport(new Rectangle2D(x, y, size, size));
                avatar.setFitWidth(100);
                avatar.setFitHeight(100);
                avatar.setClip(new Circle(50, 50, 50));
                avatar.setImage(finalImg);
            }
        });
    }


    @FXML
    public void changeUsername(){

        ChangeClientData changeClientData = new ChangeClientData(user.getId(), usernameChangeField.getText(), "");
        if(myClient.changeEmail(changeClientData, context)){
            user.setUsername(usernameChangeField.getText());
            usernameChangeField.clear();
            username.setText(user.getUsername());
            mainWindowController.changeData();
        }
    }

    @FXML
    public void changeAvatar(){

        ChangeClientData changeClientData = new ChangeClientData(user.getId(), "", avatarChangeField.getText());
        if(myClient.changeAvatar(changeClientData, context)){
            user.setAvatar(avatarChangeField.getText());
            avatarChangeField.clear();
            setAvatar(user.getAvatar());
            mainWindowController.changeData();
        }
    }




    public void fillAudioDevices() {
        ObservableList<String> mics = FXCollections.observableArrayList();
        ObservableList<String> speakers = FXCollections.observableArrayList();


        Mixer.Info[] mixerInfos = AudioSystem.getMixerInfo();

        for (Mixer.Info info : mixerInfos) {
            Mixer mixer = AudioSystem.getMixer(info);


            if (mixer.isLineSupported(new TargetDataLine.Info(TargetDataLine.class, null))) {
                if (!mics.contains(info.getName())) {
                    mics.add(info.getName());
                }
            }
            if (mixer.isLineSupported(new SourceDataLine.Info(SourceDataLine.class, null))) {
                if (!speakers.contains(info.getName())) {
                    speakers.add(info.getName());
                }
            }
        }

        microChoice.setItems(mics);
        headPhoneChoice.setItems(speakers);

    }



    @FXML
    public void handleHotkeyPicker(KeyEvent event) {

        TextField sourceField = (TextField) event.getSource();

        KeyCode code = event.getCode();

        if (code.isModifierKey()) return;

        sourceField.setText(code.getName());

        if (sourceField == bindMicro) {

            if(user.getHeadphoneHotkey() != null && user.getHeadphoneHotkey().equals(bindMicro.getText())) {
                bindMicro.setText("");
            }else {
                user.setMicroHotkey(code.getName());
                localCacheService.setBindMicro(user);
            }
        } else if (sourceField == bindHeadphone) {

            if(user.getMicroHotkey() != null && user.getMicroHotkey().equals(bindHeadphone.getText())) {
                bindHeadphone.setText("");
            }else {
                user.setHeadphoneHotkey(code.getName());
                localCacheService.setBindHeadphone(user);
            }

        }

        sourceField.getParent().requestFocus();
    }

    public void unbindMicro(){
        bindMicro.setText("");
        user.setMicroHotkey("");
        localCacheService.setBindMicro(user);
    }
    public void unbindHeadphone(){
        bindHeadphone.setText("");
        user.setHeadphoneHotkey("");
        localCacheService.setBindHeadphone(user);
    }

    public void signOut(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/SignOutDialog.fxml"));
            loader.setControllerFactory(context::getBean);
            Parent root = loader.load();

            SignOutController controller = loader.getController();
            controller.setDialogText("Do you want to sign out");
            Stage stage = new Stage();
            stage.setTitle("Sign out");
            stage.initModality(Modality.APPLICATION_MODAL);

            Scene scene = new Scene(root);
            hotkeyManager.addHotkeys(scene);

            stage.setScene(scene);

            stage.showAndWait();

            if (controller.isConfirmed()) {
                System.out.println("Пользователь подтвердил выход!");
                Node source = (Node) event.getSource();
                Stage s = (Stage) source.getScene().getWindow();
                s.close();
                myClient.logout(context);
                myClient.status(new UserStatus(user.getId(), (short) 0, null), context);
                user.freeData();
                myClient.setAccessToken(null);
                myClient.setRefreshToken(null);
                localCacheService.clear();
                sceneManager.showScene("/view/SignInPage.fxml", "TeamVox - Sign in");
                if (myClient.getWebSession() != null && myClient.getWebSession().isConnected()) {
                    try {
                        myClient.getWebSession().disconnect();
                        log.info("WebSocket сессия закрыта штатно.");
                    } catch (Exception e) {
                        log.error("Ошибка при закрытии сокета: " + e.getMessage());
                    }
                }

            } else {
                System.out.println("Пользователь передумал");
            }

        }catch (IOException e) {
            log.error(e.getMessage());
        }
    }



    private void setupSlider(Slider slider, double volume) {
        // Устанавливаем диапазон значений (0-100)
        slider.setMin(0);
        slider.setMax(100);

        // Устанавливаем текущее значение
        slider.setValue(volume);

        // Опционально: настройки внешнего вида
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit(25);
        slider.setMinorTickCount(4);
        slider.setBlockIncrement(5);


        slider.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateSliderColor(slider, newValue.doubleValue());
            double val = newValue.doubleValue();
            if (slider == microSlider) {
                float micGain = (float) (val / 50.0);
                voiceClientManager.setMicSensitivity(micGain);
                localCacheService.setMicroSensitive(val);
            }
            else if (slider == headphoneSlider) {
                float db = (val <= 0) ? -80.0f : (float) (20 * Math.log10(val / 100.0));
                voiceClientManager.setVolume(db);
                localCacheService.setHeadphoneVolume(val);
            }
        });


        slider.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                // Небольшая задержка для применения CSS
                javafx.application.Platform.runLater(() -> {
                    updateSliderColor(slider, volume);
                });
            }
        });

        javafx.application.Platform.runLater(() -> {
            if (slider.getScene() != null) {
                updateSliderColor(slider, volume);
            }
        });
    }

    private void updateSliderColor(Slider slider, double value) {
        javafx.application.Platform.runLater(() -> {
            if (slider.getScene() == null) {
                return;
            }

            slider.applyCss();
            slider.layout();

            javafx.scene.layout.StackPane track = (javafx.scene.layout.StackPane) slider.lookup(".track");

            if (track != null) {
                String color = getSliderColor(slider);
                String style = String.format(Locale.US,
                        "-fx-background-color: linear-gradient(to right, %s 0%%, %s %f%%, #969696 %f%%, #969696 100%%);",
                        color, color, value, value
                );
                track.setStyle(style);
            } else {
                javafx.application.Platform.runLater(() -> {
                    updateSliderColor(slider, value);
                });
            }
        });
    }

    private String getSliderColor(Slider slider) {
        if (slider == microSlider) {
            return "#2D819D";
        } else if (slider == headphoneSlider) {
            return "#6AA84F";
        }
        return "#4A90E2";
    }


}
