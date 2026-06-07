package com.zoujiangping.t3a.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zoujiangping.t3a.system.domain.po.SysDictData;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ISysDictDataMapper extends BaseMapper<SysDictData> {
    // 这里不需要写方法，BaseMapper 已经提供了 selectList 等
}
