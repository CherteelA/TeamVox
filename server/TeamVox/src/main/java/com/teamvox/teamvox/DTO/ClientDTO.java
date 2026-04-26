package com.teamvox.teamvox.DTO;

import com.teamvox.teamvox.repository.Client;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ClientDTO {
    private UUID id;

    private String name;

    private String email;

    private String avatar;

    private short status;

    private UUID server;

    private String token = null;

    public static ClientDTO createUserDTO(Client client){
        return new ClientDTO(client.getId(), client.getName(), client.getEmail(), client.getAvatar(), (short)0, null, null);
    }

}
