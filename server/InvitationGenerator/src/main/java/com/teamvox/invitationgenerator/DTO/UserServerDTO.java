package com.teamvox.invitationgenerator.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class UserServerDTO {
    private UUID userId;
    private UUID serverId;
}
