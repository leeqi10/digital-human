package org.ruoyi.digital.controller.service.impl;

import io.reactivex.Single;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.request.ChatRequest;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.common.digital.xfyun.XfyunApi;
import org.ruoyi.common.digital.xfyun.XfyunApiFactory;
import org.ruoyi.common.digital.xfyun.entity.XfyunTranscriptionRequest;
import org.ruoyi.common.digital.xfyun.entity.XfyunTranscriptionResponse;
import org.ruoyi.common.digital.xfyun.entity.XfyunTtsRequest;
import org.ruoyi.common.digital.xfyun.entity.XfyunTtsResponse;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.digital.controller.request.DigitalHumanChatRequest;
import org.ruoyi.digital.controller.service.IDigitalHumanChatService;
import org.ruoyi.digital.human.domain.bo.DigitalHumanMessageBo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanSessionVo;
import org.ruoyi.digital.human.domain.vo.DigitalHumanVo;
import org.ruoyi.digital.human.service.IDigitalHumanMessageService;
import org.ruoyi.digital.human.service.IDigitalHumanService;
import org.ruoyi.digital.human.service.IDigitalHumanSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

/**
 * 数字人聊天服务实现类
 *
 * @author leeqi
 * @date 2025-09-28
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class DigitalHumanChatServiceImpl implements IDigitalHumanChatService {

    @Autowired
    private IDigitalHumanService digitalHumanService;
    
    @Autowired
    private IDigitalHumanSessionService digitalHumanSessionService;
    
    @Autowired
    private IDigitalHumanMessageService digitalHumanMessageService;


    @Value("${xfyun.app-id:}")
    private String xfyunAppId;

    @Value("${xfyun.api-key:}")
    private String xfyunApiKey;

    @Value("${ruoyi.profile:/tmp/ruoyi-uploads}")
    private String uploadPath;

    @Override
    public SseEmitter chat(DigitalHumanChatRequest request, HttpServletRequest httpRequest) {
        log.info("数字人聊天请求: {}", request);
        
        try {
            // 获取当前用户ID
            Long userId = LoginHelper.getUserId();
            
            // 获取数字人信息
            DigitalHumanVo digitalHuman = digitalHumanService.queryById(request.getDigitalHumanId());
            if (digitalHuman == null) {
                throw new RuntimeException("数字人不存在");
            }
            
            // 处理用户输入消息
            String userMessage = request.getContent();
            
            // 如果是语音消息，先转换为文本
            if ("2".equals(request.getMessageType()) && StringUtils.isBlank(userMessage)) {
                userMessage = processVoiceInput(request);
            }
            
            if (StringUtils.isBlank(userMessage)) {
                throw new RuntimeException("用户消息不能为空");
            }
            
            // 创建或获取会话
            DigitalHumanSessionVo session = digitalHumanSessionService.createOrGetSession(
                userId, 
                request.getDigitalHumanId(), 
                request.getSessionType(), 
                userMessage
            );
            
            // 保存用户消息
            saveUserMessage(session.getId(), userId, request.getDigitalHumanId(), userMessage, request.getMessageType(), request.getAudioUrl());
            
            // 构建聊天请求
            ChatRequest chatRequest = buildChatRequest(digitalHuman, session, userMessage, userId);

            // 创建增强的SSE发射器，用于保存AI回复
            //todo 这里还需要改换为数字人消息服务
//            SseEmitter sseEmitter = sseService.sseChat(chatRequest, httpRequest);
//
//            // 包装SSE发射器以保存消息和更新会话
//            return wrapSseEmitterForDigitalHuman(sseEmitter, session, digitalHuman, request.getOutputType());
            return null;
            
        } catch (Exception e) {
            log.error("数字人聊天失败", e);
            SseEmitter errorEmitter = new SseEmitter();
            try {
                errorEmitter.send("error: " + e.getMessage());
                errorEmitter.complete();
            } catch (IOException ioException) {
                log.error("发送错误消息失败", ioException);
            }
            return errorEmitter;
        }
    }

    @Override
    public SseEmitter voiceChat(DigitalHumanChatRequest request, HttpServletRequest httpRequest) {
        log.info("数字人实时语音通话请求: {}", request);
        
        // 设置会话类型为语音通话
        request.setSessionType("2");
        // 设置输出类型为文本+语音
        request.setOutputType("2");
        
        return chat(request, httpRequest);
    }

    /**
     * 处理语音输入，转换为文本
     */
    private String processVoiceInput(DigitalHumanChatRequest request) {
        try {
            MultipartFile audioFile = request.getAudioFile();
            String audioUrl = request.getAudioUrl();
            
            if (audioFile != null && !audioFile.isEmpty()) {
                // 通过文件进行语音识别
                return recognizeAudioFromFile(audioFile);
            } else if (StringUtils.isNotBlank(audioUrl)) {
                // 通过URL进行语音识别
                return recognizeAudioFromUrl(audioUrl);
            } else {
                throw new RuntimeException("语音消息缺少音频文件或URL");
            }
            
        } catch (Exception e) {
            log.error("语音转文字失败", e);
            throw new RuntimeException("语音转文字失败: " + e.getMessage());
        }
    }

    /**
     * 通过文件进行语音识别
     */
    private String recognizeAudioFromFile(MultipartFile audioFile) {
        try {
            // 创建科大讯飞API客户端
            XfyunApi xfyunApi = XfyunApiFactory.create(xfyunAppId, xfyunApiKey);
            
            // 构建识别请求
            XfyunTranscriptionRequest transcriptionRequest = new XfyunTranscriptionRequest();
            transcriptionRequest.setAppId(xfyunAppId);
            transcriptionRequest.setApiKey(xfyunApiKey);
            transcriptionRequest.setAudioData(audioFile.getBytes());
            transcriptionRequest.setRealTime(false); // 同步识别
            
            // 执行语音识别
            Single<XfyunTranscriptionResponse> response = xfyunApi.transcription(transcriptionRequest);
            XfyunTranscriptionResponse result = response.blockingGet();
            
//            if (result != null && StringUtils.isNotBlank(result.getText())) {
//                return result.getText();
//            } else {
//                throw new RuntimeException("语音识别结果为空");
//            }
            
        } catch (Exception e) {
            log.error("科大讯飞语音识别失败", e);
            throw new RuntimeException("语音识别失败: " + e.getMessage());
        }
        return null;
    }

    /**
     * 通过URL进行语音识别（这里可以先下载音频文件再识别）
     */
    private String recognizeAudioFromUrl(String audioUrl) {
        // TODO: 实现从URL下载音频并识别的逻辑
        throw new RuntimeException("暂不支持通过URL进行语音识别");
    }

    /**
     * 保存用户消息
     */
    private void saveUserMessage(Long sessionId, Long userId, Long digitalHumanId, String content, String messageType, String audioUrl) {
        DigitalHumanMessageBo messageBo = new DigitalHumanMessageBo();
        messageBo.setSessionId(sessionId);
        messageBo.setUserId(userId);
        messageBo.setDigitalHumanId(digitalHumanId);
        messageBo.setContent(content);
        messageBo.setMessageType(messageType);
        messageBo.setRole("user");
        messageBo.setAudioUrl(audioUrl);
        
        digitalHumanMessageService.insertByBo(messageBo);
    }

    /**
     * 构建聊天请求
     */
    private ChatRequest buildChatRequest(DigitalHumanVo digitalHuman, DigitalHumanSessionVo session, String userMessage, Long userId) {
        ChatRequest chatRequest = new ChatRequest();
        chatRequest.setUserId(userId);
        chatRequest.setSessionId(session.getId());
        chatRequest.setPrompt(userMessage);
        chatRequest.setSysPrompt(digitalHuman.getSystemPrompt());
        
        // 构建消息历史
        List<Message> messages = buildMessageHistory(session.getId(), userMessage);
        chatRequest.setMessages(messages);
        
        // 设置模型
        chatRequest.setModel("gpt-3.5-turbo"); // 默认模型，可以从配置获取
        
        // 设置流式输出
        chatRequest.setStream(true);
        
        return chatRequest;
    }

    /**
     * 构建消息历史
     */
    private List<Message> buildMessageHistory(Long sessionId, String currentMessage) {
        List<Message> messages = new ArrayList<>();
        
        // 获取历史消息（限制最近20条）
        List<org.ruoyi.digital.human.domain.vo.DigitalHumanMessageVo> history = 
            digitalHumanMessageService.queryMessageHistory(sessionId, 20);
        
        // 转换为聊天消息格式
        for (org.ruoyi.digital.human.domain.vo.DigitalHumanMessageVo msg : history) {
            Message message = new Message();
            message.setRole(msg.getRole());
            message.setContent(msg.getContent());
            messages.add(message);
        }
        
        // 添加当前用户消息
        Message currentMsg = new Message();
        currentMsg.setRole("user");
        currentMsg.setContent(currentMessage);
        messages.add(currentMsg);
        
        return messages;
    }

    /**
     * 包装SSE发射器以保存数字人消息和更新会话
     */
    private SseEmitter wrapSseEmitterForDigitalHuman(SseEmitter originalEmitter, DigitalHumanSessionVo session, DigitalHumanVo digitalHuman, String outputType) {
        return new DigitalHumanSseEmitter(originalEmitter, session, digitalHuman, outputType, digitalHumanMessageService, digitalHumanSessionService);
    }

    /**
     * 数字人SSE发射器包装器
     */
    private static class DigitalHumanSseEmitter extends SseEmitter {
        private final SseEmitter delegate;
        private final DigitalHumanSessionVo session;
        private final DigitalHumanVo digitalHuman;
        private final String outputType;
        private final IDigitalHumanMessageService messageService;
        private final IDigitalHumanSessionService sessionService;
        private final StringBuilder responseBuilder = new StringBuilder();

        public DigitalHumanSseEmitter(SseEmitter delegate, DigitalHumanSessionVo session, DigitalHumanVo digitalHuman, String outputType,
                                      IDigitalHumanMessageService messageService, IDigitalHumanSessionService sessionService) {
            super(delegate.getTimeout());
            this.delegate = delegate;
            this.session = session;
            this.digitalHuman = digitalHuman;
            this.outputType = outputType;
            this.messageService = messageService;
            this.sessionService = sessionService;
        }

        @Override
        public void send(Object object) throws IOException {
            delegate.send(object);

            // 收集AI回复内容
            if (object instanceof String) {
                String content = (String) object;
                if (!content.equals("[DONE]") && !content.startsWith("error:")) {
                    responseBuilder.append(content);
                }
            }
        }

        @Override
        public void complete() {
            try {
                String aiResponse = responseBuilder.toString();
                if (StringUtils.isNotBlank(aiResponse)) {
                    // 保存AI回复消息
                    saveAiMessage(aiResponse);

                    // 更新会话信息
                    updateSessionInfo(aiResponse);
                }

                delegate.complete();
            } catch (Exception e) {
                log.error("保存数字人回复失败", e);
                delegate.completeWithError(e);
            }
        }

        @Override
        public void completeWithError(Throwable ex) {
            delegate.completeWithError(ex);
        }

        private void saveAiMessage(String content) {
            DigitalHumanMessageBo messageBo = new DigitalHumanMessageBo();
            messageBo.setSessionId(session.getId());
            messageBo.setUserId(session.getUserId());
            messageBo.setDigitalHumanId(session.getDigitalHumanId());
            messageBo.setContent(content);
            messageBo.setMessageType("1"); // 文本消息
            messageBo.setRole("assistant");

            // 如果需要语音输出，调用文字转语音服务
            if ("2".equals(outputType)) {
                try {
//                    String audioUrl = convertTextToSpeech(content);
                    String audioUrl = "";

                    messageBo.setAudioUrl(audioUrl);
                } catch (Exception e) {
                    log.error("文字转语音失败", e);
                    // 文字转语音失败不影响文本消息的保存
                }
            }

            messageService.insertByBo(messageBo);
        }

        private void updateSessionInfo(String lastMessage) {
            Integer messageCount = messageService.countMessagesBySessionId(session.getId());
            sessionService.updateSessionInfo(session.getId(), lastMessage, messageCount, null);
        }
    }

}
