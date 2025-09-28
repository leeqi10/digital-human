<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  NAvatar, 
  NIcon,
  useMessage
} from 'naive-ui'
import { 
  Close as CloseIcon,
  Chatbubbles as ChatIcon,
  MicOff as MicOffIcon,
  Call as CallIcon,
  Mic as MicIcon
} from '@vicons/ionicons5'
import { sendDigitalVoiceMessage, type DigitalChatRequest } from '@/api/digitalHuman'

const route = useRoute()
const router = useRouter()
const message = useMessage()

// 数字人信息
const digitalHuman = ref({
  id: 1,
  name: '王法老师',
  avatar: '/src/assets/avatar.jpg',
  activity: '老师坐在办公室的转椅上,认真地在笔记本电脑上敲击键盘,偶尔抬头看向窗外,表情专注。'
})

// 通话状态
const isMuted = ref(true)
const isRecording = ref(false)
const isSpeaking = ref(false)
const isConnected = ref(false)
const sessionId = ref<number | undefined>()

// 音频相关
let mediaRecorder: MediaRecorder | null = null
let audioChunks: Blob[] = []
let audioContext: AudioContext | null = null
let audioQueue: ArrayBuffer[] = []
let isPlaying = false
let abortController: AbortController | null = null

// 文本显示
const currentText = ref('')
const isReceivingText = ref(false)

const handleClose = () => {
  stopCall()
  router.back()
}

const handleEndCall = () => {
  stopCall()
  router.back()
}

const handleToggleMute = () => {
  isMuted.value = !isMuted.value
  if (isMuted.value) {
    stopRecording()
  }
}

const handlePushToTalk = () => {
  if (isRecording.value) {
    stopRecording()
  } else {
    startRecording()
  }
}

const handleChat = () => {
  router.push(`/digital-human/chat/${digitalHuman.value.id}`)
}

// 开始录音
const startRecording = async () => {
  if (isMuted.value) {
    message.warning('请先取消静音')
    return
  }

  try {
    const stream = await navigator.mediaDevices.getUserMedia({ 
      audio: {
        echoCancellation: true,
        noiseSuppression: true,
        sampleRate: 16000
      } 
    })
    
    mediaRecorder = new MediaRecorder(stream, {
      mimeType: 'audio/webm;codecs=opus'
    })
    
    audioChunks = []
    
    mediaRecorder.ondataavailable = (event) => {
      if (event.data.size > 0) {
        audioChunks.push(event.data)
      }
    }
    
    mediaRecorder.onstop = () => {
      const audioBlob = new Blob(audioChunks, { type: 'audio/webm' })
      sendAudioMessage(audioBlob)
      stream.getTracks().forEach(track => track.stop())
    }
    
    mediaRecorder.start(100) // 每100ms收集一次数据
    isRecording.value = true
    isSpeaking.value = false
    
  } catch (error) {
    console.error('录音失败:', error)
    message.error('无法访问麦克风，请检查权限设置')
  }
}

// 停止录音
const stopRecording = () => {
  if (mediaRecorder && mediaRecorder.state === 'recording') {
    mediaRecorder.stop()
  }
  isRecording.value = false
}

// 发送音频消息
const sendAudioMessage = async (audioBlob: Blob) => {
  try {
    const requestData: DigitalChatRequest = {
      digitalHumanId: digitalHuman.value.id,
      messageType: '2',
      sessionId: sessionId.value,
      sessionType: '2',
      outputType: '2'
    }
    
    // 创建新的AbortController
    abortController = new AbortController()
    
    await sendDigitalVoiceMessage(requestData, audioBlob, {
      signal: abortController.signal,
      onMessage: (text: string) => {
        if (text) {
          currentText.value += text
          isReceivingText.value = true
        }
      },
      onAudio: (audioData: ArrayBuffer) => {
        playAudio(audioData)
      },
      onError: (error: any) => {
        console.error('语音通话错误:', error)
        message.error('语音通话出现错误')
        isReceivingText.value = false
      }
    })
    
  } catch (error) {
    console.error('发送音频失败:', error)
    message.error('发送语音失败')
  }
}

