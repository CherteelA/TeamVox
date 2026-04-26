package com.teamvox.teamvoxclient;


import com.teamvox.teamvoxclient.DTO.UserDTO;
import com.teamvox.teamvoxclient.DTO.UserStatus;
import com.teamvox.teamvoxclient.Entity.User;
import com.teamvox.teamvoxclient.controller.MainWindowController;
import com.teamvox.teamvoxclient.controller.MyClient;
import com.teamvox.teamvoxclient.service.LocalCacheService;
import com.teamvox.teamvoxclient.service.SceneManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;


@Slf4j
public class JavaFxApplication extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        this.springContext = new SpringApplicationBuilder()
                .sources(TeamVoxClientApplication.class) // Твой главный класс со @SpringBootApplication
                .run();
    }

    @Override
    public void start(Stage primaryStage) {
        Font.loadFont(getClass().getResourceAsStream("/fonts/AveriaGruesaLibre-Regular.ttf"), 10);
        SceneManager sceneManager = springContext.getBean(SceneManager.class);
        sceneManager.init(primaryStage);
        LocalCacheService localCacheService = springContext.getBean(LocalCacheService.class);
        MyClient myClient = springContext.getBean(MyClient.class);
        String refreshToken = localCacheService.getRefreshToken();
        if(refreshToken != null && myClient.refreshData(refreshToken)) {
                sceneManager.showScene("/view/MainWindowPage.fxml", "TeamVox");
        }
        else{
            sceneManager.showScene("/view/SignInPage.fxml", "TeamVox - Sign in");
        }
        User user = springContext.getBean(User.class);
        primaryStage.setOnCloseRequest(event -> {
            if(user.getId() != null) {
                myClient.status(new UserStatus(user.getId(), (short) 0, null), null);
                if (myClient.getWebSession() != null && myClient.getWebSession().isConnected()) {
                    try {
                        myClient.getWebSession().disconnect();
                        log.info("WebSocket сессия закрыта штатно.");
                    } catch (Exception e) {
                        log.error("Ошибка при закрытии сокета: " + e.getMessage());
                    }
                }
            }
            Platform.exit();
            System.exit(0);
        });
    }

    @Override
    public void stop() {
        // Закрываем Spring при выходе из JavaFX
        this.springContext.close();
        Platform.exit();
    }
}