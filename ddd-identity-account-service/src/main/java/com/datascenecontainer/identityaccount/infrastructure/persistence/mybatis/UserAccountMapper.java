package com.datascenecontainer.identityaccount.infrastructure.persistence.mybatis;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserAccountMapper {
    UserAccountPO findById(@Param("userId") String userId);
    UserAccountPO findByEmail(@Param("email") String email);
    UserAccountPO findByActivationCode(@Param("activationCode") String activationCode);
    void insert(UserAccountPO po);
    void update(UserAccountPO po);
}
