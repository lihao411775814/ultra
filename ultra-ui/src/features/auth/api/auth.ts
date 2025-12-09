import request from '@/utils/request'

// ==========================================
// 1. 类型定义 (Type Definitions)
// ==========================================

/**
 * 登录参数
 * 对应后端 LoginBody
 */
export interface LoginParams {
    username: string
    password: string
    // 如果后续加验证码，可在此扩展
    // code?: string
    // uuid?: string
}

/**
 * 用户基础信息对象
 * 对应后端 UserVo
 */
export interface UserVo {
    userId: number | string
    username: string
    nickName: string
    avatar?: string
    email?: string
    phonenumber?: string
    sex?: string
    createTime?: string
    remark?: string
}

/**
 * 获取用户信息返回结构
 * 对应后端 UserInfoVo (UserVo + roles + permissions)
 */
export interface UserInfoResult {
    user: UserVo
    roles: string[]
    permissions: string[]
}

// ==========================================
// 2. API 方法 (API Methods)
// ==========================================

/**
 * 登录接口
 * POST /login
 * @returns Token 字符串 (例如 "eyJhbGciOiJIUz...")
 */
export const loginApi = (data: LoginParams) => {
    // 泛型 <string> 表示后端 R<T> 中的 T 是 String 类型
    return request.post<string>('/login', data)
}

/**
 * 获取用户信息
 * GET /getInfo
 * @returns 包含用户对象、角色集合、权限集合
 */
export const getUserInfoApi = () => {
    return request.get<UserInfoResult>('/getInfo')
}

/**
 * 退出登录
 * POST /logout
 */
export const logoutApi = () => {
    return request.post<void>('/logout')
}
