package com.teamvox.teamvoxclient.controller;

import com.teamvox.teamvoxclient.DTO.ServerDTO;

import com.teamvox.teamvoxclient.DTO.UserDTO;
import com.teamvox.teamvoxclient.DTO.UserStatus;
import com.teamvox.teamvoxclient.DTO.UserVoiceDTO;
import com.teamvox.teamvoxclient.events.ChangeScene;
import com.teamvox.teamvoxclient.events.ServerListUpdateEvent;
import com.teamvox.teamvoxclient.Entity.User;
import com.teamvox.teamvoxclient.events.UpdateVoiceConfigEvent;
import com.teamvox.teamvoxclient.events.UserStatusEvent;
import com.teamvox.teamvoxclient.service.VoiceClientManager;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import javafx.geometry.Rectangle2D;
import org.springframework.context.event.EventListener;
import java.io.IOException;
import java.util.*;

@Slf4j
@Component
public class MainWindowController {



    private final ApplicationContext context;

    private final User userData;

    private final MyClient myClient;

    @Getter
    private final Map<UUID, UserOnServerController> userCache = new HashMap<>();
    private final Map<UUID, ServerComponentController> serverCache = new HashMap<>();


    @FXML
    private ImageView avatar;

    @FXML
    private ImageView backToServers;

    @FXML
    private ImageView micro;

    @FXML
    private ImageView addUserImg;

    @FXML
    private ImageView addImg;

    @FXML
    private ImageView headphone;

    @FXML
    private ImageView settings;

    @FXML
    private ImageView createServerImg;

    @FXML
    private ImageView phone;

    @FXML
    private Label username;

    @FXML
    private Label email;

    @FXML
    private Label serverName;

    @FXML
    private Label copiedLabel;

    @FXML
    private Button backToServersButton;

    @FXML
    private Button addServerButton;

    @FXML
    private Button phoneButton;

    @FXML
    private Button createServerButton;

    @FXML
    private Button addUserLink;

    @FXML
    private ScrollPane scrollPane;

    @FXML
    private TilePane serverContainer;

    @FXML
    private TilePane offlinePane;

    @FXML
    private TilePane onlinePane;

    @FXML
    private TilePane activePane;

    @FXML
    private VBox boxActive;

    @FXML
    private VBox boxOnline;

    @FXML
    private VBox boxOffline;

    private ServerDTO currentServer = null;

    private final Image microOnImg = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/micro.png")));
    private final Image microOffImg = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/microOff.png")));
    private final Image headphoneOnImg = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/headphone.png")));
    private final Image headphoneOffImg = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/headphoneOff.png")));
    private final Image settingsImg = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/settings.png")));
    private final Image addImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/addImage.png")));
    private final Image backImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/back.png")));
    private final Image pickUpImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/pickUp.png")));
    private final Image hangOutImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/hangUp.png")));
    private final Image newServerImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/serverIcon.png")));
    private final Image addUserIMG = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/addUser.png")));

    private final VoiceClientManager voiceManager;

    @Value("${app.nattyUrl}")
    private String SERVER_IP;

    @Getter
    private UserVoiceDTO voiceData = null;

