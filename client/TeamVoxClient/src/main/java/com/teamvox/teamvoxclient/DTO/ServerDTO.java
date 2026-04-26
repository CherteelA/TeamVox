package com.teamvox.teamvoxclient.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServerDTO {

    private UUID id;

    private String avatar;

    private String name;

    private UUID creator;

    private Integer allUsers;

    private LocalDateTime createdAt;

    private Integer online;

}
