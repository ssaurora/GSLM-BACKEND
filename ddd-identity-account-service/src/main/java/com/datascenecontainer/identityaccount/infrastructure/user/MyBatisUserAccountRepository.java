package com.datascenecontainer.identityaccount.infrastructure.user;

import com.datascenecontainer.identityaccount.domain.user.model.AccountStatus;
import com.datascenecontainer.identityaccount.domain.user.model.UserAccount;
import com.datascenecontainer.identityaccount.domain.user.port.UserAccountRepository;
import com.datascenecontainer.identityaccount.domain.user.vo.*;
import com.datascenecontainer.identityaccount.infrastructure.persistence.mybatis.UserAccountMapper;
import com.datascenecontainer.identityaccount.infrastructure.persistence.mybatis.UserAccountPO;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.time.ZoneOffset;

@Repository
@Primary
public class MyBatisUserAccountRepository implements UserAccountRepository {
    private final UserAccountMapper mapper;

    public MyBatisUserAccountRepository(UserAccountMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public UserAccount find(UserId id) {
        if (id == null) return null;
        UserAccountPO po = mapper.findById(id.value());
        return toDomain(po);
    }

    @Override
    public UserAccount find(EmailAddress email) {
        if (email == null) return null;
        UserAccountPO po = mapper.findByEmail(email.value());
        return toDomain(po);
    }

    @Override
    public UserAccount findByActivationCode(ActivationCode activationCode) {
        if (activationCode == null) return null;
        UserAccountPO po = mapper.findByActivationCode(activationCode.value());
        return toDomain(po);
    }

    @Override
    public UserAccount save(UserAccount user) {
        if (user == null) return null;
        UserAccountPO po = toPO(user);
        UserAccountPO existing = mapper.findById(user.id().value());
        if (existing == null) {
            mapper.insert(po);
        } else {
            mapper.update(po);
        }
        return user;
    }

    private UserAccount toDomain(UserAccountPO po) {
        if (po == null) return null;
        
        UserId userId = new UserId(po.getUserId());
        EmailAddress email = new EmailAddress(po.getEmail());
        PasswordHash hash = new PasswordHash(po.getPasswordHash());
        ActivationCode activationCode = po.getActivationCode() != null ? new ActivationCode(po.getActivationCode()) : null;

        return UserAccount.reconstitute(
                userId, 
                email, 
                hash, 
                AccountStatus.valueOf(po.getStatus()),
                activationCode,
                po.getResetCode() != null ? new ResetCode(po.getResetCode()) : null,
                po.getResetCodeExpiresAt() != null ? po.getResetCodeExpiresAt().toInstant(ZoneOffset.UTC) : null
        );
    }

    private UserAccountPO toPO(UserAccount user) {
        UserAccountPO po = new UserAccountPO();
        po.setUserId(user.id().value());
        po.setEmail(user.email().value());
        po.setPasswordHash(user.passwordHash().value());
        po.setStatus(user.status().name());
        if (user.activationCode() != null) {
            po.setActivationCode(user.activationCode().value());
        }
        if (user.resetCode() != null) {
            po.setResetCode(user.resetCode().value());
        }
        if (user.resetCodeExpiresAt() != null) {
            po.setResetCodeExpiresAt(java.time.LocalDateTime.ofInstant(user.resetCodeExpiresAt(), ZoneOffset.UTC));
        }
        return po;
    }
}
