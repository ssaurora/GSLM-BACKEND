package com.datascenecontainer.identityaccount.application.impl;

import com.datascenecontainer.identityaccount.application.LoginService;
import com.datascenecontainer.identityaccount.domain.common.NotFoundException;
import com.datascenecontainer.identityaccount.domain.user.model.UserAccount;
import com.datascenecontainer.identityaccount.domain.user.port.PasswordHashingService;
import com.datascenecontainer.identityaccount.domain.user.port.SessionTokenService;
import com.datascenecontainer.identityaccount.domain.user.port.UserAccountRepository;
import com.datascenecontainer.identityaccount.domain.user.vo.EmailAddress;
import com.datascenecontainer.identityaccount.domain.user.vo.PlainPassword;
import org.springframework.stereotype.Service;

@Service
public class LoginServiceImpl implements LoginService {
    private final UserAccountRepository userRepository;
    private final PasswordHashingService passwordHashingService;
    private final SessionTokenService sessionTokenService;

    public LoginServiceImpl(
            UserAccountRepository userRepository,
            PasswordHashingService passwordHashingService,
            SessionTokenService sessionTokenService
    ) {
        this.userRepository = userRepository;
        this.passwordHashingService = passwordHashingService;
        this.sessionTokenService = sessionTokenService;
    }

    @Override
    public String login(String email, String password) {
        EmailAddress emailAddress = new EmailAddress(email);
        UserAccount user = userRepository.find(emailAddress);
        if (user == null) {
            throw new NotFoundException("账号不存在");
        }
        user.ensureActive();
        PlainPassword plainPassword = new PlainPassword(password);
        user.verifyPassword(plainPassword, passwordHashingService);
        return sessionTokenService.issue(user.id());
    }
}
