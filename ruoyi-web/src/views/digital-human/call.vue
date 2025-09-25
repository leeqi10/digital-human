<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  NAvatar, 
  NIcon
} from 'naive-ui'
import { 
  Close as CloseIcon,
  Chatbubbles as ChatIcon,
  MicOff as MicOffIcon,
  Call as CallIcon,
  Mic as MicIcon
} from '@vicons/ionicons5'

const route = useRoute()
const router = useRouter()

// 数字人信息
const digitalHuman = ref({
  id: 1,
  name: '王法老师',
  avatar: '/src/assets/avatar.jpg',
  activity: '老师坐在办公室的转椅上,认真地在笔记本电脑上敲击键盘,偶尔抬头看向窗外,表情专注。'
})

const isMuted = ref(true)
const isRecording = ref(false)
const isSpeaking = ref(true)

const handleClose = () => {
  router.back()
}

const handleEndCall = () => {
  router.back()
}

const handleToggleMute = () => {
  isMuted.value = !isMuted.value
}

const handlePushToTalk = () => {
  isRecording.value = !isRecording.value
}

const handleChat = () => {
  router.push(`/digital-human/chat/${digitalHuman.value.id}`)
}

onMounted(() => {
  const id = route.params.id
  console.log('加载通话界面:', id)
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
      <div class="mb-6">
        <n-avatar 
          :src="digitalHuman.avatar" 
          :size="120" 
          round
          class="border-4 border-white border-opacity-30"
        />
      </div>

      <!-- 活动描述 -->
      <div class="text-center mb-8 max-w-md">
        <p class="text-white text-opacity-90 leading-relaxed">
          {{ digitalHuman.activity }}
        </p>
      </div>

      <!-- 活动指示器 -->
      <div class="flex space-x-2 mb-12">
        <div 
          v-for="i in 5" 
          :key="i"
          class="w-2 h-2 bg-white rounded-full"
          :class="isSpeaking ? 'bg-opacity-100' : 'bg-opacity-30'"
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
        >
          <n-icon size="20"><ChatIcon /></n-icon>
        </button>
        
        <button 
          @click="handleToggleMute"
          :class="isMuted ? 'bg-white bg-opacity-20' : 'bg-red-500'"
          class="w-12 h-12 rounded-full flex items-center justify-center hover:bg-opacity-30 transition-all"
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
          :class="isRecording ? 'bg-red-500' : 'bg-gradient-to-r from-blue-500 to-purple-600'"
          class="flex-1 max-w-xs h-14 rounded-2xl flex items-center justify-center space-x-2 font-medium hover:opacity-90 transition-all shadow-lg"
        >
          <n-icon size="20" color="white">
            <MicIcon />
          </n-icon>
          <span>{{ isRecording ? '松开结束' : '按住说话' }}</span>
        </button>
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
