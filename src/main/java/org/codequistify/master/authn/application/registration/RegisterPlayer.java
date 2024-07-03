package org.codequistify.master.authn.application.registration;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.application.PlayerAuthenticationResult;
import org.codequistify.master.authn.application.port.in.RegisterPlayerUseCase;
import org.codequistify.master.authn.application.port.out.PlayerAuthenticationRepository;
import org.codequistify.master.authn.domain.Password;
import org.codequistify.master.authn.domain.PasswordEncoder;
import org.codequistify.master.authn.domain.PlayerAuthentication;
import org.codequistify.master.domain.authentication.domain.EmailVerification;
import org.codequistify.master.domain.authentication.domain.EmailVerificationType;
import org.codequistify.master.domain.authentication.service.EmailVerificationService;
import org.codequistify.master.global.aspect.LogMonitoring;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.player.application.port.out.PlayerRepository;
import org.codequistify.master.player.domain.Player;
import org.codequistify.master.player.domain.ProfanityFilter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterPlayer implements RegisterPlayerUseCase {
    private final EmailVerificationService emailVerificationService;
    private final PlayerAuthenticationRepository authenticationRepository;
    private final PlayerRepository playerRepository;
    private final ProfanityFilter profanityFilter;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    @LogMonitoring
    public RegisterPlayerResult execute(String name, String email, String password) {
        // 이메일 인증 정보를 확인
        EmailVerification emailVerification =
                emailVerificationService.verifyEmailAndRetrieve(email, EmailVerificationType.REGISTRATION);

        authenticationRepository.findByUsername(email).ifPresent(result -> {
            if (result.authentication().hasOAuthCredential()) {
                throw new BusinessException(
                        ErrorCode.EMAIL_ALREADY_EXISTS_OTHER_AUTH,
                        HttpStatus.BAD_REQUEST,
                        result.authentication().oauthCredential().provider().name());
            }
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS, HttpStatus.BAD_REQUEST);
        });

        Password registrationPassword;
        try {
            registrationPassword = new Password(password);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.PASSWORD_POLICY_VIOLATION, HttpStatus.BAD_REQUEST);
        }

        Player player;
        try {
            player = Player.register(name, email, profanityFilter);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.PROFANITY_IN_NAME, HttpStatus.BAD_REQUEST);
        }
        if (playerRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException(ErrorCode.DUPLICATE_NAME, HttpStatus.BAD_REQUEST);
        }

        PlayerAuthentication authentication =
                PlayerAuthentication.registerLocal(player.id(), email, registrationPassword, passwordEncoder);

        playerRepository.save(player);
        authenticationRepository.register(authentication, email);
        PlayerAuthenticationResult result =
                authenticationRepository.findById(player.id()).orElseThrow();

        // 인증메일 사용처리
        emailVerificationService.markEmailVerificationAsUsed(emailVerification);

        return new RegisterPlayerResult(
                player.id(), player.name(), result.username(), player.experience(), result.roles());
    }
}
