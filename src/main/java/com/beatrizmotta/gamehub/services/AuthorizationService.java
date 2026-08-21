package com.beatrizmotta.gamehub.services;

import com.beatrizmotta.gamehub.domain.User;
import com.beatrizmotta.gamehub.domain.VerificationToken;
import com.beatrizmotta.gamehub.repositories.UserRepository;
import com.beatrizmotta.gamehub.repositories.VerificationTokensRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthorizationService implements UserDetailsService {

    private final UserRepository userRepository;
    private final VerificationTokensRepository verificationTokensRepository;
    private final AuthenticationService authenticationService;

    public AuthorizationService (UserRepository userRepository, VerificationTokensRepository verificationTokensRepository, AuthenticationService authenticationService)
    {
        this.userRepository = userRepository;
        this.verificationTokensRepository = verificationTokensRepository;
        this.authenticationService = authenticationService;
    }

    @Override
    public User loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(email));
    }

    private void verifyUser(User user, VerificationToken verificationToken) {
        verificationToken.markAsUsed();
        user.markAsVerified();
        verificationTokensRepository.save(verificationToken);
        userRepository.save(user);
    }


    public User validateEmail(UUID token) throws Exception {
        VerificationToken matchingToken = authenticationService.getMatchingValidVerificationToken(token);
        verifyUser(matchingToken.getUser(), matchingToken);
        return matchingToken.getUser();
    }

    public User redefineUserPassword(User user, UUID token, String newPassword) throws Exception {


        VerificationToken matchingToken = authenticationService.getMatchingResetPasswordToke(token);

        String encryptedPassword = new BCryptPasswordEncoder().encode(newPassword);
        user.changePassword(encryptedPassword);

        matchingToken.markAsUsed();

        userRepository.save(user);
        verificationTokensRepository.save(matchingToken);

        return user;
    }



}
