package com.datascenecontainer.identityaccount.domain.user.port;

import com.datascenecontainer.identityaccount.domain.user.vo.ResetCode;

public interface ResetCodeService {
    ResetCode issue();
}
