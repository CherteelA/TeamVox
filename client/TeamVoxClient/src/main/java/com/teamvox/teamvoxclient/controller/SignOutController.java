package com.teamvox.teamvoxclient.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class SignOutController {

    @FXML
    private Label text;

    private boolean isAccess = false;

    private void close(javafx.event.ActionEvent event) {
        javafx.scene.Node source = (javafx.scene.Node) event.getSource();
        javafx.stage.Stage stage = (javafx.stage.Stage) source.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void logOut(javafx.event.ActionEvent event){
        isAccess = true;
        close(event);
    }

    public void setDialogText(String message) {
        text.setText(message);
    }

    @FXML
    public void backToSettings(javafx.event.ActionEvent event){
        isAccess = false;
        close(event);
    }

    public boolean isConfirmed(){
        return isAccess;
    }

}
