package org.ruoyi.digital.human.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.digital.human.domain.DigitalHumanSession;
import org.ruoyi.digital.human.domain.bo.DigitalHumanSessionBo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanSessionVo;
import org.ruoyi.digital.human.mapper.DigitalHumanSessionMapper;
import org.ruoyi.digital.human.service.IDigitalHumanSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 数字人会话服务实现类
 *
 * @author leeqi
 * @date 2025-09-26
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class DigitalHumanSessionServiceImpl implements IDigitalHumanSessionService {

    @Autowired
    private DigitalHumanSessionMapper baseMapper;

    @Override
    public TableDataInfo<DigitalHumanSessionVo> queryPageList(DigitalHumanSessionBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<DigitalHumanSession> lqw = buildQueryWrapper(bo);
        Page<DigitalHumanSessionVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<DigitalHumanSessionVo> queryList(DigitalHumanSessionBo bo) {
        LambdaQueryWrapper<DigitalHumanSession> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    @Override
    public DigitalHumanSessionVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    private LambdaQueryWrapper<DigitalHumanSession> buildQueryWrapper(DigitalHumanSessionBo bo) {
        LambdaQueryWrapper<DigitalHumanSession> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getUserId() != null, DigitalHumanSession::getUserId, bo.getUserId());
        lqw.eq(bo.getDigitalHumanId() != null, DigitalHumanSession::getDigitalHumanId, bo.getDigitalHumanId());
        lqw.eq(StringUtils.isNotBlank(bo.getSessionType()), DigitalHumanSession::getSessionType, bo.getSessionType());
        lqw.like(StringUtils.isNotBlank(bo.getTitle()), DigitalHumanSession::getTitle, bo.getTitle());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), DigitalHumanSession::getStatus, bo.getStatus());
        lqw.orderByDesc(DigitalHumanSession::getCreateTime);
        return lqw;
    }
}