// 播放音频
const playAudio = async (audioData: ArrayBuffer) => {
  try {
    if (!audioContext) {
      audioContext = new AudioContext()
    }
    
    if (audioContext.state === 'suspended') {
      await audioContext.resume()
    }
    
    const audioBuffer = await audioContext.decodeAudioData(audioData.slice(0))
    const source = audioContext.createBufferSource()
    source.buffer = audioBuffer
    source.connect(audioContext.destination)
    
    source.onended = () => {
      isPlaying = false
      processAudioQueue()
    }
    
    isPlaying = true
    isSpeaking.value = true
    source.start()
    
  } catch (error) {
    console.error('播放音频失败:', error)
    isPlaying = false
    isSpeaking.value = false
  }
}

// 处理音频队列
const processAudioQueue = () => {
  if (audioQueue.length > 0 && !isPlaying) {
    const audioData = audioQueue.shift()!
    playAudio(audioData)
  }
}

// 开始通话
const startCall = async () => {
  try {
    isConnected.value = true
    currentText.value = ''
    isReceivingText.value = false
    
    // 这里可以添加开始通话的逻辑
    message.success('通话已连接')
    
  } catch (error) {
    console.error('开始通话失败:', error)
    message.error('开始通话失败')
  }
}

// 停止通话
const stopCall = () => {
  isConnected.value = false
  isRecording.value = false
  isSpeaking.value = false
  isReceivingText.value = false
  
  if (abortController) {
    abortController.abort()
    abortController = null
  }
  
  if (mediaRecorder && mediaRecorder.state === 'recording') {
    mediaRecorder.stop()
  }
  
  if (audioContext) {
    audioContext.close()
    audioContext = null
  }
  
  audioQueue = []
  isPlaying = false
}

onMounted(async () => {
  const id = route.params.id
  console.log('加载通话界面:', id)
  
  // 获取数字人详情
  if (id) {
    digitalHuman.value.id = Number(id)
    // 这里可以调用API获取数字人详情
  }
  
  // 自动开始通话
  await nextTick()
  startCall()
  
  // 测试语音通话接口（可选）
  // testVoiceChat()
})

// 测试语音通话功能（开发调试用）
const testVoiceChat = async () => {
  console.log('测试语音通话功能...')
  
  // 创建一个测试音频Blob
  const testAudioBlob = new Blob(['test audio data'], { type: 'audio/webm' })
  
  try {
    await sendDigitalVoiceMessage({
      digitalHumanId: digitalHuman.value.id,
      messageType: '2',
      sessionId: sessionId.value,
      sessionType: '2',
      outputType: '2'
    }, testAudioBlob, {
      onMessage: (text: string) => {
        console.log('测试收到文本:', text)
      },
      onAudio: (audioData: ArrayBuffer) => {
        console.log('测试收到音频:', audioData.byteLength, 'bytes')
      },
      onError: (error: any) => {
        console.error('测试失败:', error)
      }
    })
  } catch (error) {
    console.error('测试异常:', error)
  }
}

onUnmounted(() => {
  stopCall()
})
</script>

