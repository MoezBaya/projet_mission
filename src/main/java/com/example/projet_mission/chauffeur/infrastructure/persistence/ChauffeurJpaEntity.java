package com.example.projet_mission.chauffeur.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "chauffeur")
@Getter
@Setter
@NoArgsConstructor
public class ChauffeurJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long utilisateurId;

    @Column(nullable = false, unique = true, length = 30)
    private String numeroPermis;

    @Column(nullable = false, length = 10)
    private String categoriePermis;

    @Column(nullable = false)
    private LocalDate datePermis;

    @Column(nullable = false)
    private boolean disponible;
}
