<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  NAvatar, 
  NButton,
  NIcon,
  NScrollbar,
  NInput,
  NDrawer,
  NDrawerContent
} from 'naive-ui'
import { 
  Call as CallIcon,
  Mic as MicIcon,
  Send as SendIcon,
  Menu as MenuIcon
} from '@vicons/ionicons5'
import { ChatSessionList } from '@/components/DigitalHuman'
import type { ChatSessionVo } from '@/api/digitalHuman'

const route = useRoute()
const router = useRouter()

// 聊天数据
const messages = ref([
  {
    id: 1,
    type: 'ai',
    content: '具体规则如下:',
    timestamp: new Date()
  },
  {
    id: 2,
    type: 'ai',
    content: '1. 同一消费者组内:集群中属于同一消费者组的多个服务实例,会共同分摊订阅主题(Topic)的消息,即一条消息只会被该组内的一个实例消费,避免重复处理。',
    timestamp: new Date()
  },
  {
    id: 3,
    type: 'ai',
    content: '2. 不同消费者组间:集群中属于不同消费者组的服务实例,会各自独立订阅主题的消息,即一条消息会被所有订阅了该主题的消费者组分别消费一次。',
    timestamp: new Date()
  },
  {
    id: 4,
    type: 'ai',
    content: '例如:若你的服务集群部署了3个实例,且都配置为同一消费者组,则它们会共同消费消息,每条消息仅被其中1个实例接收;若3个实例分属3个不同消费者组,则每条消息会被3个实例各接收一次。',
    timestamp: new Date()
  }
])

const aiInfo = ref({
  name: '豆包',
  avatar: '/src/assets/avatar.jpg',
  subtitle: '内容由 AI 生成'
})

const inputValue = ref('')
const isRecording = ref(false)
const isVoiceMode = ref(false)
const showSessionDrawer = ref(false)
const currentSession = ref<ChatSessionVo | null>(null)

const handleSend = () => {
  if (inputValue.value.trim()) {
    messages.value.push({
      id: Date.now(),
      type: 'user',
      content: inputValue.value,
      timestamp: new Date()
    })
    inputValue.value = ''
    
    // 模拟AI回复
    setTimeout(() => {
      messages.value.push({
        id: Date.now() + 1,
        type: 'ai',
        content: '我理解您的问题，让我为您详细解答...',
        timestamp: new Date()
      })
    }, 1000)
  }
}

const handleCall = () => {
  router.push(`/digital-human/call/${route.params.id}`)
}

const toggleVoiceMode = () => {
  isVoiceMode.value = !isVoiceMode.value
  if (!isVoiceMode.value) {
    isRecording.value = false
  }
}

const handleVoiceStart = () => {
  isRecording.value = true
  // 开始录音逻辑
}

const handleVoiceEnd = () => {
  isRecording.value = false
  // 结束录音并发送语音消息
  // 这里可以添加语音转文字或直接发送语音消息的逻辑
}

const suggestedTopics = ref([
  '资讯:台风桦加沙升级为17级超强台风',
  '存款多少才能每月获得一万利息?',
  '微信朋友圈能查看访客记录吗',
  '给我一些进入深度睡眠的建议'
])

const handleSuggestedTopic = (topic: string) => {
  inputValue.value = topic
  handleSend()
}

const handleSessionSelect = (session: ChatSessionVo) => {
  currentSession.value = session
  showSessionDrawer.value = false
  
  // 这里可以根据选中的会话加载对应的聊天记录
  // 暂时清空当前消息，实际应该加载会话对应的消息
  messages.value = []
  
  // 可以根据会话内容显示一些初始信息
  if (session.sessionContent) {
    messages.value.push({
      id: Date.now(),
      type: 'ai',
      content: `已切换到会话：${session.sessionTitle}`,
      timestamp: new Date()
    })
  }
}

const toggleSessionDrawer = () => {
  showSessionDrawer.value = !showSessionDrawer.value
}

onMounted(() => {
  const id = route.params.id
  console.log('加载聊天界面:', id)
})
</script>

