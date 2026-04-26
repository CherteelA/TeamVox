package com.teamvox.teamvox.DTO;

import lombok.Data;
import lombok.ToString;

import java.util.UUID;


@Data
public class LoginResponse {
    private String email;
    private UUID id;
    private String token;
    private String password = null;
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
