package com.teamvox.teamvoxclient.controller;

import com.teamvox.teamvoxclient.DTO.CreateServerDTO;
import com.teamvox.teamvoxclient.Entity.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class CreateServerController {


    private final MainWindowController mainWindowController;

    @FXML
    private TextField serverName;

    @FXML
    private TextField avatarUrl;

    private final User user;

    private final MyClient myClient;

    private final ApplicationContext context;
    private final AlertWindowController alertWindowController;

    public CreateServerController(MainWindowController mainWindowController, User user, MyClient myClient, ApplicationContext context, AlertWindowController alertWindowController) {
        this.mainWindowController = mainWindowController;
        this.user = user;
        this.myClient = myClient;
        this.context = context;
        this.alertWindowController = alertWindowController;
    }
    @FXML
    public void createServer(ActionEvent event){
        Node source = (Node) event.getSource();
        Stage s = (Stage) source.getScene().getWindow();
        s.close();
        if(avatarUrl.getText().isEmpty()){
            avatarUrl.setText("https://www.perunica.ru/uploads/posts/2011-10/1319832745_0_6065c_b70de565_l.jpg");
        }
        CreateServerDTO createServerDTO = new CreateServerDTO(user.getId(), serverName.getText(), avatarUrl.getText());
        if(myClient.createServer(createServerDTO, context)){
            alertWindowController.showAlert("Server created", context, "TeamVox");
            mainWindowController.setServers();
        }
        else{
            alertWindowController.showAlert("Server wasn`t created", context, "Warning");
        }
    }

}
