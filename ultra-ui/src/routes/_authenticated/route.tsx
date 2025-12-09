import { createFileRoute, redirect } from '@tanstack/react-router'
import { AuthenticatedLayout } from '@/components/layout/authenticated-layout'
import { useAuthStore } from '@/stores/auth-store'

export const Route = createFileRoute('/_authenticated')({
  beforeLoad: ({ location }) => {
    // 1. 获取 Token (根据你的 Store 结构)
    const token = useAuthStore.getState().auth.accessToken

    // 2. 如果没 Token (空字符串)，强制重定向
    if (!token) {
      throw redirect({
        to: '/sign-in', // 👈 注意：你的登录路由是 /sign-in
        search: {
          // 记录当前 URL，登录后跳回
          redirect: location.href,
        },
      })
    }
  },
  component: AuthenticatedLayout,
})
