package com.datascenecontainer.identityaccount.application.impl;

import com.datascenecontainer.identityaccount.application.ActivationService;
import com.datascenecontainer.identityaccount.domain.common.NotFoundException;
import com.datascenecontainer.identityaccount.domain.user.model.UserAccount;
import com.datascenecontainer.identityaccount.domain.user.port.UserAccountRepository;
import com.datascenecontainer.identityaccount.domain.user.vo.ActivationCode;
import org.springframework.stereotype.Service;

@Service
public class ActivationServiceImpl implements ActivationService {
    private final UserAccountRepository userRepository;

    public ActivationServiceImpl(UserAccountRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void activate(String activationCode) {
        ActivationCode code = new ActivationCode(activationCode);
        UserAccount user = userRepository.findByActivationCode(code);
        if (user == null) {
            throw new NotFoundException("账号不存在或激活码无效");
        }
        user.activate(code);
        userRepository.save(user);
    }
}
