package com.teamvox.teamvoxclient.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserDTO {
    private UUID id;

    private String name;

    private String email;

    private String avatar;

    private short status;

    private UUID server;

    private String token = null;
}
