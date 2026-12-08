package com.example.projet_mission.user.infrastructure.persistence;

import com.example.projet_mission.user.domain.model.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "utilisateur")
@Inheritance(strategy = InheritanceType.JOINED)  // ✅ JOINED أنظف من SINGLE_TABLE
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING)
@Getter @Setter @NoArgsConstructor
public abstract class UtilisateurJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private Integer cin;
    private String email;
    private String telephone;
    private String motDePasse;

    @Transient
    public abstract Role getRole();
}
