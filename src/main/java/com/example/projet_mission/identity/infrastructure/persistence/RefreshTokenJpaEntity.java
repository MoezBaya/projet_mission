package com.example.projet_mission.identity.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Jeton de rafraichissement en base. Seul le SHA-256 du jeton est stocke. */
@Entity
@Table(name = "jeton_rafraichissement", indexes = {
        @Index(name = "idx_jeton_jti", columnList = "jti", unique = true),
        @Index(name = "idx_jeton_famille", columnList = "famille_id"),
        @Index(name = "idx_jeton_utilisateur", columnList = "utilisateur_id")
})
@Getter
@Setter
@NoArgsConstructor
public class RefreshTokenJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id", nullable = false)
    private Long utilisateurId;

    @Column(name = "jti", nullable = false, unique = true, length = 36)
    private String jti;

    @Column(name = "hash_jeton", nullable = false, length = 64)
    private String hashJeton;

    @Column(name = "famille_id", nullable = false, length = 36)
    private String familleId;

    @Column(name = "expire_le", nullable = false)
    private LocalDateTime expireLe;

    @Column(name = "revoque_le")
    private LocalDateTime revoqueLe;

    @Column(name = "remplace_par_jti", length = 36)
    private String remplaceParJti;

    @Column(name = "utilise", nullable = false)
    private boolean utilise;
}
