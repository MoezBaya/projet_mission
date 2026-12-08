package com.example.projet_mission.personnel.repository;


import com.example.projet_mission.personnel.entity.Personnel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonnelRepository extends JpaRepository<Personnel, Long> {


    Optional<Personnel> findByCin(String cin);
    Optional<Personnel> findByEmail(String email);


    boolean existsByCin(String cin);
    boolean existsByEmail(String email);

    @Query("SELECT p FROM Personnel p WHERE TYPE(p) = :type")
    List<Personnel> findByType(@Param("type") Class<? extends Personnel> type);

    List<Personnel> findByNomContainingIgnoreCase(String nom);
    List<Personnel> findByPrenomContainingIgnoreCase(String prenom);
    List<Personnel> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(
            String nom, String prenom);
}
