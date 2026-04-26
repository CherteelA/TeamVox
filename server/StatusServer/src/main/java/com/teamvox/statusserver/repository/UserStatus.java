package com.teamvox.statusserver.repository;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class UserStatus {
    @Id
    private UUID id;

    private short status; //  0 - offline, 1 - online, 2 - mute micro, 3 - full mute, 4 speaking

    private UUID server;

}
