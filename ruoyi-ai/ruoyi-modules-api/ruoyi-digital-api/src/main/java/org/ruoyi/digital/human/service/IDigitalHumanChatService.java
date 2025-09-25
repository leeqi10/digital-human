package org.ruoyi.digital.human.service;

import org.ruoyi.common.chat.entity.Tts.TextToSpeech;
import org.ruoyi.common.chat.entity.whisper.WhisperResponse;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanMessageVo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanSessionVo;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 数字人聊天服务接口
 *
 * @author ruoyi
 * @date 2025-09-24
 */
public interface IDigitalHumanChatService {

    /**
     * 创建聊天会话
     */
    DigitalHumanSessionVo createChatSession(Long digitalHumanId, String sessionType);

    /**
     * 获取会话列表
     */
    TableDataInfo<DigitalHumanSessionVo> getSessionList(Long digitalHumanId, PageQuery pageQuery);

    /**
     * 获取会话消息列表
     */
    List<DigitalHumanMessageVo> getSessionMessages(Long sessionId, Integer limit);

    /**
     * 发送文本消息
     */
    DigitalHumanMessageVo sendTextMessage(Long sessionId, String content);

    /**
     * 发送语音消息
     */
    DigitalHumanMessageVo sendVoiceMessage(Long sessionId, MultipartFile audioFile);

    /**
     * WebSocket消息处理
     */
    void handleWebSocketMessage(String sessionId, String message);

    /**
     * 语音转文本
     */
    WhisperResponse speechToText(MultipartFile audioFile);

    /**
     * 文本转语音
     */
    ResponseEntity<Resource> textToSpeech(TextToSpeech textToSpeech);

    /**
     * 开始语音通话
     */
    DigitalHumanSessionVo startVoiceCall(Long digitalHumanId);

    /**
     * 结束语音通话
     */
    Boolean endVoiceCall(Long sessionId);

    /**
     * 删除会话
     */
    Boolean deleteSession(Long sessionId);
}
