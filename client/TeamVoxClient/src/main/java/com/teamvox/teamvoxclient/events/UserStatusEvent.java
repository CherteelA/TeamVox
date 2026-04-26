package com.teamvox.teamvoxclient.events;

import com.teamvox.teamvoxclient.DTO.UserStatus;
import lombok.Getter;


public class UserStatusEvent {

    @Getter
    private final UserStatus userStatus;

    public UserStatusEvent(UserStatus userStat){
        this.userStatus = userStat;
    }

}
