package com.teamvox.teamvoxclient.controller;

import com.teamvox.teamvoxclient.events.ServerListUpdateEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;



@Component
@Scope("prototype")
public class AddServerController {
    @FXML
    private TextField serverUrl;

    private final ApplicationEventPublisher eventPublisher;

    private final MyClient myClient;

    private final ApplicationContext context;

    public AddServerController(ApplicationEventPublisher eventPublisher, MyClient myClient, ApplicationContext context) {
        this.eventPublisher = eventPublisher;
        this.myClient = myClient;
        this.context = context;
    }

    private void close(javafx.event.ActionEvent event) {
        javafx.scene.Node source = (javafx.scene.Node) event.getSource();
        javafx.stage.Stage stage = (javafx.stage.Stage) source.getScene().getWindow();
        stage.close();
    }

    public void addServer(javafx.event.ActionEvent event){
        myClient.enterToServer(serverUrl.getText(), context);
        eventPublisher.publishEvent(new ServerListUpdateEvent());

        close(event);
    }
}
