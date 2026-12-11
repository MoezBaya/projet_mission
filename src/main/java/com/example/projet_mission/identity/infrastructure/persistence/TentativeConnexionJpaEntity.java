package com.example.projet_mission.identity.infrastructure.persistence;

import com.example.projet_mission.identity.domain.model.PorteeTentative;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * Compteur d'echecs de connexion. La contrainte d'unicite (portee, cle) garantit
 * un seul compteur par compte et par adresse IP.
 */
@Entity
@Table(name = "tentative_connexion",
        uniqueConstraints = @UniqueConstraint(name = "uk_tentative_portee_cle", columnNames = {"portee", "cle"}))
@Getter
@Setter
@NoArgsConstructor
public class TentativeConnexionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "portee", nullable = false, length = 20)
    private PorteeTentative portee;

    @Column(name = "cle", nullable = false, length = 150)
    private String cle;

    @Column(name = "adresse_ip", length = 45)
    private String adresseIp;

    @Column(name = "nombre_echecs", nullable = false)
    private int nombreEchecs;

    @Column(name = "derniere_tentative_le")
    private LocalDateTime derniereTentativeLe;

    @Column(name = "verrouille_jusqua")
    private LocalDateTime verrouilleJusqua;
}
