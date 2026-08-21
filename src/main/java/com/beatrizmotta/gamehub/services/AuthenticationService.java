package com.beatrizmotta.gamehub.services;

import com.beatrizmotta.gamehub.domain.User;
import com.beatrizmotta.gamehub.domain.VerificationToken;
import com.beatrizmotta.gamehub.domain.enums.VerificationTokenType;
import com.beatrizmotta.gamehub.repositories.VerificationTokensRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthenticationService {

    private final VerificationTokensRepository verificationTokensRepository;
    private final EmailService emailService;

    public AuthenticationService(VerificationTokensRepository verificationTokensRepository, EmailService emailService) {
        this.verificationTokensRepository = verificationTokensRepository;
        this.emailService = emailService;
    }

    public VerificationToken createVerificationToken(User user) {
        VerificationToken verificationToken = new VerificationToken(user);
        verificationTokensRepository.save(verificationToken);

        return verificationToken;
    }

    public VerificationToken createRedefinePasswordToken(User user) {
        VerificationToken verificationToken = new VerificationToken(user, VerificationTokenType.PASSWORD_RESET);
        verificationTokensRepository.save(verificationToken);

        return verificationToken;
    }

    public void sendEmailVerificationToken(User user, VerificationToken verificationToken) {
        emailService.sendVerificationEmail(user.getEmail(), verificationToken.getToken());
    }

    public void sendResetEmailToken(User user, VerificationToken verificationToken) {
        emailService.sendResetPasswordEmail(user.getEmail(), verificationToken.getToken());
    }

    private void deleteVerificationToken(VerificationToken verificationToken) {
        verificationTokensRepository.delete(verificationToken);
    }


    public VerificationToken getMatchingValidVerificationToken(UUID tokenId) throws IllegalArgumentException {
        return this.getMatchingValidToken(tokenId, VerificationTokenType.EMAIL_VERIFICATION);
    }

    public VerificationToken getMatchingResetPasswordToke(UUID tokenId) throws IllegalArgumentException {
        return this.getMatchingValidToken(tokenId, VerificationTokenType.PASSWORD_RESET);
    }



    private VerificationToken getMatchingValidToken(UUID token, VerificationTokenType type) throws IllegalArgumentException {
        VerificationToken verificationToken = verificationTokensRepository.findById(token).orElseThrow(() -> new IllegalArgumentException("No token available"));

        boolean isTokenStillValid = verificationToken.isValid() && verificationToken.getType().equals(type);

        if (!isTokenStillValid) {
            deleteVerificationToken(verificationToken);
            throw new IllegalArgumentException("Invalid token");
        } else {
            return verificationToken;
        }
    }

}
