package org.example.aispringboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.aispringboot.entity.RevokedToken;

@Mapper
public interface RevokedTokenMapper extends BaseMapper<RevokedToken> {
}
