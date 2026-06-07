package com.zoujiangping.t3a.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zoujiangping.t3a.auth.domain.SysLoginLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ISysLoginLogMapper extends BaseMapper<SysLoginLog> {
}
