package org.ruoyi.digital.human.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.digital.human.domain.bo.DigitalHumanMessageBo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanMessageVo;

import java.util.List;

/**
 * 数字人消息服务接口
 *
 * @author ruoyi
 * @date 2025-09-24
 */
public interface IDigitalHumanMessageService {

    /**
     * 查询数字人消息信息列表
     */
    TableDataInfo<DigitalHumanMessageVo> queryPageList(DigitalHumanMessageBo bo, PageQuery pageQuery);

    /**
     * 查询数字人消息信息列表
     */
    List<DigitalHumanMessageVo> queryList(DigitalHumanMessageBo bo);

    /**
     * 查询数字人消息信息
     */
    DigitalHumanMessageVo queryById(Long id);

}
