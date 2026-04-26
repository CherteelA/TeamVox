package com.teamvox.teamvoxclient.controller;

import com.teamvox.teamvoxclient.DTO.ServerClientDTO;
import com.teamvox.teamvoxclient.DTO.UserStatus;
import com.teamvox.teamvoxclient.Entity.User;
import com.teamvox.teamvoxclient.service.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class SignInController {

    private final SceneManager sceneManager;

    private final ApplicationContext context;

    private final User user;

    private final MyClient myClient;

    private final AlertWindowController alertWindow;

    private final MainWindowController mainWindowController;

    @FXML
    private TextField email;

    @FXML
    private PasswordField password;

    public SignInController(SceneManager sceneManager, ApplicationContext context, User user, MyClient myClient, AlertWindowController alertWindow, MainWindowController mainWindowController) {
        this.sceneManager = sceneManager;
        this.context = context;
        this.user = user;
        this.myClient = myClient;
        this.alertWindow = alertWindow;
        this.mainWindowController = mainWindowController;
    }


    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9+_.-]+@(.+)$";

    public boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        Pattern pattern = Pattern.compile(EMAIL_PATTERN);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    @FXML
    public void handleEnter() {

        String currentEmail = email.getText();

        if(!isValidEmail(currentEmail)){
            alertWindow.showAlert("Wrong email", context, "Warning");
            return;
        }

        char[] currentPassword = password.getText().toCharArray();


        if(myClient.login(currentEmail, currentPassword, context)){
            sceneManager.showScene("/view/MainWindowPage.fxml", "TeamVox");
        }
    }

    @FXML
    public void handleSignUp() {
        sceneManager.showScene("/view/SignUpPage.fxml", "TeamVox - Sign up");
    }




}
