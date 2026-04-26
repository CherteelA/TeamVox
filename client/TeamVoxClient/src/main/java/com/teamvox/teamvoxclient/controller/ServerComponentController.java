package com.teamvox.teamvoxclient.controller;

import com.teamvox.teamvoxclient.DTO.ServerDTO;
import com.teamvox.teamvoxclient.DTO.UserServerDTO;
import com.teamvox.teamvoxclient.events.ServerListUpdateEvent;
import com.teamvox.teamvoxclient.Entity.User;
import com.teamvox.teamvoxclient.service.HotkeyManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Objects;
import java.util.UUID;

@Data
@Slf4j
@Component
@Scope("prototype")
public class ServerComponentController {

    private final MyClient myClient;

    private final ApplicationContext context;

    private final HotkeyManager hotkeyManager;

    private final User user;

    private final ApplicationEventPublisher eventPublisher;

    @FXML
    private Label serverName;


    @FXML
    private Label countUsersOnline;

    @FXML
    private ImageView avatar;

    @FXML
    private ImageView deleteServerImage;

    private UUID serverId;

    private UUID creatorId;
    String basUrlAvatar = "https://www.perunica.ru/uploads/posts/2011-10/1319832745_0_6065c_b70de565_l.jpg";
    private final Image deleteImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/trash.png")));

    public ServerComponentController(MyClient myClient, ApplicationContext context, HotkeyManager hotkeyManager, User user, ApplicationEventPublisher eventPublisher) {
        this.myClient = myClient;
        this.context = context;
        this.hotkeyManager = hotkeyManager;
        this.user = user;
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

    public void initData(ServerDTO server) {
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


        countUsersOnline.setText(server.getOnline().toString() + "/" + server.getAllUsers().toString());
        Image img;
        try {
            img = new Image(server.getAvatar(), true);
        }catch (IllegalArgumentException e){
            img = new Image(basUrlAvatar, true);
        }

        setAvatar(img);
        deleteServerImage.setImage(deleteImage);
        this.serverId = serverId;
        this.creatorId = creatorId;
    }

    private void setAvatar(Image img) {
        if (img.isBackgroundLoading() && img.getProgress() < 1.0) {
            img.progressProperty().addListener((obs, old, progress) -> {
                if (progress.doubleValue() == 1.0) {
                    applyCircleClip(img);
                }
            });
        } else {
            applyCircleClip(img);
        }
    }

    private void applyCircleClip(Image img) {
        double width = img.getWidth();
        double height = img.getHeight();

        // 1. Находим размер квадрата (по меньшей стороне)
        double size = Math.min(width, height);

        // 2. Центрируем область выреза (Viewport)
        double x = (width - size) / 2;
        double y = (height - size) / 2;
        avatar.setViewport(new Rectangle2D(x, y, size, size));

        // 3. Устанавливаем размер ImageView в UI
        double displaySize = 74; // Подбери этот размер под свой черный круг в FXML
        avatar.setFitWidth(displaySize);
        avatar.setFitHeight(displaySize);

        // 4. ДЕЛАЕМ КРУГ
        // Центр круга должен быть ровно посередине ImageView
        double radius = displaySize / 2;
        Circle clip = new Circle(radius, radius, radius);
        avatar.setClip(clip);

        avatar.setImage(img);
    }

    public void deleteServer(){


        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/SignOutDialog.fxml"));
            loader.setControllerFactory(context::getBean);
            Parent root = loader.load();

            SignOutController controller = loader.getController();
            controller.setDialogText("Do you want delete server");
            Stage stage = new Stage();
            stage.setTitle("Sign out");
            stage.initModality(Modality.APPLICATION_MODAL);

            Scene scene = new Scene(root);
            hotkeyManager.addHotkeys(scene);

            stage.setScene(scene);

            stage.showAndWait();

            if (controller.isConfirmed()) {
                if(user.getId().equals(creatorId)) {
                    myClient.logOutFromServerStatus(serverId, 1, context);
                    myClient.deleteServer(serverId, context);
                }else{
                    myClient.logOutFromServer(new UserServerDTO(user.getId(), serverId), context);
                    myClient.logOutFromServerStatus(serverId, 0, context);
                }
                eventPublisher.publishEvent(new ServerListUpdateEvent());

            }

        }catch (IOException e) {
            log.error(e.getMessage());
        }
    }

}
