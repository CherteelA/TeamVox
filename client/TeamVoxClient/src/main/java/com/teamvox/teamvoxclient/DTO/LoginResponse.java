package com.teamvox.teamvoxclient.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {

    private String email;
    private UUID id;
    private String token;
    private String Password = null;
    private String username;
    private String avatar;

    public LoginResponse(String email, UUID id, String token, String username, String avatar){
        this.email = email;
        this.id = id;
        this.token = token;
        this.username = username;
        this.avatar = avatar;
    }

}
