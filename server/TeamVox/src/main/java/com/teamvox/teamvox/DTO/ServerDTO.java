package com.teamvox.teamvox.DTO;

import com.teamvox.teamvox.repository.Server;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ServerDTO {
    private UUID id;

    private String avatar;

    private String name;

    private UUID creator;

    private Integer allUsers;

    private LocalDateTime createdAt;

    private int online;

    public static ServerDTO createServerDTO(Server server, int onlineOnServer){
        return new ServerDTO(server.getId(), server.getAvatar(), server.getName(), server.getClient().getId(), server.getCountUsers(), server.getCreatedAt(), onlineOnServer);
    }

}
