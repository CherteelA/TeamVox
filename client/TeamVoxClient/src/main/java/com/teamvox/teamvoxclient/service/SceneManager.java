package com.teamvox.teamvoxclient.service;

import com.teamvox.teamvoxclient.events.ChangeScene;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.Setter;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Setter
public class SceneManager {

    private final ConfigurableApplicationContext springContext;
    private Stage primaryStage;

    private final HotkeyManager hotkeyManager;

    public SceneManager(ConfigurableApplicationContext springContext, HotkeyManager hotkeyManager) {
        this.springContext = springContext;
        this.hotkeyManager = hotkeyManager;
    }

    public void init(Stage stage) {
        this.primaryStage = stage;
    }


    public void showScene(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));

            loader.setControllerFactory(springContext::getBean);

            Parent root = loader.load();
            Scene scene = new Scene(root);


            String css = getClass().getResource("/css/styles.css").toExternalForm();
            scene.getStylesheets().add(css);
            hotkeyManager.addHotkeys(scene);

            primaryStage.setTitle(title);
            primaryStage.setResizable(false);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить FXML: " + fxmlPath, e);
        }
    }

    @EventListener
    public void changeSceneSignIn(ChangeScene event){
        showScene("/view/SignInPage.fxml", "TeamVox - Sign in");
    }

}