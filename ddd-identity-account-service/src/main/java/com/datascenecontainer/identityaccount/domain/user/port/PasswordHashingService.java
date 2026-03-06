package com.datascenecontainer.identityaccount.domain.user.port;

import com.datascenecontainer.identityaccount.domain.user.vo.PasswordHash;
import com.datascenecontainer.identityaccount.domain.user.vo.PlainPassword;

public interface PasswordHashingService {
    PasswordHash hash(PlainPassword password);
    boolean verify(PlainPassword password, PasswordHash passwordHash);
}
