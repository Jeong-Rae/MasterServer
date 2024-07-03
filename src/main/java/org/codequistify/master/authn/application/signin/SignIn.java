package org.codequistify.master.authn.application.signin;

import lombok.RequiredArgsConstructor;
import org.codequistify.master.authn.application.PlayerAuthenticationResult;
import org.codequistify.master.authn.application.port.in.SignInUseCase;
import org.codequistify.master.authn.application.port.out.PlayerAuthenticationRepository;
import org.codequistify.master.authn.domain.PasswordEncoder;
import org.codequistify.master.authn.domain.PlayerAuthentication;
import org.codequistify.master.global.exception.ErrorCode;
import org.codequistify.master.global.exception.domain.BusinessException;
import org.codequistify.master.player.application.port.out.PlayerRepository;
import org.codequistify.master.player.domain.Player;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SignIn implements SignInUseCase {
    private final PlayerAuthenticationRepository authenticationRepository;
    private final PasswordEncoder passwordEncoder;
    private final PlayerRepository playerRepository;

    @Override
    @Transactional(readOnly = true)
    public SignInResult execute(String username, String password) {
        PlayerAuthenticationResult account = authenticationRepository
                .findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTHENTICATION_NOT_FOUND, HttpStatus.NOT_FOUND));

        PlayerAuthentication authentication = account.authentication();
        boolean matchesLocalCredential = authentication.matchesLocal(username, password, passwordEncoder);
        if (!matchesLocalCredential) {
            throw new BusinessException(ErrorCode.INVALID_EMAIL_OR_PASSWORD, HttpStatus.BAD_REQUEST);
        }

        Player player = playerRepository
                .findById(authentication.playerId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PLAYER_NOT_FOUND, HttpStatus.NOT_FOUND));

        return new SignInResult(player.id(), player.name(), account.username(), player.experience(), account.roles());
    }
}
