package com.example.projet_mission.personnel.domain.port;

import com.example.projet_mission.personnel.domain.model.Personnel;
import java.util.List;
import java.util.Optional;

public interface PersonnelRepository {
    Personnel save(Personnel personnel);
    Optional<Personnel> findById(Long id);
    List<Personnel> findAll();
    void delete(Personnel personnel);
    boolean existsByCin(Integer cin);
    boolean existsByEmail(String email);
}
