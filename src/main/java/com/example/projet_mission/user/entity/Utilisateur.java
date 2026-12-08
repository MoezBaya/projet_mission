package com.example.projet_mission.user.entity;

import com.example.projet_mission.user.enums.Role;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE )
@DiscriminatorColumn(name = "role" , discriminatorType = DiscriminatorType.STRING)
public abstract class Utilisateur {

    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private Integer cin;
    private String email;
    private String telephone;
    private String motDePasse = "0000" ;

    @Transient
    public abstract Role getRole() ;


}
