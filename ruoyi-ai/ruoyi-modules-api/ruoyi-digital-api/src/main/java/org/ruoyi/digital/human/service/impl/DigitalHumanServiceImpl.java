package org.ruoyi.digital.human.service.impl;

import lombok.RequiredArgsConstructor;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.digital.human.domain.bo.DigitalHumanBo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanVo;
import org.ruoyi.digital.human.service.IDigitalHumanService;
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


    @Override
    public DigitalHumanVo queryById(Long id) {
        return null;
    }

    @Override
    public TableDataInfo<DigitalHumanVo> queryPageList(DigitalHumanBo bo, PageQuery pageQuery) {
        return null;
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
