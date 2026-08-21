package com.beatrizmotta.gamehub.domain;

import com.beatrizmotta.gamehub.domain.enums.VerificationTokenType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="verification_tokens")
@NoArgsConstructor
public class VerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne()
    @JoinColumn(name="user_id", referencedColumnName = "id")
    @Getter
    private User user;

    @Column
    private boolean wasUsed = false;
    private LocalDateTime expiryDate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Getter
    private VerificationTokenType type;

    public VerificationToken(User user) {
        this.user = user;
        this.expiryDate = createExpiryDate(LocalDateTime.now());
        this.type = VerificationTokenType.EMAIL_VERIFICATION;
    }

    public VerificationToken(User user, VerificationTokenType type) {
        this.user = user;
        this.expiryDate = createExpiryDate(LocalDateTime.now());
        this.type = type;
    }

    private LocalDateTime createExpiryDate(LocalDateTime createdDate) {
        return createdDate.plusMinutes(10);
    }

    public String getToken() {
        return this.id.toString();
    }


    public void markAsUsed() {
        this.wasUsed = true;
    }

    public boolean isValid() {
        if (wasUsed) {
            return false;
        } else {
            if (LocalDateTime.now().isAfter(expiryDate)) {
                return false;
            } else {
                return true;
            }
        }
    }

}
