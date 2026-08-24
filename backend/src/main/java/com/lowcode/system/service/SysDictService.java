package com.lowcode.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lowcode.system.entity.SysDictData;
import com.lowcode.system.entity.SysDictType;

import java.util.List;
import java.util.Map;

public interface SysDictService extends IService<SysDictType> {

    /** 新增/修改字典类型（dict_type 唯一校验） */
    void saveDictType(SysDictType dictType);

    /** 删除字典类型（级联删除其数据项） */
    void deleteDictType(Long id);

    /** 按字典类型查数据项列表 */
    List<SysDictData> listDataByType(String dictType);

    /** 保存字典数据项 */
    void saveDictData(SysDictData data);

    /** 删除字典数据项 */
    void deleteDictData(Long id);

    /** 批量查字典（key=dictType）供前端下拉渲染 */
    Map<String, List<SysDictData>> listAllDicts();
}