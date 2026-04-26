package com.teamvox.teamvoxclient.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserVoiceDTO {

    UUID userId;

    UUID serverId;

    private String secretKey;

    private int udpPort;

}
