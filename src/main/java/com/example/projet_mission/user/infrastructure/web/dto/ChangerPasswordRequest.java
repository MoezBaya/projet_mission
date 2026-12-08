package com.example.projet_mission.user.infrastructure.web.dto;


import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChangerPasswordRequest {

    private String ancienPassword;
    private String nouveauPassword;
    private String confirmationPassword;
}

