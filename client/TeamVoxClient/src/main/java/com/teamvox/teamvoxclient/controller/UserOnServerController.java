package com.teamvox.teamvoxclient.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import lombok.Data;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope("prototype")
@Component
@Data
public class UserOnServerController {

    @FXML
    private Pane userPane;

    @FXML
    private ImageView avatar;

    @FXML
    private Label userNameField;

    private short status;
    String basUrlAvatar = "https://www.perunica.ru/uploads/posts/2011-10/1319832745_0_6065c_b70de565_l.jpg";
    public void updateState(int state) {
        String color;
        status = (short) state;
        switch (state) {
            case 4 -> color = "#2ecc71";
            case 2 -> color = "#e7923c";
            case 3 -> color = "#e74c3c";
            case 1 -> color = "#5268f2";
            default -> color = "#49576e";
        };

        userPane.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 10;");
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

    public void initData(String avatarUrl, String userName) {
        userNameField.setText(userName);
        Platform.runLater(() -> {
            double availableWidth = userNameField.getWidth() - userNameField.getPadding().getLeft() - userNameField.getPadding().getRight();
            if (availableWidth <= 0) {
                availableWidth = userNameField.getPrefWidth();
            }
            Text helper = new Text(userName);
            helper.setFont(userNameField.getFont());
            double textWidth = helper.getLayoutBounds().getWidth();
            if (textWidth > availableWidth && availableWidth > 0) {
                double newSize = findFontSize(helper, availableWidth);
                userNameField.setFont(Font.font(userNameField.getFont().getFamily(), newSize));
            }
        });
        Image img;
        try {
            img = new Image(avatarUrl, true);
        }catch (IllegalArgumentException e){
            img = new Image(basUrlAvatar, true);
        }
        setAvatar(img);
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

        double size = Math.min(width, height);

        double x = (width - size) / 2;
        double y = (height - size) / 2;
        avatar.setViewport(new Rectangle2D(x, y, size, size));


        double displaySize = 38;
        avatar.setFitWidth(displaySize);
        avatar.setFitHeight(displaySize);
        double radius = displaySize / 2;
        Circle clip = new Circle(radius, radius, radius);
        avatar.setClip(clip);

        avatar.setImage(img);
    }

}
