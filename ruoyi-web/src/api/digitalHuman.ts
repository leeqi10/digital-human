import request from '@/utils/request/req'

// 数字人查询参数接口
export interface DigitalHumanQueryParams {
  pageNum?: number
  pageSize?: number
  name?: string
  role?: string
  expertise?: string
  isPublic?: string
  status?: string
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
  expertise: string
  role: string
  systemPrompt: string
  voiceId: string
  voiceName: string
  voiceType: string
  voiceConfig: string
  isPublic: string
  status: string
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
