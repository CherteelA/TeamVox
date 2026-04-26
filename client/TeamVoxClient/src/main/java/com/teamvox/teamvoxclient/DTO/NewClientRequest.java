package com.teamvox.teamvoxclient.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewClientRequest {

    private String name;
    private String email;
    private String password;
    private String avatar = null;


    public NewClientRequest(String name, String email, String password){
        this.name = name;
        this.email = email;
        this.password = password;
    }

}
