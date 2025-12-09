import { create } from 'zustand'
import { getCookie, setCookie, removeCookie } from '@/lib/cookies'
import { getUserInfoApi, type UserInfoResult, type UserVo } from '@/features/auth/api/auth'

const ACCESS_TOKEN = 'thisisjustarandomstring' // 保持和你之前的一致

interface AuthState {
  auth: {
    accessToken: string
    user: UserVo | null
    roles: string[]
    permissions: string[]

    // Actions
    setAccessToken: (accessToken: string) => void
    setUser: (user: UserVo | null) => void
    fetchUserInfo: () => Promise<UserInfoResult | null> // ✨ 新增：拉取用户信息
    reset: () => void
  }
}

export const useAuthStore = create<AuthState>()((set, get) => {
  // 初始化时从 Cookie 读取 Token
  const cookieState = getCookie(ACCESS_TOKEN)
  const initToken = cookieState ? JSON.parse(cookieState) : ''

  return {
    auth: {
      accessToken: initToken,
      user: null,
      roles: [],
      permissions: [],

      setAccessToken: (accessToken) =>
          set((state) => {
            setCookie(ACCESS_TOKEN, JSON.stringify(accessToken))
            return { ...state, auth: { ...state.auth, accessToken } }
          }),

      setUser: (user) =>
          set((state) => ({ ...state, auth: { ...state.auth, user } })),

      // ✨ 核心逻辑：调用 API 获取用户信息并存入 Store
      fetchUserInfo: async () => {
        try {
          const res = await getUserInfoApi()
          // res 结构是 { user, roles, permissions }
          set((state) => ({
            ...state,
            auth: {
              ...state.auth,
              user: res.user,
              roles: res.roles,
              permissions: res.permissions,
            },
          }))
          return res
        } catch (error) {
          console.error('获取用户信息失败', error)
          return null
        }
      },

      reset: () =>
          set((state) => {
            removeCookie(ACCESS_TOKEN)
            return {
              ...state,
              auth: {
                ...state.auth,
                user: null,
                accessToken: '',
                roles: [],
                permissions: []
              },
            }
          }),
    },
  }
})
