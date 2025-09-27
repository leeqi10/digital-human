import request from '@/utils/request/req'

// 数字人查询参数接口
export interface DigitalHumanQueryParams {
  pageNum?: number
  pageSize?: number
  name?: string
  avatar?: string
  description?: string
  personalityType?: string
  systemPrompt?: string
  voiceId?: string
  knowledgeIds?: number[]
  orderByColumn?: string
  isAsc?: string
}

// 数字人信息接口
export interface DigitalHumanVo {
  id: number
  userId: number
  name: string
  avatar: string
  description: string
  personalityType: string
  systemPrompt: string
  voiceId: string
  voiceName: string
  voiceType: string
  voiceConfig: string
  createTime: string
  updateTime: string
  remark: string
  knowledgeList: any[]
  knowledgeCount: number
}

// 分页查询结果接口
export interface TableDataInfo<T> {
  total: number
  rows: T[]
  code: number
  msg: string
}

/**
 * 查询数字人列表
 */
export function getDigitalHumanList(params: DigitalHumanQueryParams): Promise<TableDataInfo<DigitalHumanVo>> {
  return request({
    url: '/digital/list',
    method: 'get',
    params
  })
}

/**
 * 查询数字人详情
 */
export function getDigitalHumanDetail(id: number): Promise<DigitalHumanVo> {
  return request({
    url: `/digital/detail/${id}`,
    method: 'get'
  })
}

/**
 * 查询用户最近访问的数字人列表
 */
export function getRecentDigitalHumans(limit: number = 10): Promise<DigitalHumanVo[]> {
  return request({
    url: '/digital/recent',
    method: 'get',
    params: { limit }
  })
}

// 声音相关接口
export interface VoiceVo {
  id: string
  voiceName: string
  voiceType: string // 1: 预设音色, 2: 克隆音色
  remark?: string
  voiceConfig?: string
  sampleAudioUrl?: string
}

export interface VoiceUpdateReq {
  id: number
  voiceId: string
}

/**
 * 查询数字人声音详情
 */
export function getDigitalVoiceDetail(id: number): Promise<VoiceVo> {
  return request({
    url: `/digital/detail/voice/detail/${id}`,
    method: 'get'
  })
}

/**
 * 查询声音列表
 */
export function getVoiceList(): Promise<VoiceVo[]> {
  return request({
    url: '/digital/detail/voice/list',
    method: 'get'
  })
}

/**
 * 更新数字人声音设置
 */
export function updateDigitalVoice(data: VoiceUpdateReq): Promise<any> {
  return request({
    url: '/digital/detail/voice/update/digital',
    method: 'put',
    data
  })
}

// 会话相关接口
export interface ChatSessionVo {
  id: number
  userId: number
  sessionTitle: string
  sessionContent: string
  remark?: string
  createTime: string
  conversationId: string
}

export interface ChatSessionQueryParams {
  pageNum?: number
  pageSize?: number
  userId?: number
  sessionTitle?: string
  conversationId?: string
  orderByColumn?: string
  isAsc?: string
}

/**
 * 查询会话管理列表
 */
export function getChatSessionList(params: ChatSessionQueryParams): Promise<TableDataInfo<ChatSessionVo>> {
  return request({
    url: '/system/session/list',
    method: 'get',
    params
  })
}

/**
 * 获取会话管理详细信息
 */
export function getChatSessionDetail(id: number): Promise<ChatSessionVo> {
  return request({
    url: `/system/session/${id}`,
    method: 'get'
  })
}
