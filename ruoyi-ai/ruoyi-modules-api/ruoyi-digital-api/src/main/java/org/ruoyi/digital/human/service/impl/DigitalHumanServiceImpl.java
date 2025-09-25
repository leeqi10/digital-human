package org.ruoyi.digital.human.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.common.digital.constant.RedisKeyConst;
import org.ruoyi.common.redis.utils.RedisUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.digital.human.domain.DigitalHuman;
import org.ruoyi.digital.human.domain.bo.DigitalHumanBo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanVo;
import org.ruoyi.digital.human.mapper.DigitalHumanMapper;
import org.ruoyi.digital.human.service.IDigitalHumanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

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

    @Override
    public DigitalHumanVo queryDetailById(Long id) {
        // 查询数字人详情
        DigitalHumanVo digitalHumanVo = baseMapper.selectVoById(id);
        if (digitalHumanVo == null) {
            return null;
        }

        // 获取当前用户ID
        Long userId = LoginHelper.getUserId();
        if (userId != null) {
            // 记录用户访问历史到Redis，设置过期时间为1周
            String redisKey = String.format(RedisKeyConst.RECENT_ACCESS_LIST,userId);
            
            // 获取现有的访问记录
            List<Long> recentIds = RedisUtils.getCacheList(redisKey);
            if (recentIds == null) {
                recentIds = new ArrayList<>();
            }
            
            // 移除已存在的相同ID（如果存在）
            recentIds.remove(id);
            
            // 将当前ID添加到列表开头
            recentIds.add(0, id);
            
            // 限制最近访问记录数量，最多保存20个
            if (recentIds.size() > 20) {
                recentIds = recentIds.subList(0, 20);
            }
            
            // 保存到Redis，设置过期时间为1周
            RedisUtils.setCacheList(redisKey, recentIds);
            RedisUtils.expire(redisKey, Duration.ofDays(7));
        }

        return digitalHumanVo;
    }

    @Override
    public List<DigitalHumanVo> queryRecentAccessList(Long userId, Integer limit) {
        if (userId == null) {
            return new ArrayList<>();
        }

        // 从Redis获取用户最近访问的数字人ID列表
        String redisKey = String.format(RedisKeyConst.RECENT_ACCESS_LIST,userId);
        List<Long> recentIds = RedisUtils.getCacheList(redisKey);
        
        if (recentIds == null || recentIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 限制返回数量
        if (limit != null && limit > 0) {
            recentIds = recentIds.stream().limit(limit).collect(Collectors.toList());
        }

        // 根据ID列表查询数字人信息
        if (recentIds.isEmpty()) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<DigitalHuman> lqw = Wrappers.lambdaQuery();
        lqw.in(DigitalHuman::getId, recentIds);// 只查询启用状态的数字人
        List<DigitalHumanVo> digitalHumanVos = baseMapper.selectVoList(lqw);
        
        // 按照访问顺序排序
        Map<Long, DigitalHumanVo> voMap = digitalHumanVos.stream()
                .collect(Collectors.toMap(DigitalHumanVo::getId, vo -> vo));
        
        return recentIds.stream()
                .map(voMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