<template>
  <div class="h-full bg-white dark:bg-[#1a1a1a] flex flex-col">
    <!-- 头部导航 -->
    <div class="bg-white dark:bg-[#25272d] shadow-sm border-b border-gray-200 dark:border-gray-700 px-4 py-3">
      <div class="flex items-center justify-between">
        <div class="flex items-center space-x-3">
          <button 
            @click="router.back()"
            class="w-8 h-8 flex items-center justify-center text-gray-600 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700 rounded"
          >
            ←
          </button>
          <n-avatar :src="aiInfo.avatar" size="small" round />
          <div>
            <div class="font-medium text-gray-900 dark:text-white">
              {{ currentSession?.sessionTitle || aiInfo.name }}
            </div>
            <div class="text-xs text-gray-500 dark:text-gray-400">{{ aiInfo.subtitle }}</div>
          </div>
        </div>
        
        <div class="flex items-center space-x-2">
          <n-button quaternary circle @click="toggleSessionDrawer">
            <template #icon>
              <n-icon><MenuIcon /></n-icon>
            </template>
          </n-button>
          <n-button quaternary circle @click="handleCall">
            <template #icon>
              <n-icon><CallIcon /></n-icon>
            </template>
          </n-button>
        </div>
      </div>
    </div>

    <!-- 聊天内容区域 -->
    <div class="flex-1 overflow-hidden">
      <n-scrollbar class="h-full">
        <div class="p-4 space-y-4">
          <!-- AI消息 -->
          <div 
            v-for="message in messages" 
            :key="message.id"
            class="flex"
            :class="message.type === 'user' ? 'justify-end' : 'justify-start'"
          >
            <div 
              class="max-w-xs lg:max-w-md px-4 py-2 rounded-2xl"
              :class="message.type === 'user' 
                ? 'bg-blue-500 text-white' 
                : 'bg-gray-100 dark:bg-gray-700 text-gray-900 dark:text-white'"
            >
              {{ message.content }}
            </div>
          </div>
        </div>

        <!-- 建议话题 -->
        <div class="px-4 pb-4">
          <div class="text-sm text-gray-500 dark:text-gray-400 mb-2">聊聊新话题</div>
          <div class="flex flex-wrap gap-2">
            <button 
              v-for="topic in suggestedTopics" 
              :key="topic"
              @click="handleSuggestedTopic(topic)"
              class="px-3 py-2 bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 rounded-full text-sm hover:bg-gray-200 dark:hover:bg-gray-600 transition-colors"
            >
              {{ topic }}
            </button>
          </div>
        </div>
      </n-scrollbar>
    </div>

    <!-- 输入区域 -->
    <div class="px-4 pb-4 pt-3 border-t border-gray-200 dark:border-gray-700">
      <div class="flex items-center space-x-3">
        <!-- 语音按钮 -->
        <button 
          @click="toggleVoiceMode"
          :class="isVoiceMode ? 'bg-blue-100 dark:bg-blue-900 text-blue-600 dark:text-blue-400' : 'text-gray-500 dark:text-gray-400 hover:text-blue-600 dark:hover:text-blue-400'"
          class="w-10 h-10 flex items-center justify-center rounded-full transition-colors"
        >
          <n-icon size="20"><MicIcon /></n-icon>
        </button>
        
        <!-- 输入区域 -->
        <div class="flex-1 relative">
          <!-- 文字输入模式 -->
          <div v-if="!isVoiceMode">
            <n-input
              v-model:value="inputValue"
              placeholder="输入消息..."
              round
              size="large"
              @keyup.enter="handleSend"
              class="w-full"
            />
          </div>
          
          <!-- 语音输入模式 -->
          <div v-else class="relative">
            <button 
              @mousedown="handleVoiceStart"
              @mouseup="handleVoiceEnd"
              @touchstart="handleVoiceStart"
              @touchend="handleVoiceEnd"
              :class="isRecording ? 'bg-red-500 text-white' : 'bg-gradient-to-r from-blue-500 to-purple-600 text-white hover:from-blue-600 hover:to-purple-700'"
              class="w-full h-12 rounded-full flex items-center justify-center space-x-2 font-medium transition-all duration-200"
            >
              <n-icon size="18"><MicIcon /></n-icon>
              <span>{{ isRecording ? '松开结束录音' : '按住说话' }}</span>
            </button>
          </div>
        </div>
        
        <!-- 发送按钮 -->
        <button 
          v-if="!isVoiceMode"
          @click="handleSend"
          :disabled="!inputValue.trim()"
          :class="inputValue.trim() 
            ? 'bg-blue-500 text-white hover:bg-blue-600' 
            : 'bg-gray-200 dark:bg-gray-700 text-gray-400 dark:text-gray-500'"
          class="w-10 h-10 flex items-center justify-center rounded-full transition-colors disabled:cursor-not-allowed"
        >
          <n-icon size="18"><SendIcon /></n-icon>
        </button>
        
        <!-- 语音模式下的返回文字输入按钮 -->
        <button 
          v-else
          @click="toggleVoiceMode"
          class="w-10 h-10 flex items-center justify-center rounded-full text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200 transition-colors"
        >
          <n-icon size="18">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z"/>
            </svg>
          </n-icon>
        </button>
      </div>
    </div>

    <!-- 会话抽屉 -->
    <n-drawer 
      v-model:show="showSessionDrawer" 
      :width="320" 
      placement="right"
      :trap-focus="false"
      :block-scroll="false"
    >
      <n-drawer-content title="会话记录" closable>
        <ChatSessionList 
          :digital-human-id="Number(route.params.id)"
          :selected-session-id="currentSession?.id"
          @session-select="handleSessionSelect"
        />
      </n-drawer-content>
    </n-drawer>
  </div>
</template>

<style scoped>
.n-scrollbar {
  height: 100%;
}
</style>
