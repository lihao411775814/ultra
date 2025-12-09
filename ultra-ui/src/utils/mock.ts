import Mock from 'mockjs'
import axios from 'axios'
import type { AxiosRequestConfig, AxiosError } from 'axios'

// 模拟用户数据
const mockUsers = [
  {
    userId: 1,
    username: 'admin',
    password: 'admin123',
    nickName: '管理员',
    avatar: '',
    email: 'admin@example.com',
    phonenumber: '13800138000',
    sex: '0',
    roles: ['admin'],
    permissions: ['*:*:*'],
  },
  {
    userId: 2,
    username: 'user',
    password: 'user123',
    nickName: '普通用户',
    avatar: '',
    email: 'user@example.com',
    phonenumber: '13800138001',
    sex: '1',
    roles: ['user'],
    permissions: ['user:view'],
  },
]

// 生成模拟 token
function generateToken() {
  return Mock.Random.string('upper', 32) + '.' + Mock.Random.string('lower', 32) + '.' + Mock.Random.string('alphanumeric', 43)
}

// 存储 mock 请求信息
const mockRequests = new Map<string, any>()

// Mock 请求拦截器 - 标记需要 mock 的请求
export function mockRequestInterceptor(config: AxiosRequestConfig) {
  // 检查是否启用 mock：
  // 1. 仅在开发环境启用
  // 2. 可以通过环境变量 VITE_ENABLE_MOCK=false 来关闭
  const enableMock = import.meta.env.DEV && import.meta.env.VITE_ENABLE_MOCK !== 'false'
  
  if (!enableMock) {
    return config
  }

  // 获取完整 URL（包括 baseURL）
  const baseURL = config.baseURL || ''
  const url = config.url || ''
  const fullUrl = baseURL + url
  const method = (config.method || 'get').toLowerCase()

  // 检查是否是 mock 接口（支持 /api/login、/login 和完整 URL）
  const isLogin = (fullUrl.includes('/login') || url.includes('/login')) && method === 'post'
  const isGetInfo = (fullUrl.includes('/getInfo') || url.includes('/getInfo')) && method === 'get'
  const isLogout = (fullUrl.includes('/logout') || url.includes('/logout')) && method === 'post'

  if (isLogin || isGetInfo || isLogout) {
    console.log('🔵 Mock: 准备拦截请求', { baseURL, url, fullUrl, method })
    
    const requestId = `${Date.now()}-${Math.random()}`
    // 保存请求信息
    mockRequests.set(requestId, {
      url,
      baseURL,
      fullUrl,
      method,
      data: config.data,
      headers: config.headers,
      originalConfig: config,
    })
    // 在 config 上标记，用于响应拦截器识别
    ;(config as any).__mockRequestId = requestId
    ;(config as any).__isMockRequest = true
    
    // 设置自定义 adapter 来完全阻止请求发送
    const originalAdapter = config.adapter || axios.defaults.adapter
    config.adapter = () => {
      // 直接返回一个被拒绝的 Promise，这样响应拦截器可以捕获
      const mockError: any = new Error('Mock request intercepted')
      mockError.config = config
      mockError.isMockError = true
      return Promise.reject(mockError)
    }
  }

  return config
}

// Mock 响应拦截器 - 处理被标记的请求
export function mockResponseInterceptor(error: AxiosError | any) {
  // 检查是否启用 mock
  const enableMock = import.meta.env.DEV && import.meta.env.VITE_ENABLE_MOCK !== 'false'
  
  if (!enableMock) {
    return Promise.reject(error)
  }

  const config = error.config as any
  // 检查是否是 mock 请求（通过 __mockRequestId 或 isMockError 标记）
  if (!config || (!config.__mockRequestId && !error.isMockError)) {
    return Promise.reject(error)
  }

  const requestId = config.__mockRequestId
  const mockRequest = mockRequests.get(requestId)
  
  if (!mockRequest) {
    return Promise.reject(error)
  }

  mockRequests.delete(requestId) // 清理
  const { url, fullUrl, method, data } = mockRequest

  // 登录接口（支持 /api/login 和 /login）
  if ((fullUrl.includes('/login') || url.includes('/login')) && method === 'post') {
    console.log('🔵 Mock: 拦截登录请求', data)
    
    try {
      const { username, password } = typeof data === 'string' 
        ? JSON.parse(data) 
        : data || {}
      
      const user = mockUsers.find(
        (u) => u.username === username && u.password === password
      )

      if (!user) {
        const mockError: any = new Error('用户名或密码错误')
        mockError.response = {
          data: {
            code: 500,
            msg: '用户名或密码错误',
            data: null,
          },
          status: 200,
          statusText: 'OK',
          headers: {},
          config,
        }
        return Promise.reject(mockError)
      }

      const token = generateToken()
      console.log('✅ Mock: 登录成功，返回 token', token)

      return Promise.resolve({
        data: {
          code: 200,
          msg: '操作成功',
          data: token,
        },
        status: 200,
        statusText: 'OK',
        headers: {},
        config,
      } as any)
    } catch (e) {
      const mockError: any = new Error('请求参数错误')
      mockError.response = {
        data: {
          code: 500,
          msg: '请求参数错误',
          data: null,
        },
        status: 200,
        statusText: 'OK',
        headers: {},
        config,
      }
      return Promise.reject(mockError)
    }
  }

  // 获取用户信息接口（支持 /api/getInfo 和 /getInfo）
  if ((fullUrl.includes('/getInfo') || url.includes('/getInfo')) && method === 'get') {
    console.log('🔵 Mock: 拦截获取用户信息请求')
    
    const user = mockUsers[0] // 简化处理，返回第一个用户

    return Promise.resolve({
      data: {
        code: 200,
        msg: '操作成功',
        data: {
          user: {
            userId: user.userId,
            username: user.username,
            nickName: user.nickName,
            avatar: user.avatar,
            email: user.email,
            phonenumber: user.phonenumber,
            sex: user.sex,
            createTime: Mock.Random.datetime('yyyy-MM-dd HH:mm:ss'),
            remark: '',
          },
          roles: user.roles,
          permissions: user.permissions,
        },
      },
      status: 200,
      statusText: 'OK',
      headers: {},
      config,
    } as any)
  }

  // 退出登录接口（支持 /api/logout 和 /logout）
  if ((fullUrl.includes('/logout') || url.includes('/logout')) && method === 'post') {
    console.log('🔵 Mock: 拦截退出登录请求')
    
    return Promise.resolve({
      data: {
        code: 200,
        msg: '操作成功',
        data: null,
      },
      status: 200,
      statusText: 'OK',
      headers: {},
      config,
    } as any)
  }

  return Promise.reject(error)
}

