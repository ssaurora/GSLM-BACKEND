package com.datascenecontainer.identityaccount.infrastructure.security;

import com.datascenecontainer.identityaccount.domain.user.port.ResetCodeService;
import com.datascenecontainer.identityaccount.domain.user.vo.ResetCode;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class SecureRandomResetCodeService implements ResetCodeService {
    private final SecureRandom random = new SecureRandom();

    @Override
    public ResetCode issue() {
        int v = 100000 + random.nextInt(900000);
        return new ResetCode(String.valueOf(v));
    }
}
