package com.teamvox.teamvoxclient.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@AllArgsConstructor
@NoArgsConstructor
@Data
public class User {

    private UUID id;

    private String username;

    private String email;

    private String avatar;

    private boolean microIsActive = true;

    private boolean headphoneIsActive = true;

    private String microHotkey = "";

    private String headphoneHotkey = "";

    private String selectedMicrophone = "";

    private String selectedHeadphone = "";

    private boolean active = false;

    private short status;

    public void setUser(UUID id, String username, String email, String avatar, short status) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.avatar = avatar;
        this.status = status;
    }

    public void freeData() {
        id = null;
        username = null;
        email = null;
        avatar = null;
        microIsActive = true;
        headphoneIsActive = true;
        microHotkey = "";
        headphoneHotkey = "";
        selectedMicrophone = "";
        selectedHeadphone = "";
        active = false;
        status = 0;
        //todo clear cache
    }


}
