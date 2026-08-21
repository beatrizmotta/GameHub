package com.beatrizmotta.gamehub.repositories;

import com.beatrizmotta.gamehub.domain.VerificationToken;
import org.antlr.v4.runtime.misc.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface VerificationTokensRepository extends JpaRepository<VerificationToken, UUID> {
    Optional<VerificationToken> findById(@NotNull UUID id);
}
