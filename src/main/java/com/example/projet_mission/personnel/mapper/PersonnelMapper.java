package com.example.projet_mission.personnel.mapper;

import com.example.projet_mission.personnel.dto.PersonnelResponse;
import com.example.projet_mission.personnel.entity.Personnel;
import org.springframework.stereotype.Component;

@Component
public class PersonnelMapper {

    public PersonnelResponse toResponse(Personnel p) {
        return new PersonnelResponse(
                p.getId(),
                p.getNom(),
                p.getPrenom(),
                p.getCin(),
                p.getEmail(),
                p.getTelephone(),
                p.getRole().name()
        );
    }
}
