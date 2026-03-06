package com.datascenecontainer.identityaccount.application.impl;

import com.datascenecontainer.identityaccount.application.RegistrationResult;
import com.datascenecontainer.identityaccount.application.RegistrationService;
import com.datascenecontainer.identityaccount.domain.common.ValidationException;
import com.datascenecontainer.identityaccount.domain.user.model.UserAccount;
import com.datascenecontainer.identityaccount.domain.user.port.PasswordHashingService;
import com.datascenecontainer.identityaccount.domain.user.port.UserAccountRepository;
import com.datascenecontainer.identityaccount.domain.user.vo.*;
import org.springframework.stereotype.Service;

@Service
public class RegistrationServiceImpl implements RegistrationService {
    private final UserAccountRepository userRepository;
    private final PasswordHashingService passwordHashingService;

    public RegistrationServiceImpl(
            UserAccountRepository userRepository,
            PasswordHashingService passwordHashingService
    ) {
        this.userRepository = userRepository;
        this.passwordHashingService = passwordHashingService;
    }

    @Override
    public RegistrationResult register(String email, String password) {
        EmailAddress emailAddress = new EmailAddress(email);
        PlainPassword plainPassword = new PlainPassword(password);

        UserAccount existing = userRepository.find(emailAddress);
        if (existing != null) {
            throw new ValidationException("邮箱已注册");
        }

        UserId userId = UserId.newOne();
        ActivationCode activationCode = ActivationCode.newOne();
        PasswordHash hash = passwordHashingService.hash(plainPassword);
        UserAccount user = new UserAccount(userId, emailAddress, hash, activationCode);
        userRepository.save(user);
        RegistrationResult result = new RegistrationResult();
        result.userId = userId.value();
        result.activationCode = activationCode.value();
        return result;
    }
}
