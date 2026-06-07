package com.zoujiangping.t3a.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zoujiangping.t3a.system.domain.po.SysDictData;
import com.zoujiangping.t3a.system.mapper.ISysDictDataMapper;
import com.zoujiangping.t3a.system.service.ISysDictDataService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SysDictDataServiceImpl extends ServiceImpl<ISysDictDataMapper, SysDictData> implements ISysDictDataService {

    @Override
    public List<SysDictData> listAllEnabled() {
        LambdaQueryWrapper<SysDictData> wrapper = new LambdaQueryWrapper<>();
        // 条件：未删除、已启用
        wrapper.eq(SysDictData::getIsDeleted, 0)
               .eq(SysDictData::getIsEnabled, 1)
                // 排序
               .orderByAsc(SysDictData::getDictType, SysDictData::getDictSort);
        return this.list(wrapper);
    }
}
