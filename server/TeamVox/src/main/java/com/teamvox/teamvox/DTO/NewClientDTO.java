package com.teamvox.teamvox.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class NewClientDTO {

    private String name;
    private String email;
    private String password;
    private String avatar;
}
