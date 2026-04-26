package com.teamvox.teamvox.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChangeNameDTO {
    private String newName;
    private UUID id;
    private String newAvatar;
}
