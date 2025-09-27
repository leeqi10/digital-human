<script setup lang="ts">
import { ref, onMounted, nextTick, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  NAvatar, 
  NButton,
  NIcon,
  NScrollbar,
  NInput,
  NDrawer,
  NDrawerContent,
  NSpin
} from 'naive-ui'
import { 
  Call as CallIcon,
  Mic as MicIcon,
  Send as SendIcon,
  Menu as MenuIcon
} from '@vicons/ionicons5'
import { ChatSessionList } from '@/components/DigitalHuman'
import type { ChatSessionVo, ChatMessageVo, WebSocketMessage } from '@/api/digitalHuman'
import { getChatMessageList as fetchChatMessageList } from '@/api/digitalHuman'
import { wsManager } from '@/utils/websocket'

const route = useRoute()
const router = useRouter()

// 消息数据结构调整，对应后端API
interface MessageItem {
  id: number
  type: 'user' | 'ai'
  content: string
  timestamp: Date
  sessionId?: number
}

// 聊天数据
const messages = ref<MessageItem[]>([])

// 分页相关状态
const loading = ref(false)
const hasMoreMessages = ref(true)
const currentPage = ref(1)
const pageSize = ref(20)
const totalMessages = ref(0)

// 滚动容器引用
const scrollbarRef = ref<InstanceType<typeof NScrollbar> | null>(null)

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

// 加载消息列表
const loadMessages = async (isLoadMore = false) => {
  if (loading.value || !currentSession.value?.id) return
  
  loading.value = true
  
  try {
    const params = {
      sessionId: currentSession.value.id,
      pageNum: isLoadMore ? currentPage.value + 1 : 1,
      pageSize: pageSize.value,
      orderByColumn: 'createTime',
      isAsc: 'desc' // 按时间倒序，最新的在前面
    }
    
    const response = await fetchChatMessageList(params)
    
    if (response.code === 200) {
      const newMessages = response.rows.map((msg: ChatMessageVo) => ({
        id: msg.id,
        type: msg.messageType,
        content: msg.content,
        timestamp: new Date(msg.createTime),
        sessionId: msg.sessionId
      }))
      
      if (isLoadMore) {
        // 向上滑动加载历史数据，插入到数组开头
        messages.value.unshift(...newMessages.reverse())
        currentPage.value++
      } else {
        // 初始加载或刷新
        messages.value = newMessages.reverse()
        currentPage.value = 1
      }
      
      totalMessages.value = response.total
      hasMoreMessages.value = messages.value.length < response.total
    }
  } catch (error) {
    console.error('加载消息失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSend = async () => {
  if (inputValue.value.trim()) {
    const userMessage: MessageItem = {
      id: Date.now(),
      type: 'user',
      content: inputValue.value,
      timestamp: new Date(),
      sessionId: currentSession.value?.id
    }
    
    messages.value.push(userMessage)
    inputValue.value = ''
    
    // 滚动到底部
    await nextTick()
    scrollToBottom()
    
    // TODO: 这里后续会替换为WebSocket发送消息
    // 使用WebSocket发送消息（预留，目前注释）
    // if (wsManager.isConnected) {
    //   wsManager.sendMessage(userMessage.content, 'user')
    // }
    
    // 目前先模拟AI回复，后续WebSocket会自动处理AI回复
    setTimeout(() => {
      const aiMessage: MessageItem = {
        id: Date.now() + 1,
        type: 'ai',
        content: '我理解您的问题，让我为您详细解答...',
        timestamp: new Date(),
        sessionId: currentSession.value?.id
      }
      messages.value.push(aiMessage)
      
      nextTick(() => {
        scrollToBottom()
      })
    }, 1000)
  }
}

// 滚动到底部
const scrollToBottom = () => {
  if (scrollbarRef.value) {
    scrollbarRef.value.scrollTo({ top: scrollbarRef.value.scrollbarInstRef?.containerRef?.scrollHeight })
  }
}

// 处理滚动事件，实现向上滑动加载历史数据
const handleScroll = (e: Event) => {
  const target = e.target as HTMLElement
  
  // 当滚动到顶部附近时，加载更多历史消息
  if (target.scrollTop <= 100 && hasMoreMessages.value && !loading.value) {
    const oldScrollHeight = target.scrollHeight
    const oldScrollTop = target.scrollTop
    
    loadMessages(true).then(() => {
      // 加载完成后，保持滚动位置
      nextTick(() => {
        const newScrollHeight = target.scrollHeight
        target.scrollTop = oldScrollTop + (newScrollHeight - oldScrollHeight)
      })
    })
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
  // 清理旧的WebSocket连接
  cleanupWebSocket()
  
  currentSession.value = session
  showSessionDrawer.value = false
  
  // 重置分页状态
  currentPage.value = 1
  hasMoreMessages.value = true
  totalMessages.value = 0
  
  // 加载选中会话的消息记录
  loadMessages()
  
  // 初始化新的WebSocket连接（预留）
  // initWebSocket()
}

const toggleSessionDrawer = () => {
  showSessionDrawer.value = !showSessionDrawer.value
}

// WebSocket消息处理
const handleWebSocketMessage = (message: WebSocketMessage) => {
  if (message.type === 'message' && message.sessionId === currentSession.value?.id) {
    const newMessage: MessageItem = {
      id: message.messageId || Date.now(),
      type: message.messageType || 'ai',
      content: message.content,
      timestamp: new Date(message.timestamp),
      sessionId: message.sessionId
    }
    
    messages.value.push(newMessage)
    
    // 滚动到底部
    nextTick(() => {
      scrollToBottom()
    })
  }
}

// 初始化WebSocket连接（预留给后端WebSocket实现）
// eslint-disable-next-line @typescript-eslint/no-unused-vars
const initWebSocket = () => {
  if (currentSession.value?.id) {
    // 设置消息处理器
    wsManager.onMessage(handleWebSocketMessage)
    
    // 连接WebSocket
    wsManager.connect(currentSession.value.id)
  }
}

// 清理WebSocket连接
const cleanupWebSocket = () => {
  wsManager.offMessage(handleWebSocketMessage)
  wsManager.disconnect()
}

onMounted(() => {
  const id = route.params.id
  console.log('加载聊天界面:', id)
  
  // 如果有当前会话，则加载消息
  if (currentSession.value?.id) {
    loadMessages()
    // 初始化WebSocket连接（预留）
    // initWebSocket()
  }
})

// 组件卸载时清理WebSocket连接
onUnmounted(() => {
  cleanupWebSocket()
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
      <n-scrollbar ref="scrollbarRef" class="h-full" @scroll="handleScroll">
        <!-- 历史消息加载提示 -->
        <div v-if="loading && hasMoreMessages" class="flex justify-center py-4">
          <n-spin size="small">
            <template #description>
              <span class="text-sm text-gray-500 dark:text-gray-400">加载历史消息...</span>
            </template>
          </n-spin>
        </div>
        
        <!-- 没有更多历史消息提示 -->
        <div v-if="!hasMoreMessages && messages.length > 0" class="flex justify-center py-2">
          <span class="text-xs text-gray-400 dark:text-gray-500">没有更多历史消息了</span>
        </div>
        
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
