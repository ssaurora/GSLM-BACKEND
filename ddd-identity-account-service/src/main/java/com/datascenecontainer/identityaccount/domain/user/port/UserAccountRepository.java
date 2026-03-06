package com.datascenecontainer.identityaccount.domain.user.port;

import com.datascenecontainer.identityaccount.domain.user.model.UserAccount;
import com.datascenecontainer.identityaccount.domain.user.vo.ActivationCode;
import com.datascenecontainer.identityaccount.domain.user.vo.EmailAddress;
import com.datascenecontainer.identityaccount.domain.user.vo.UserId;

public interface UserAccountRepository {
    UserAccount find(UserId id);
    UserAccount find(EmailAddress email);
    UserAccount findByActivationCode(ActivationCode activationCode);
    UserAccount save(UserAccount user);
}
