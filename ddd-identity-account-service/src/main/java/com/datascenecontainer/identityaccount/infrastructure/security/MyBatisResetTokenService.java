package com.datascenecontainer.identityaccount.infrastructure.security;

import com.datascenecontainer.identityaccount.domain.user.port.ResetTokenService;
import com.datascenecontainer.identityaccount.domain.user.vo.ResetToken;
import com.datascenecontainer.identityaccount.domain.user.vo.UserId;
import com.datascenecontainer.identityaccount.infrastructure.persistence.mybatis.ResetTokenMapper;
import com.datascenecontainer.identityaccount.infrastructure.persistence.mybatis.ResetTokenPO;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Component
@Primary
public class MyBatisResetTokenService implements ResetTokenService {
    private static final int EXPIRES_MINUTES = 15;

    private final ResetTokenMapper mapper;

    public MyBatisResetTokenService(ResetTokenMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public ResetToken issue(UserId userId) {
        String token = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        ResetTokenPO po = new ResetTokenPO();
        po.setToken(token);
        po.setUserId(userId.value());
        po.setIssuedAt(now);
        po.setExpiresAt(now.plusMinutes(EXPIRES_MINUTES));

        mapper.insert(po);
        return new ResetToken(token);
    }

    @Override
    public UserId verify(ResetToken token) {
        if (token == null) return null;
        String value = token.value();
        ResetTokenPO po = mapper.findByToken(value);
        if (po == null) return null;

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (po.getExpiresAt() != null && po.getExpiresAt().isBefore(now)) {
            mapper.deleteByToken(value);
            return null;
        }

        mapper.deleteByToken(value);
        return new UserId(po.getUserId());
    }
}
