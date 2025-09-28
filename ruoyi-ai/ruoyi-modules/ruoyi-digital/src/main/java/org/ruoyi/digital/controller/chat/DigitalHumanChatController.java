package org.ruoyi.digital.controller.chat;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.digital.controller.request.DigitalHumanChatRequest;
import org.ruoyi.digital.controller.service.IDigitalHumanChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 数字人聊天控制器
 *
 * @author leeqi
 * @date 2025-09-28
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/digital/chat")
@Tag(name = "数字人聊天管理", description = "数字人聊天相关接口")
public class DigitalHumanChatController {

    @Autowired
    private IDigitalHumanChatService digitalHumanChatService;

    /**
     * 数字人聊天接口（支持文本和语音输入）
     */
    @PostMapping("/send")
    @Operation(summary = "数字人聊天", description = "支持文本和语音输入，可配置文本或语音输出")
    public SseEmitter chat(@RequestBody @Valid DigitalHumanChatRequest request, HttpServletRequest httpRequest) {
        log.info("收到数字人聊天请求: digitalHumanId={}, messageType={}, outputType={}", 
                request.getDigitalHumanId(), request.getMessageType(), request.getOutputType());
        
        return digitalHumanChatService.chat(request, httpRequest);
    }

    /**
     * 数字人实时语音通话接口
     */
    @PostMapping("/voice")
    @Operation(summary = "数字人语音通话", description = "实时语音通话，语音输入语音输出")
    public SseEmitter voiceChat(@RequestBody @Valid DigitalHumanChatRequest request, HttpServletRequest httpRequest) {
        log.info("收到数字人语音通话请求: digitalHumanId={}", request.getDigitalHumanId());
        
        return digitalHumanChatService.voiceChat(request, httpRequest);
    }

    /**
     * 语音上传并聊天接口
     */
    @PostMapping("/voice-upload")
    @Operation(summary = "语音文件上传聊天", description = "上传语音文件进行聊天")
    public SseEmitter voiceUploadChat(@ModelAttribute @Valid DigitalHumanChatRequest request, HttpServletRequest httpRequest) {
        log.info("收到语音文件上传聊天请求: digitalHumanId={}, hasAudioFile={}", 
                request.getDigitalHumanId(), request.getAudioFile() != null);
        
        // 设置消息类型为语音
        request.setMessageType("2");
        
        return digitalHumanChatService.chat(request, httpRequest);
    }

    /**
     * 获取数字人聊天配置
     */
    @GetMapping("/config/{digitalHumanId}")
    @Operation(summary = "获取数字人聊天配置", description = "获取指定数字人的聊天配置信息")
    public R<Object> getChatConfig(@PathVariable("digitalHumanId") Long digitalHumanId) {
        // TODO: 实现获取数字人聊天配置的逻辑
        return R.ok("聊天配置获取成功");
    }

}
