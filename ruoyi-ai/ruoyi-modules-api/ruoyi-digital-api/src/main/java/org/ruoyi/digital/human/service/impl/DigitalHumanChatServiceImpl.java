package org.ruoyi.digital.human.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.entity.Tts.TextToSpeech;
import org.ruoyi.common.chat.entity.whisper.WhisperResponse;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanMessageVo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanSessionVo;
import org.ruoyi.digital.human.service.IDigitalHumanChatService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 数字人聊天服务实现类
 *
 * @author ruoyi
 * @date 2025-09-24
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class DigitalHumanChatServiceImpl implements IDigitalHumanChatService {

    @Override
    public DigitalHumanSessionVo createChatSession(Long digitalHumanId, String sessionType) {
        return null;
    }

    @Override
    public TableDataInfo<DigitalHumanSessionVo> getSessionList(Long digitalHumanId, PageQuery pageQuery) {
        return null;
    }

    @Override
    public List<DigitalHumanMessageVo> getSessionMessages(Long sessionId, Integer limit) {
        return List.of();
    }

    @Override
    public DigitalHumanMessageVo sendTextMessage(Long sessionId, String content) {
        return null;
    }

    @Override
    public DigitalHumanMessageVo sendVoiceMessage(Long sessionId, MultipartFile audioFile) {
        return null;
    }

    @Override
    public void handleWebSocketMessage(String sessionId, String message) {

    }

    @Override
    public WhisperResponse speechToText(MultipartFile audioFile) {
        return null;
    }

    @Override
    public ResponseEntity<Resource> textToSpeech(TextToSpeech textToSpeech) {
        return null;
    }

    @Override
    public DigitalHumanSessionVo startVoiceCall(Long digitalHumanId) {
        return null;
    }

    @Override
    public Boolean endVoiceCall(Long sessionId) {
        return null;
    }

    @Override
    public Boolean deleteSession(Long sessionId) {
        return null;
    }
}
