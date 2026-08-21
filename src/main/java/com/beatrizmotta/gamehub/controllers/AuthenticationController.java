package com.beatrizmotta.gamehub.controllers;

import com.beatrizmotta.gamehub.domain.User;
import com.beatrizmotta.gamehub.domain.VerificationToken;
import com.beatrizmotta.gamehub.domain.dtos.*;
import com.beatrizmotta.gamehub.repositories.UserRepository;
import com.beatrizmotta.gamehub.repositories.VerificationTokensRepository;
import com.beatrizmotta.gamehub.services.AuthenticationService;
import com.beatrizmotta.gamehub.services.AuthorizationService;
import com.beatrizmotta.gamehub.services.EmailService;
import com.beatrizmotta.gamehub.services.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;
    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationManager authenticationManager,
                                    TokenService tokenService,
                                    UserRepository userRepository,
                                    AuthorizationService authorizationService,
                                    AuthenticationService authenticationService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
        this.authenticationService = authenticationService;
    }


    @PostMapping("/login")
    public ResponseEntity<LoginResposeDTO> login(@RequestBody LoginDTO request) {
        UsernamePasswordAuthenticationToken usernamePassword = new UsernamePasswordAuthenticationToken(request.email(), request.password());
        Authentication auth = this.authenticationManager.authenticate(usernamePassword);

        String token = tokenService.generateToken((User) auth.getPrincipal());

        return ResponseEntity.ok(new LoginResposeDTO(token));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterDTO request) {

        if (userRepository.findByEmail(request.email()).isPresent()) {
            return new ResponseEntity<>("Cannot create with this email", HttpStatus.BAD_REQUEST);
        } else {
            String encryptedPassword = new BCryptPasswordEncoder().encode(request.password());

            User user = new User(request.name(), request.email(), encryptedPassword);
            userRepository.save(user);

            VerificationToken token = authenticationService.createVerificationToken(user);
            authenticationService.sendEmailVerificationToken(user, token);

            return ResponseEntity.ok(new RegisterResponseDTO(user.getName(), user.getEmail()));

        }

    }

    @PostMapping("/verification-email")
    public ResponseEntity<?> askForVerificationEmail(@RequestBody VerifyEmailDTO request) {

        User user = userRepository.findByEmail(request.email()).orElseGet(null);

        if (user == null) {
            return new ResponseEntity<>("Error while trying to send e-mail", HttpStatus.BAD_REQUEST);
        }

        VerificationToken token = authenticationService.createVerificationToken(user);
        authenticationService.sendEmailVerificationToken(user, token);

        return ResponseEntity.ok().build();

    }

    @PostMapping("/verify/{token}")
    public ResponseEntity<?> verifyAccount(@PathVariable UUID token) {
        try {
            User user = authorizationService.validateEmail(token);
            return ResponseEntity.ok(new RegisterResponseDTO(user.getName(), user.getEmail()));
        } catch (Exception e) {
            return new ResponseEntity<>("Invalid verification token", HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/redefine-password")
    public ResponseEntity<?> askForNewPassword(@RequestBody VerifyEmailDTO request) {
        User user = userRepository.findByEmail(request.email()).orElseGet(null);

        if (user == null) {
            return new ResponseEntity<>("Error while trying to send e-mail", HttpStatus.BAD_REQUEST);
        }

        VerificationToken token = authenticationService.createRedefinePasswordToken(user);
        authenticationService.sendResetEmailToken(user, token);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/redefine-password/{token}")
    public ResponseEntity<?> redefinePassword(@RequestBody RedefinePasswordDto request, @PathVariable UUID token) {
        User user = userRepository.findByEmail(request.email()).orElseGet(null);

        if (user == null) {
            return new ResponseEntity<>("Error while trying to redefine password", HttpStatus.BAD_REQUEST);
        }

        try {
            User redefinedUser = authorizationService.redefineUserPassword(user, token, request.password());
            return new ResponseEntity<>(redefinedUser, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Invalid verification token", HttpStatus.BAD_REQUEST);
        }

    }


}
