package org.example.aispringboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.aispringboot.entity.AdminAuditLog;

@Mapper
public interface AdminAuditLogMapper extends BaseMapper<AdminAuditLog> {
}
