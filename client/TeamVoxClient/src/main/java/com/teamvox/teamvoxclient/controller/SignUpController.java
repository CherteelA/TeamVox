package com.teamvox.teamvoxclient.controller;

import com.teamvox.teamvoxclient.DTO.NewClientRequest;
import com.teamvox.teamvoxclient.DTO.ServerClientDTO;
import com.teamvox.teamvoxclient.DTO.UserStatus;
import com.teamvox.teamvoxclient.Entity.User;
import com.teamvox.teamvoxclient.service.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class SignUpController {
    private final SceneManager sceneManager;
    private final ApplicationContext context;
    private final User user;
    private final AlertWindowController alertWindow;
    private final MyClient myClient;

    private final MainWindowController mainWindowController;

    @FXML
    private TextField email;

    @FXML
    private TextField username;

    @FXML
    private PasswordField password;


    @FXML
    private PasswordField confirmPassword;

    public SignUpController(SceneManager sceneManager, ApplicationContext context, User user, AlertWindowController alertWindow, MyClient myClient, MainWindowController mainWindowController) {
        this.sceneManager = sceneManager;
        this.context = context;
        this.user = user;
        this.alertWindow = alertWindow;
        this.myClient = myClient;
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
        char[] currentConfirmPassword = confirmPassword.getText().toCharArray();
        if(currentPassword.length < 6){
            alertWindow.showAlert("password is too small", context, "Warning");
            return;
        }
        if(!Arrays.equals(currentPassword, currentConfirmPassword)){
            alertWindow.showAlert("passwords are different", context, "Warning");
            return;
        }
        NewClientRequest newClientRequest = new NewClientRequest(username.getText(), email.getText(), password.getText());
        if(myClient.signUp(newClientRequest, context)){
            sceneManager.showScene("/view/MainWindowPage.fxml", "TeamVox");
        }


    }


    @FXML
    public void handleSignIn() {
        sceneManager.showScene("/view/SignInPage.fxml", "TeamVox - Sign in");
    }

}
