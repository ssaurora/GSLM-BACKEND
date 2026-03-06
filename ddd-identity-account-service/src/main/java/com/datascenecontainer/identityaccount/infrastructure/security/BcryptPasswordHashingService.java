package com.datascenecontainer.identityaccount.infrastructure.security;

import com.datascenecontainer.identityaccount.domain.user.port.PasswordHashingService;
import com.datascenecontainer.identityaccount.domain.user.vo.PasswordHash;
import com.datascenecontainer.identityaccount.domain.user.vo.PlainPassword;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BcryptPasswordHashingService implements PasswordHashingService {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public PasswordHash hash(PlainPassword password) {
        return new PasswordHash(encoder.encode(password.value()));
    }

    @Override
    public boolean verify(PlainPassword password, PasswordHash passwordHash) {
        return encoder.matches(password.value(), passwordHash.value());
    }
}
