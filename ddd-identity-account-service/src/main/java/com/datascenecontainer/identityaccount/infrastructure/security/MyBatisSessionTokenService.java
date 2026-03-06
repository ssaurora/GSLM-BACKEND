package com.datascenecontainer.identityaccount.infrastructure.security;

import com.datascenecontainer.identityaccount.domain.user.port.SessionTokenService;
import com.datascenecontainer.identityaccount.domain.user.vo.UserId;
import com.datascenecontainer.identityaccount.infrastructure.persistence.mybatis.SessionTokenMapper;
import com.datascenecontainer.identityaccount.infrastructure.persistence.mybatis.SessionTokenPO;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Component
@Primary
public class MyBatisSessionTokenService implements SessionTokenService {
    private static final int EXPIRES_DAYS = 7;

    private final SessionTokenMapper mapper;

    public MyBatisSessionTokenService(SessionTokenMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public String issue(UserId userId) {
        String token = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        SessionTokenPO po = new SessionTokenPO();
        po.setToken(token);
        po.setUserId(userId.value());
        po.setIssuedAt(now);
        po.setExpiresAt(now.plusDays(EXPIRES_DAYS));

        mapper.insert(po);
        return token;
    }

    @Override
    public UserId verify(String token) {
        if (token == null || token.trim().isEmpty()) return null;
        String normalized = token.trim();
        SessionTokenPO po = mapper.findByToken(normalized);
        if (po == null) return null;

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (po.getExpiresAt() != null && po.getExpiresAt().isBefore(now)) {
            mapper.deleteByToken(normalized);
            return null;
        }
        return new UserId(po.getUserId());
    }
}
