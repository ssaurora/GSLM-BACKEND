package com.datascenecontainer.identityaccount.domain.user.port;

import com.datascenecontainer.identityaccount.domain.user.vo.UserId;

public interface SessionTokenService {
    String issue(UserId userId);
    UserId verify(String token);
}
