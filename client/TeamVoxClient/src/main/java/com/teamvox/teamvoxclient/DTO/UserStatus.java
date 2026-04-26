package com.teamvox.teamvoxclient.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserStatus {
    private UUID id;

    private short status; //  0 - offline, 1 - online, 2 - mute micro, 3 - full mute, 4 speaking

    private UUID server;

}