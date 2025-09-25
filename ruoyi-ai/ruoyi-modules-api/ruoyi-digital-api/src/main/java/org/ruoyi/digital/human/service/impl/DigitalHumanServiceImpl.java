package org.ruoyi.digital.human.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.digital.human.domain.DigitalHuman;
import org.ruoyi.digital.human.domain.bo.DigitalHumanBo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanVo;
import org.ruoyi.digital.human.mapper.DigitalHumanMapper;
import org.ruoyi.digital.human.service.IDigitalHumanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 数字人信息Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-24
 */
@RequiredArgsConstructor
@Service
public class DigitalHumanServiceImpl implements IDigitalHumanService {
    @Autowired
    private DigitalHumanMapper baseMapper;
    @Override
    public DigitalHumanVo queryById(Long id) {
        return null;
    }

    @Override
    public TableDataInfo<DigitalHumanVo> queryPageList(DigitalHumanBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<DigitalHuman> lqw = buildQueryWrapper(bo);
        Page<DigitalHumanVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    private LambdaQueryWrapper<DigitalHuman> buildQueryWrapper(DigitalHumanBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<DigitalHuman> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), DigitalHuman::getName, bo.getName());
        return lqw;
    }

    @Override
    public List<DigitalHumanVo> queryList(DigitalHumanBo bo) {
        return List.of();
    }

    @Override
    public List<DigitalHumanVo> queryRecentList(Long userId, Integer limit) {
        return List.of();
    }

    @Override
    public TableDataInfo<DigitalHumanVo> queryMarketList(DigitalHumanBo bo, PageQuery pageQuery) {
        return null;
    }

    @Override
    public Boolean insertByBo(DigitalHumanBo bo) {
        return null;
    }

    @Override
    public Boolean updateByBo(DigitalHumanBo bo) {
        return null;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return null;
    }

    @Override
    public String exportDigitalHuman(Long id) {
        return "";
    }

    @Override
    public Boolean cloneDigitalHuman(Long id, String name) {
        return null;
    }
}