    public MainWindowController(ApplicationContext context, User user, MyClient myClient, VoiceClientManager voiceManager) {

        this.context = context;
        this.userData = user;
        this.myClient = myClient;
        this.voiceManager = voiceManager;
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
        outServer();

        username.setText(userData.getUsername());
        Platform.runLater(() -> {
            double availableWidth = username.getWidth() - username.getPadding().getLeft() - username.getPadding().getRight();
            if (availableWidth <= 0) {
                availableWidth = username.getPrefWidth();
            }
            Text helper = new Text(userData.getUsername());
            helper.setFont(username.getFont());
            double textWidth = helper.getLayoutBounds().getWidth();
            if (textWidth > availableWidth && availableWidth > 0) {
                double newSize = findFontSize(helper, availableWidth);
                username.setFont(Font.font(username.getFont().getFamily(), newSize));
            }
        });
        phone.setImage(pickUpImage);
        createServerImg.setImage(newServerImage);
        email.setText(userData.getEmail());
        micro.setImage(microOnImg);
        headphone.setImage(headphoneOnImg);
        settings.setImage(settingsImg);
        addImg.setImage(addImage);
        addUserImg.setImage(addUserIMG);
        setServers();
        backToServers.setImage(backImage);
        if(userData.getAvatar() == null) {
            setAvatar("");
        }
        else{
            setAvatar(userData.getAvatar());
        }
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
    public void handleMicroClick() {
        userData.setMicroIsActive(!userData.isMicroIsActive()); // меняем состояние
        if (userData.isMicroIsActive()) {
            micro.setImage(microOnImg);
            userData.setHeadphoneIsActive(true);
            headphone.setImage(headphoneOnImg);
            userData.setStatus((short) 4);
            if(userData.isActive()) {
                userCache.get(userData.getId()).updateState(userData.getStatus());
                myClient.status(new UserStatus(userData.getId(), userData.getStatus(), currentServer == null ? null : currentServer.getId()), context);
            }

        } else {
            micro.setImage(microOffImg);
            userData.setStatus((short) 2);
            if(userData.isActive()) {

                userCache.get(userData.getId()).updateState(userData.getStatus());
                myClient.status(new UserStatus(userData.getId(), userData.getStatus(), currentServer == null ? null : currentServer.getId()), context);
            }

        }
    }

    @FXML
    public void handleHeadphoneClick() {
        userData.setHeadphoneIsActive(!userData.isHeadphoneIsActive()); // меняем состояние
        if (userData.isHeadphoneIsActive()) {
            headphone.setImage(headphoneOnImg);
            if(userData.isMicroIsActive()){
                userData.setStatus((short) 4);
                if(userData.isActive()) {
                    userCache.get(userData.getId()).updateState(userData.getStatus());
                    myClient.status(new UserStatus(userData.getId(), userData.getStatus(), currentServer == null ? null : currentServer.getId()), context);
                }
            }
            else {
                userData.setStatus((short) 2);
                if(userData.isActive()) {
                    userCache.get(userData.getId()).updateState(userData.getStatus());
                    myClient.status(new UserStatus(userData.getId(), userData.getStatus(), currentServer == null ? null : currentServer.getId()), context);
                }
            }
        } else {
            userData.setMicroIsActive(false);
            micro.setImage(microOffImg);
            headphone.setImage(headphoneOffImg);
            userData.setStatus((short) 3);
            if(userData.isActive()) {
                userCache.get(userData.getId()).updateState(userData.getStatus());
                myClient.status(new UserStatus(userData.getId(), userData.getStatus(), currentServer == null ? null : currentServer.getId()), context);
            }


        }
    }

    @FXML
    public void handleSettings() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/SettingsPage.fxml"));

            loader.setControllerFactory(context::getBean);
            Parent root = loader.load();

            Stage settingsStage = new Stage();
            settingsStage.setTitle("Settings");

            settingsStage.initModality(Modality.APPLICATION_MODAL);

            settingsStage.initOwner(settings.getScene().getWindow());


            Scene scene = new Scene(root);
            addHotkeys(scene);
            settingsStage.setScene(scene);

            settingsStage.setResizable(false);

            settingsStage.showAndWait();

        } catch (IOException e) {
            log.error("Критическая ошибка при загрузке SettingsPage.fxml: ", e);
        }
    }



    public void setServers() {
        scrollPane.setVvalue(0.0);
        scrollPane.setLayoutY(131);
        scrollPane.setPrefHeight(272);
        serverName.setVisible(false);
        outServer();
        userCache.clear();


        List<ServerDTO> servers = myClient.loadServers(userData.getId(), context);

        for (ServerDTO server : servers) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ServerComponent.fxml"));
                loader.setControllerFactory(context::getBean);

                Parent serverNode = loader.load();


                ServerComponentController controller = loader.getController();


                controller.initData(server);
                serverNode.setUserData(server);

                serverNode.setOnMouseClicked(event -> {
                    ServerDTO clickedServer = (ServerDTO) serverNode.getUserData();
                    currentServer = server;
                    setUsers(server);
                    myClient.status(new UserStatus(userData.getId(), userData.getStatus(), server.getId()), context);
                    myClient.subscribeToStoreUpdates(currentServer.getId());

                });

                serverCache.put(server.getId(), controller);
                serverContainer.getChildren().add(serverNode);
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
    }

    private void setUsers(ServerDTO server){
        serverName.setVisible(true);
        serverCache.clear();
        scrollPane.setVvalue(0.0);
        serverName.setText(server.getName());
        Platform.runLater(() -> {
            double availableWidth = serverName.getWidth() - serverName.getPadding().getLeft() - serverName.getPadding().getRight();
            if (availableWidth <= 0) {
                availableWidth = serverName.getPrefWidth();
            }
            Text helper = new Text(server.getName());
            helper.setFont(serverName.getFont());
            double textWidth = helper.getLayoutBounds().getWidth();
            if (textWidth > availableWidth && availableWidth > 0) {
                double newSize = findFontSize(helper, availableWidth);
                serverName.setFont(Font.font(serverName.getFont().getFamily(), newSize));
            }
        });



        scrollPane.setLayoutY(165);
        scrollPane.setPrefHeight(238);
        onServer();




        List<UserDTO> users = myClient.loadUsers(server.getId(), context);

        for (UserDTO user : users) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/UserOnServerComponent.fxml"));
                loader.setControllerFactory(context::getBean);

                Parent userCard = loader.load();


                UserOnServerController controller = loader.getController();


                controller.initData(
                        user.getAvatar(),
                        user.getName()
                );

                if(user.getStatus() > 1 && !user.getServer().equals(currentServer.getId())){
                    controller.updateState((short) 1);
                }
                else{
                    controller.updateState(user.getStatus());
                }
                userCard.setUserData(user);
                userCache.put(user.getId(), controller);

                switch (controller.getStatus()){
                    case 0 -> offlinePane.getChildren().add(userCard);
                    case 1 -> onlinePane.getChildren().add(userCard);
                    default -> activePane.getChildren().add(userCard);
                }
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }

        if(activePane.getChildren().isEmpty()){
            boxActive.setManaged(false);
            boxActive.setVisible(false);
        }
        if(onlinePane.getChildren().isEmpty()){
            boxOnline.setManaged(false);
            boxOnline.setVisible(false);
        }
        if(offlinePane.getChildren().isEmpty()){
            boxOffline.setManaged(false);
            boxOffline.setVisible(false);
        }


    }

    public void addServer(){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/AddServerPage.fxml"));
            loader.setControllerFactory(context::getBean);
            Parent root = loader.load();

            AddServerController controller = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Add server");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            Scene scene = new Scene(root);
            addHotkeys(scene);

            stage.setScene(scene);

            stage.showAndWait();
        }catch (IOException e) {
            log.error(e.getMessage());
        }
    }

    public void backToServersClick(){
        if(userData.isActive()) {
            myClient.addServerStatus(currentServer.getId(), (short) 6, context);
            myClient.exitFromVoiceServer(context);
        }
        serverContainer.getChildren().clear();
        userData.setActive(false);
        currentServer = null;
        userData.setStatus((short) 1);
        myClient.status(new UserStatus(userData.getId(), userData.getStatus(), null), context);
        myClient.leaveServer();
        setServers();
    }

    public void phoneButtonClick(){
        if(userData.isActive()){
            myClient.addServerStatus(currentServer.getId(), (short) 6, context);
            phone.setImage(pickUpImage);
            userData.setActive(false);

            voiceManager.stop();
            voiceData = null;

            myClient.exitFromVoiceServer(context);
            if(userData.getStatus() == 4) {
                userData.setStatus((short) 1);

            }
            else{
                userCache.get(userData.getId()).updateState((short) 1);
            }
            myClient.status(new UserStatus(userData.getId(), (short) 1, currentServer == null ? null : currentServer.getId()), context);


        }
        else{
            phone.setImage(hangOutImage);
            userData.setActive(true);
            myClient.addServerStatus(currentServer.getId(), (short) 5, context);
            if(userData.getStatus() == 1){
                userData.setStatus((short)4);
            }
            voiceData  = myClient.enterOnVoiceServer(currentServer.getId(), context);

            if (voiceData != null && voiceData.getSecretKey() != null) {
                voiceManager.startVoice(
                        SERVER_IP,
                        voiceData.getUdpPort(),
                        voiceData.getSecretKey(),
                        userData.getSelectedMicrophone(),
                        userData.getSelectedHeadphone()
                );
            }

            myClient.status(new UserStatus(userData.getId(),  userData.getStatus(), currentServer == null ? null : currentServer.getId()), context);
        }
    }

    @EventListener
    public void updateVoiceConfig(UpdateVoiceConfigEvent event){
        if(userData.isActive()) {
            new Thread(() -> {
                voiceManager.stop();
                try { Thread.sleep(200); } catch (InterruptedException e) {}
                voiceManager.startVoice(
                        SERVER_IP,
                        voiceData.getUdpPort(),
                        voiceData.getSecretKey(),
                        userData.getSelectedMicrophone(),
                        userData.getSelectedHeadphone()
                );
            }).start();
        }
    }


    public void createServer(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CreateServerPage.fxml"));

            loader.setControllerFactory(context::getBean);
            Parent root = loader.load();

            Stage createServerStage = new Stage();
            createServerStage.setTitle("Create server");

            createServerStage.initModality(Modality.APPLICATION_MODAL);

            createServerStage.initOwner(settings.getScene().getWindow());


            Scene scene = new Scene(root);
            addHotkeys(scene);
            createServerStage.setScene(scene);
            createServerStage.setResizable(false);

            createServerStage.showAndWait();

        } catch (IOException e) {
            log.error(e.getMessage());
        }
    }

    public void changeData(){
        username.setText(userData.getUsername());
        Platform.runLater(() -> {
            double availableWidth = username.getWidth() - username.getPadding().getLeft() - username.getPadding().getRight();
            if (availableWidth <= 0) {
                availableWidth = username.getPrefWidth();
            }
            Text helper = new Text(userData.getUsername());
            helper.setFont(username.getFont());
            double textWidth = helper.getLayoutBounds().getWidth();
            if (textWidth > availableWidth && availableWidth > 0) {
                double newSize = findFontSize(helper, availableWidth);
                username.setFont(Font.font(username.getFont().getFamily(), newSize));
            }
        });

        email.setText(userData.getEmail());
        setAvatar(userData.getAvatar());
    }


    @EventListener
    public void handleServerDeleted(ServerListUpdateEvent event) {
        setServers();
    }

    @EventListener
    public void handleUserUpdateStatus(UserStatusEvent event) {

        //работа с сервером
        if(event.getUserStatus().getId() == null && event.getUserStatus().getServer()!=null){
            //вход выход клиента
            if(event.getUserStatus().getStatus() == 5 || event.getUserStatus().getStatus() == 6) {
                if(currentServer == null){
                    setServers();
                }

                return;
            }

            //удаление сервера
            if(userCache.isEmpty()){
                setServers();
            }
            else if(currentServer.getId().equals(event.getUserStatus().getServer())){
                if(event.getUserStatus().getStatus() == 0){
                    setUsers(currentServer);
                }
                else{
                    backToServersClick();
                }
            }
            return;
        }


        UserOnServerController userOnServerController = userCache.get(event.getUserStatus().getId());
        if(userOnServerController!=null) {
            if(event.getUserStatus().getStatus() > 1 && !event.getUserStatus().getServer().equals(currentServer.getId())){
                event.getUserStatus().setStatus((short) 1);
            }
            if(event.getUserStatus().getStatus() > 1 && userOnServerController.getStatus() > 1) {
                userOnServerController.updateState(event.getUserStatus().getStatus());
            }
            else{
                if(event.getUserStatus().getStatus() == 1 && userOnServerController.getStatus() == 1){
                    return;
                }
                if(currentServer != null) {
                    setUsers(currentServer);
                }
            }
        }
        else if(!userCache.isEmpty() && currentServer != null){
            setUsers(currentServer);
        }

    }


    private void onServer(){
        phoneButton.setVisible(true);
        addServerButton.setVisible(false);
        backToServersButton.setVisible(true);
        createServerButton.setVisible(false);
        boolean creator = currentServer.getCreator().equals(userData.getId());
        addUserLink.setVisible(creator);
        serverContainer.getChildren().clear();
        boxActive.setVisible(true);
        boxOffline.setVisible(true);
        boxOnline.setVisible(true);
        boxActive.setManaged(true);
        boxOffline.setManaged(true);
        boxOnline.setManaged(true);
        offlinePane.getChildren().clear();
        onlinePane.getChildren().clear();
        activePane.getChildren().clear();

        serverContainer.setVisible(false);
        serverContainer.setManaged(false);
        offlinePane.setVisible(true);
        onlinePane.setVisible(true);
        activePane.setVisible(true);

    }

    private void outServer(){
        phoneButton.setVisible(false);
        addServerButton.setVisible(true);
        backToServersButton.setVisible(false);
        createServerButton.setVisible(true);
        addUserLink.setVisible(false);
        serverContainer.getChildren().clear();
        boxActive.setVisible(false);
        boxOffline.setVisible(false);
        boxOnline.setVisible(false);
        boxActive.setManaged(false);
        boxOffline.setManaged(false);
        boxOnline.setManaged(false);
        offlinePane.getChildren().clear();
        onlinePane.getChildren().clear();
        activePane.getChildren().clear();
        serverContainer.setVisible(true);
        serverContainer.setManaged(true);
        offlinePane.setVisible(false);
        onlinePane.setVisible(false);
        activePane.setVisible(false);

    }

    @FXML
    public void createLink(){
        String link = myClient.getInviteLink(currentServer.getId(), context);
        if(!link.isEmpty()){
            final Clipboard clipboard = Clipboard.getSystemClipboard();
            final ClipboardContent content = new ClipboardContent();
            content.putString(link);
            clipboard.setContent(content);

            copiedLabel.setVisible(true);
            PauseTransition delay = new PauseTransition(Duration.millis(800));
            delay.setOnFinished(event -> copiedLabel.setVisible(false));
            delay.play();
        }
    }



    public void addHotkeys(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {

            if (event.getTarget() instanceof TextInputControl) {
                return;
            }
            String pressedKeyName = event.getCode().getName();
            if (pressedKeyName.equals(userData.getMicroHotkey())) {
                handleMicroClick();
                event.consume();
            }
            else if(pressedKeyName.equals(userData.getHeadphoneHotkey())){
                handleHeadphoneClick();
                event.consume();
            }

        });
    }




}
