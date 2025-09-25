package org.ruoyi.digital.controller.list;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.digital.human.domain.bo.DigitalHumanBo;
import org.ruoyi.digital.human.service.IDigitalHumanService;
import org.ruoyi.system.domain.bo.ChatConfigBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.ruoyi.digital.human.domain.vo.DigitalHumanVo;

/**
 * 数字人列表查询信息
 *
 * @author leeqi
 * @date 2025-09-25
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/digital/config")
public class DigitalHumanController {
    @Autowired
    private IDigitalHumanService digitalHumanService;
    /**
     * 查询接口
     */
    @GetMapping("/list")
    public TableDataInfo<DigitalHumanVo> list(DigitalHumanBo bo, PageQuery pageQuery) {
        return digitalHumanService.queryPageList(bo, pageQuery);
    }
}
