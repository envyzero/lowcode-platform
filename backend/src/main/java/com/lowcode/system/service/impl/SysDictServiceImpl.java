package com.lowcode.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lowcode.common.exception.BizException;
import com.lowcode.system.entity.SysDictData;
import com.lowcode.system.entity.SysDictType;
import com.lowcode.system.mapper.SysDictDataMapper;
import com.lowcode.system.mapper.SysDictTypeMapper;
import com.lowcode.system.service.SysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SysDictServiceImpl extends ServiceImpl<SysDictTypeMapper, SysDictType> implements SysDictService {

    @Autowired
    private SysDictDataMapper sysDictDataMapper;

    @Override
    public void saveDictType(SysDictType dictType) {
        Long count = this.count(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getDictType, dictType.getDictType())
                .ne(dictType.getId() != null, SysDictType::getId, dictType.getId()));
        if (count > 0) {
            throw new BizException("字典类型已存在");
        }
        if (dictType.getId() == null) {
            this.save(dictType);
        } else {
            this.updateById(dictType);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictType(Long id) {
        SysDictType type = this.getById(id);
        if (type == null) {
            return;
        }
        sysDictDataMapper.delete(new LambdaQueryWrapper<SysDictData>().eq(SysDictData::getDictType, type.getDictType()));
        this.removeById(id);
    }

    @Override
    public List<SysDictData> listDataByType(String dictType) {
        return sysDictDataMapper.selectList(new LambdaQueryWrapper<SysDictData>()
                .eq(SysDictData::getDictType, dictType)
                .eq(SysDictData::getStatus, 1)
                .orderByAsc(SysDictData::getSort));
    }

    @Override
    public void saveDictData(SysDictData data) {
        if (!StringUtils.hasText(data.getDictType())) {
            throw new BizException("字典类型不能为空");
        }
        if (data.getId() == null) {
            sysDictDataMapper.insert(data);
        } else {
            sysDictDataMapper.updateById(data);
        }
    }

    @Override
    public void deleteDictData(Long id) {
        sysDictDataMapper.deleteById(id);
    }

    @Override
    public Map<String, List<SysDictData>> listAllDicts() {
        List<SysDictData> all = sysDictDataMapper.selectList(new LambdaQueryWrapper<SysDictData>()
                .eq(SysDictData::getStatus, 1)
                .orderByAsc(SysDictData::getSort));
        return all.stream().collect(Collectors.groupingBy(SysDictData::getDictType));
    }
}