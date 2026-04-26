package com.teamvox.teamvoxclient.service;

import com.teamvox.teamvoxclient.Entity.User;
import com.teamvox.teamvoxclient.controller.MainWindowController;
import javafx.scene.Scene;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import org.springframework.stereotype.Service;

@Service
public class HotkeyManager {

    private final User user;

    private final MainWindowController mainWindowController;

    public HotkeyManager(User user, MainWindowController mainWindowController) {
        this.user = user;
        this.mainWindowController = mainWindowController;
    }

    public void addHotkeys(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {

            if (event.getTarget() instanceof TextInputControl) {
                return;
            }
            String pressedKeyName = event.getCode().getName();
            if (pressedKeyName.equals(user.getMicroHotkey())) {
                mainWindowController.handleMicroClick();
                event.consume();
            }
            else if(pressedKeyName.equals(user.getHeadphoneHotkey())){
                mainWindowController.handleHeadphoneClick();
                event.consume();
            }

        });
    }
}
