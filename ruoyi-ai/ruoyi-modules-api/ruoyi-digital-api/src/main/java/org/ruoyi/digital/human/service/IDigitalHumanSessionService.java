package org.ruoyi.digital.human.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.digital.human.domain.bo.DigitalHumanSessionBo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanSessionVo;

import java.util.List;

/**
 * 数字人会话服务接口
 *
 * @author ruoyi
 * @date 2025-09-24
 */
public interface IDigitalHumanSessionService {

    /**
     * 查询数字人会话信息列表
     */
    TableDataInfo<DigitalHumanSessionVo> queryPageList(DigitalHumanSessionBo bo, PageQuery pageQuery);

    /**
     * 查询数字人会话信息列表
     */
    List<DigitalHumanSessionVo> queryList(DigitalHumanSessionBo bo);

    /**
     * 查询数字人会话信息
     */
    DigitalHumanSessionVo queryById(Long id);

}
