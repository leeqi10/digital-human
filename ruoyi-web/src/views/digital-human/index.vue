<script setup lang="ts">
import { ref } from 'vue'
import { NAvatar, NCard, NButton, NTabs, NTabPane } from 'naive-ui'
import { useRouter } from 'vue-router'

const router = useRouter()

// 数字人数据
const digitalHumans = ref([
  {
    id: 1,
    name: '徐医明',
    avatar: '/src/assets/avatar.jpg',
    specialty: '妇产科 | 主治医师',
    expertise: '擅长妇产科相关知识',
    certified: true
  },
  {
    id: 2,
    name: '孙悦',
    avatar: '/src/assets/avatar.jpg',
    specialty: '妇产科 | 主任医师',
    expertise: '擅长妇产科相关诊断',
    certified: true
  },
  {
    id: 3,
    name: '李春霖',
    avatar: '/src/assets/avatar.jpg',
    specialty: '外科 | 主治医师',
    expertise: '擅长外科手术',
    certified: true
  },
  {
    id: 4,
    name: '胡医师',
    avatar: '/src/assets/avatar.jpg',
    specialty: '眼科 | 医士',
    expertise: '擅长眼科检查',
    certified: true
  }
])

const activeTab = ref('recent')

const handleExport = (id: number) => {
  const human = digitalHumans.value.find(h => h.id === id)
  if (human) {
    console.log('导出数字人:', human.name)
    // 这里可以添加导出逻辑
  }
}

const handleCardClick = (id: number) => {
  console.log('点击数字人卡片，ID:', id)
  router.push(`/digital-human/detail/${id}`)
}

const tabOptions = [
  { label: '最近', key: 'recent' },
  { label: '市场', key: 'market' }
]

// 简单的科室图标（占位），可按需替换为真正的 SVG
const getDeptEmoji = (specialty: string) => {
  if (!specialty) return '🧭'
  if (specialty.includes('妇产')) return '🩺'
  if (specialty.includes('外科')) return '🏥'
  if (specialty.includes('眼科')) return '👁️'
  return '🤖'
}
</script>

<template>
  <div class="h-full bg-gray-50 dark:bg-[#1a1a1a]">
    <!-- 头部导航 -->
    <div class="bg-white dark:bg-[#25272d] shadow-sm border border-gray-300 dark:border-gray-600 rounded-lg mx-4 mt-4">
      <div class="flex items-center justify-between px-4 py-3">
        <div class="flex items-center space-x-4">
          <div class="flex items-center space-x-2">
            <div class="w-6 h-6 bg-blue-500 rounded flex items-center justify-center">
              <span class="text-white text-sm font-bold">AI</span>
            </div>
          </div>
          <n-tabs v-model:value="activeTab" type="line" size="small" class="tabs-wrapper">
            <n-tab-pane 
              v-for="tab in tabOptions" 
              :key="tab.key" 
              :tab="tab.label" 
              :name="tab.key"
            />
          </n-tabs>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="flex-1 overflow-auto p-4">
      <div class="w-full space-y-4">
        <n-card 
          v-for="human in digitalHumans" 
          :key="human.id"
          class="hover:shadow-lg transition-shadow duration-300 cursor-pointer"
          @click="handleCardClick(human.id)"
        >
          <div class="flex items-center space-x-4">
            <!-- 头像 -->
            <n-avatar 
              :src="human.avatar" 
              size="large" 
              round
              class="flex-shrink-0"
            />
            
            <!-- 信息区域 -->
            <div class="flex-1 min-w-0">
              <div class="flex items-center space-x-2 mb-1">
                <h3 class="text-lg font-semibold text-gray-900 dark:text-white truncate">
                  {{ human.name }}
                </h3>
                <span v-if="human.certified" class="text-xs text-gray-400">已认证</span>
              </div>
              
              <div class="flex items-center gap-2 mb-1">
                <div class="w-8 h-8 rounded-full bg-gray-100 dark:bg-[#2c2f35] flex items-center justify-center text-base">
                  {{ getDeptEmoji(human.specialty) }}
                </div>
                <p class="text-sm text-blue-600 dark:text-blue-400 font-medium">
                  {{ human.specialty }}
                </p>
              </div>
              
              <p class="text-sm text-gray-600 dark:text-gray-300 truncate">
                {{ human.expertise }}
              </p>
            </div>
            
            <!-- 导出按钮 -->
            <div class="flex-shrink-0">
              <n-button 
                type="success" 
                size="small"
                strong
                round
                @click.stop="handleExport(human.id)"
              >
                导出
              </n-button>
            </div>
          </div>
        </n-card>
      </div>
    </div>

  </div>
</template>

<style scoped>
.n-card {
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.dark .n-card {
  border-color: #374151;
}

.n-card:hover {
  border-color: #3b82f6;
}

/* tabs 样式微调为绿色下划线与激活色 */
.tabs-wrapper {
  --n-bar-color: #22c55e;
  --n-tab-text-color-active: #16a34a;
  --n-tab-text-color: #6b7280;
}
</style>
