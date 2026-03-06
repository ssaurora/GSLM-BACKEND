package com.datascenecontainer.identityaccount.domain.user.port;

import com.datascenecontainer.identityaccount.domain.user.vo.ResetToken;
import com.datascenecontainer.identityaccount.domain.user.vo.UserId;

public interface ResetTokenService {
    ResetToken issue(UserId userId);
    UserId verify(ResetToken token);
}
