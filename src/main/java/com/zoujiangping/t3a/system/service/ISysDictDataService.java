package com.zoujiangping.t3a.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zoujiangping.t3a.system.domain.po.SysDictData;
import java.util.List;

public interface ISysDictDataService extends IService<SysDictData> {
    /**
     * 查询所有可用的字典数据（用于全量导出）
     */
    List<SysDictData> listAllEnabled();
}
