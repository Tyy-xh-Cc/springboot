package com.zoujiangping.t3a.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zoujiangping.t3a.system.domain.po.SysOperLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ISysOperLogMapper extends BaseMapper<SysOperLog> {
}
