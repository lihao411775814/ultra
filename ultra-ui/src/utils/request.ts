import axios, { type AxiosInstance, type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { toast } from 'sonner'
import { useAuthStore } from '@/stores/auth-store'
import { removeCookie } from '@/lib/cookies'
import { mockRequestInterceptor, mockResponseInterceptor } from './mock'

// 定义后端统一返回格式 R<T>
// 根据你的后端 BaseController/R 类调整，若依通常是 code: 200
interface ApiResponse<T = any> {
    code: number
    msg: string
    data: T
}

// 创建 axios 实例
const service: AxiosInstance = axios.create({
    // 这里的 '/api' 是为了配合 Vite 代理，稍后我们在 vite.config.ts 里配置
    baseURL: import.meta.env.VITE_API_URL || '/api',
    timeout: 10000, // 请求超时时间
    headers: { 'Content-Type': 'application/json;charset=utf-8' }
})

// ----------------------------------------------------------------------
// 📝 请求拦截器：Mock 拦截（开发环境）和自动携带 Token
// ----------------------------------------------------------------------
service.interceptors.request.use(
    (config) => {
        // 开发环境：标记需要 mock 的请求
        if (import.meta.env.DEV) {
            config = mockRequestInterceptor(config)
        }

        // 从 Zustand Store 中直接获取 Token (无需 Hook，可以在组件外使用)
        const token = useAuthStore.getState().auth.accessToken

        // 如果有 Token，则放入请求头
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`
        }

        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)

// --- 响应拦截器 ---
service.interceptors.response.use(
    (response: AxiosResponse<ApiResponse>) => {
        const res = response.data
        // 1. 成功逻辑 (若依默认 code: 200)
        if (res.code === 200) {
            return res.data as any
        }
        // 2. 业务逻辑错误
        toast.error(res.msg || '系统未知错误')
        return Promise.reject(new Error(res.msg || 'Error'))
    },
    async (error) => {
        // 开发环境：先尝试 mock 响应拦截
        if (import.meta.env.DEV) {
            try {
                const mockResponse = await mockResponseInterceptor(error)
                if (mockResponse) {
                    // 如果返回了 mock 响应，处理它
                    const res = mockResponse.data
                    if (res.code === 200) {
                        return res.data as any
                    }
                    toast.error(res.msg || '系统未知错误')
                    return Promise.reject(new Error(res.msg || 'Error'))
                }
            } catch (mockError: any) {
                // 如果 mock 返回了错误响应，处理它
                if (mockError.response?.data) {
                    const res = mockError.response.data
                    if (res.code === 200) {
                        return res.data as any
                    }
                    toast.error(res.msg || '系统未知错误')
                    return Promise.reject(new Error(res.msg || 'Error'))
                }
            }
        }
        // 👇👇👇 重点修改这里 👇👇👇
        const { response } = error

        // 情况 A: 服务器返回了结果，但状态码是 4xx, 5xx
        if (response) {
            switch (response.status) {
                case 401:
                    toast.error('登录状态已过期，请重新登录')
                    useAuthStore.getState().auth.reset()
                    // 避免无限刷新，建议让路由守卫去处理跳转，或者用 debounce
                    setTimeout(() => window.location.reload(), 1500)
                    break
                case 403:
                    toast.error('拒绝访问：没有权限')
                    break
                case 404:
                    toast.error('请求的接口不存在')
                    break
                case 500:
                    toast.error('服务器内部错误，请联系管理员')
                    break
                case 502:
                case 504:
                    toast.error('网关错误或服务未启动')
                    break
                default:
                    toast.error(response.data?.msg || `连接错误: ${response.status}`)
            }
        }
        // 情况 B: 服务器完全没反应 (后端没启动、跨域被拦、断网)
        else if (error.message.includes('Network Error')) {
            toast.error('无法连接到服务器，请检查后端服务是否启动')
        }
        // 情况 C: 请求超时
        else if (error.message.includes('timeout')) {
            toast.error('请求超时，服务器响应过慢')
        }
        // 其他未知错误
        else {
            toast.error(error.message || '网络连接异常')
        }

        return Promise.reject(error)
    }
)
export default service
