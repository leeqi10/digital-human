package org.ruoyi.digital.human.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.digital.human.domain.DigitalHumanVoice;

/**
 * 数字人音色业务对象 digital_human_voice
 *
 * @author ruoyi
 * @date 2025-09-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = DigitalHumanVoice.class, reverseConvertGenerate = false)
public class DigitalHumanVoiceBo extends BaseEntity {

    /**
     * 音色ID
     */
    @NotNull(message = "音色ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 音色名称
     */
    @NotBlank(message = "音色名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String voiceName;

    /**
     * 音色类型(1-预设音色 2-克隆音色)
     */
    @NotBlank(message = "音色类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String voiceType;

    /**
     * 音色代码(预设音色使用)
     */
    private String voiceCode;

    /**
     * 音色模型地址(克隆音色使用)
     */
    private String voiceModelUrl;

    /**
     * 样本音频地址
     */
    private String sampleAudioUrl;

    /**
     * 音色配置参数
     */
    private String voiceConfig;

    /**
     * 是否默认音色(0-否 1-是)
     */
    private String isDefault;

    /**
     * 状态(0-禁用 1-启用 2-训练中)
     */
    private String status;
}
