package com.datascenecontainer.identityaccount.infrastructure.persistence.mybatis;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ResetTokenMapper {
    ResetTokenPO findByToken(@Param("token") String token);
    void insert(ResetTokenPO po);
    void deleteByToken(@Param("token") String token);
}

