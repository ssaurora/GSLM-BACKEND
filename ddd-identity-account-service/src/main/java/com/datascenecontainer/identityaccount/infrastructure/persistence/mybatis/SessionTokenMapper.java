package com.datascenecontainer.identityaccount.infrastructure.persistence.mybatis;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SessionTokenMapper {
    SessionTokenPO findByToken(@Param("token") String token);
    void insert(SessionTokenPO po);
    void deleteByToken(@Param("token") String token);
}