<template>
  <div class="h-full bg-black text-white flex flex-col">
    <!-- 头部控制栏 -->
    <div class="relative flex items-center px-4 py-3 bg-black bg-opacity-50">
      <button 
        @click="handleClose"
        class="w-8 h-8 flex items-center justify-center text-white hover:bg-white hover:bg-opacity-20 rounded-full z-10"
      >
        <n-icon><CloseIcon /></n-icon>
      </button>
      
      <h1 class="absolute left-1/2 transform -translate-x-1/2 text-lg font-medium">{{ digitalHuman.name }}</h1>
    </div>

    <!-- 主要内容区域 -->
    <div class="flex-1 flex flex-col items-center justify-center px-4">
      <!-- 数字人头像 -->
      <div class="mb-6 relative">
        <n-avatar 
          :src="digitalHuman.avatar" 
          :size="120" 
          round
          class="border-4 border-white border-opacity-30 transition-all duration-300"
          :class="isSpeaking ? 'scale-105 shadow-lg shadow-blue-500/50' : ''"
        />
        <!-- 通话状态指示器 -->
        <div 
          v-if="isConnected"
          class="absolute -top-2 -right-2 w-6 h-6 bg-green-500 rounded-full flex items-center justify-center"
        >
          <div class="w-2 h-2 bg-white rounded-full animate-pulse"></div>
        </div>
      </div>

      <!-- 数字人姓名和状态 -->
      <div class="text-center mb-4">
        <h2 class="text-xl font-medium mb-2">{{ digitalHuman.name }}</h2>
        <p class="text-sm text-white text-opacity-70">
          {{ isConnected ? '通话中' : '连接中...' }}
        </p>
      </div>

      <!-- 实时文本显示 -->
      <div 
        v-if="currentText || isReceivingText"
        class="text-center mb-8 max-w-md bg-white bg-opacity-10 rounded-lg p-4 backdrop-blur-sm"
      >
        <p class="text-white text-opacity-90 leading-relaxed">
          {{ currentText }}
          <span v-if="isReceivingText" class="animate-pulse">|</span>
        </p>
      </div>

      <!-- 活动描述 -->
      <div v-else class="text-center mb-8 max-w-md">
        <p class="text-white text-opacity-90 leading-relaxed">
          {{ digitalHuman.activity }}
        </p>
      </div>

      <!-- 语音活动指示器 -->
      <div class="flex space-x-2 mb-12">
        <div 
          v-for="i in 5" 
          :key="i"
          class="w-2 h-2 bg-white rounded-full transition-all duration-200"
          :class="isSpeaking ? 'bg-opacity-100 animate-pulse' : 'bg-opacity-30'"
          :style="{ animationDelay: `${i * 0.1}s` }"
        ></div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="px-4 pb-8">
      <!-- 第一行控制按钮 -->
      <div class="flex items-center justify-center space-x-6 mb-6">
        <button 
          @click="handleChat"
          class="w-12 h-12 bg-white bg-opacity-20 rounded-full flex items-center justify-center hover:bg-opacity-30 transition-all"
          title="切换到文字聊天"
        >
          <n-icon size="20"><ChatIcon /></n-icon>
        </button>
        
        <button 
          @click="handleToggleMute"
          :class="isMuted ? 'bg-white bg-opacity-20' : 'bg-red-500'"
          class="w-12 h-12 rounded-full flex items-center justify-center hover:bg-opacity-30 transition-all"
          :title="isMuted ? '取消静音' : '静音'"
        >
          <n-icon size="20">
            <MicOffIcon v-if="isMuted" />
            <MicIcon v-else />
          </n-icon>
        </button>

         <!-- 挂断按钮 -->
         <button 
          @click="handleEndCall"
          class="w-12 h-12 bg-red-500 rounded-full flex items-center justify-center hover:bg-red-600 transition-all shadow-lg"
          title="结束通话"
        >
          <n-icon size="24" color="white">
            <CallIcon />
          </n-icon>
        </button>
      </div>

      <!-- 第二行主要控制按钮 -->
      <div class="flex items-center justify-center space-x-6">
        <!-- 按住说话按钮 -->
        <button 
          @click="handlePushToTalk"
          :disabled="!isConnected || isMuted"
          :class="[
            isRecording ? 'bg-red-500' : 'bg-gradient-to-r from-blue-500 to-purple-600',
            (!isConnected || isMuted) ? 'opacity-50 cursor-not-allowed' : 'hover:opacity-90'
          ]"
          class="flex-1 max-w-xs h-14 rounded-2xl flex items-center justify-center space-x-2 font-medium transition-all shadow-lg"
        >
          <n-icon size="20" color="white">
            <MicIcon />
          </n-icon>
          <span>
            {{ !isConnected ? '连接中...' : isMuted ? '请先取消静音' : isRecording ? '松开结束' : '按住说话' }}
          </span>
        </button>
      </div>

      <!-- 状态提示 -->
      <div class="mt-4 text-center">
        <p class="text-xs text-white text-opacity-60">
          {{ isRecording ? '正在录音...' : isSpeaking ? '数字人正在说话...' : isReceivingText ? '正在接收回复...' : '点击按钮开始对话' }}
        </p>
      </div>
    </div>

    <!-- 底部声明 -->
    <div class="px-4 pb-4 text-center">
      <p class="text-xs text-white text-opacity-60">
        对话为AI情景模拟,非真实场景
      </p>
    </div>
  </div>
</template>

<style scoped>
/* 自定义动画效果 */
@keyframes pulse {
  0%, 100% {
    opacity: 0.3;
  }
  50% {
    opacity: 1;
  }
}

.animate-pulse {
  animation: pulse 2s infinite;
}
</style>
