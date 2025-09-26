package org.ruoyi.digital.controller.list;

import lombok.RequiredArgsConstructor;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.digital.human.domain.bo.DigitalHumanVoiceBo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanVoiceVo;
import org.ruoyi.digital.human.service.IDigitalHumanSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数字人会话信息
 *
 * @author leeqi
 * @date 2025-09-26
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/digital/session")
public class DigitalHumanSessionController {
    @Autowired
    private IDigitalHumanSessionService digitalHumanSessionService;


}
