<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  NAvatar, 
  NButton, 
  NTabs, 
  NTabPane, 
  NIcon,
  NList,
  NListItem,
  NThing
} from 'naive-ui'
import { 
  Person as PersonIcon,
  Book as BookIcon,
  Settings as EditIcon,
  Play as PlayIcon
} from '@vicons/ionicons5'

const route = useRoute()
const router = useRouter()

// 数字人详情数据
const digitalHuman = ref({
  id: 1,
  name: '梁航男模 AI',
  avatar: '/src/assets/avatar.jpg',
  role: '过敏反应科 | 主任医师',
  specialty: '擅长方向:捉迷藏',
  certified: true,
  description: '专业的AI数字人助手，具有丰富的医学知识和经验'
})

const activeTab = ref('agentConfig')

const handleBack = () => {
  router.back()
}

const handleChatPreview = () => {
  // 跳转到聊天界面
  router.push(`/digital-human/chat/${digitalHuman.value.id}`)
}

const handleFeatureClick = (feature: string) => {
  console.log('点击功能:', feature)
}

const features = [
  {
    key: 'basicPersona',
    label: '基础人设',
    icon: PersonIcon,
    description: '配置数字人的基本信息'
  },
  {
    key: 'knowledge',
    label: '知识库',
    icon: BookIcon,
    description: '0份',
    badge: '0份'
  }
]

onMounted(() => {
  const id = route.params.id
  // 根据ID加载数字人详情数据
  console.log('加载数字人详情:', id)
})
</script>

<template>
  <div class="h-full bg-gray-50 dark:bg-[#1a1a1a]">
    <!-- 头部导航 -->
    <div class="bg-white dark:bg-[#25272d] shadow-sm border-b border-gray-200 dark:border-gray-700">
      <div class="flex items-center justify-between px-4 py-3">
        <div class="flex items-center space-x-4">
          <button 
            @click="handleBack"
            class="w-8 h-8 flex items-center justify-center text-gray-600 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700 rounded"
          >
            ←
          </button>
          <h1 class="text-lg font-semibold text-gray-900 dark:text-white">AI助理</h1>
        </div>
      </div>
    </div>
    <!-- 主要内容区域 -->
    <div class="flex-1 overflow-auto">
      <!-- 数字人信息卡片 -->
      <div class="relative">
        <!-- 背景图片 -->
        <div class="h-64 bg-gradient-to-br from-blue-400 to-purple-500 relative overflow-hidden">
          <div class="absolute inset-0 bg-black bg-opacity-20"></div>
          <div class="absolute top-4 left-4">
            <div class="bg-blue-500 text-white px-3 py-1 rounded-lg text-sm font-medium transform -rotate-12">
              AI助理
            </div>
          </div>
        </div>
        
        <!-- 信息卡片 -->
        <div class="bg-white dark:bg-[#25272d] mx-4 -mt-8 relative rounded-xl shadow-lg border border-gray-200 dark:border-gray-700">
          <div class="p-6">
            <div class="flex items-start justify-between">
              <div class="flex items-center space-x-4">
                <n-avatar 
                  :src="digitalHuman.avatar" 
                  size="large" 
                  round
                  class="border-4 border-white dark:border-gray-700"
                />
                <div>
                  <div class="flex items-center space-x-2 mb-1">
                    <h2 class="text-xl font-bold text-gray-900 dark:text-white">
                      {{ digitalHuman.name }}
                    </h2>
                    <span class="bg-blue-100 dark:bg-blue-900 text-blue-800 dark:text-blue-200 px-2 py-1 rounded-full text-xs font-medium">
                      AI
                    </span>
                  </div>
                  <p class="text-blue-600 dark:text-blue-400 font-medium mb-1">
                    {{ digitalHuman.role }}
                  </p>
                  <p class="text-sm text-gray-600 dark:text-gray-300">
                    {{ digitalHuman.specialty }}
                  </p>
                </div>
              </div>
              
              <n-button 
                type="primary" 
                size="medium"
                @click="handleChatPreview"
              >
                对话预览
              </n-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 功能列表 -->
      <div class="p-4">
        <n-list>
          <n-list-item 
            v-for="feature in features" 
            :key="feature.key"
            class="cursor-pointer hover:bg-gray-50 dark:hover:bg-gray-800 rounded-lg p-4 mb-2"
            @click="handleFeatureClick(feature.key)"
          >
            <n-thing>
              <template #prefix>
                <n-icon :size="24" :color="feature.key === 'dataAnnotation' ? '#10b981' : '#3b82f6'">
                  <component :is="feature.icon" />
                </n-icon>
              </template>
              <template #header>
                <div class="flex items-center justify-between">
                  <span class="font-medium text-gray-900 dark:text-white">{{ feature.label }}</span>
                  <span v-if="feature.badge" class="text-sm text-gray-500 dark:text-gray-400">
                    {{ feature.badge }}
                  </span>
                </div>
              </template>
            </n-thing>
          </n-list-item>
        </n-list>
      </div>
    </div>
  </div>
</template>

<style scoped>
.n-list-item {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  transition: all 0.2s;
}

.dark .n-list-item {
  border-color: #374151;
}

.n-list-item:hover {
  border-color: #3b82f6;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.1);
}
</style>
