package com.teamvox.teamvoxclient.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class AlertWindowController {

    @FXML
    private Label message;

    @Setter
    private Stage stage;

    public void setMessage(String message){
        this.message.setText(message);
    }

    public void buttonClick(){
        if (stage != null) stage.close();
    }

    public void showAlert(String msg, ApplicationContext context, String title) {
        Platform.runLater(() -> {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/AlertWindow.fxml"));


            loader.setControllerFactory(context::getBean);

            Parent root = loader.load();


            AlertWindowController controller = loader.getController();
            controller.setMessage(msg);


            Stage alertStage = new Stage();
            alertStage.setTitle(title);
            alertStage.setScene(new Scene(root));
            alertStage.initModality(Modality.APPLICATION_MODAL);

            controller.setStage(alertStage);
            alertStage.showAndWait();

        } catch (IOException e) {
            log.error(e.getMessage() + " :error");
        }
        });
    }

}
