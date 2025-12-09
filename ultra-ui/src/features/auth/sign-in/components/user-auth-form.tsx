import { useState } from 'react'
import { z } from 'zod'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { useNavigate } from '@tanstack/react-router'
import { Loader2 } from 'lucide-react'
import { toast } from 'sonner'
import { useTranslation } from 'react-i18next'
import { useAuthStore } from '@/stores/auth-store'
import { Button } from '@/components/ui/button'
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form'
import { Input } from '@/components/ui/input'
import { PasswordInput } from '@/components/password-input'
// 👇 引入刚才定义的 API
import { loginApi } from '@/features/auth/api/auth'
import { cn } from '@/lib/utils'

// 动态创建表单校验规则
const createFormSchema = (t: (key: string) => string) => z.object({
  username: z.string().min(1, t('auth.enterUsername')),
  password: z.string().min(1, t('auth.enterPassword')),
})

interface UserAuthFormProps extends React.HTMLAttributes<HTMLFormElement> {
  redirectTo?: string
}

export function UserAuthForm({ className, redirectTo, ...props }: UserAuthFormProps) {
  const { t } = useTranslation()
  const [isLoading, setIsLoading] = useState(false)
  const navigate = useNavigate()
  const { auth } = useAuthStore()

  const formSchema = createFormSchema(t)

  const form = useForm<z.infer<typeof formSchema>>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      username: '', // 👈 改为 username
      password: '',
    },
  })

  async function onSubmit(data: z.infer<typeof formSchema>) {
    setIsLoading(true)

    try {
      // 2. 调用真实后端接口
      // 注意：这里的 res 结构取决于你的 Axios 封装
      // 如果你封装了返回 R.data，那 res 可能就是 token 字符串
      const res = await loginApi(data)

      // 假设后端直接返回 token 字符串，或者 res.token
      // 请根据你后端实际返回调整这里
      const token = typeof res === 'string' ? res : (res as any).token || (res as any).data

      if (!token) {
        throw new Error('登录失败：未获取到 Token')
      }

      // 3. 存入 Store (持久化到 Cookie)
      auth.setAccessToken(token)

      // 4. 获取用户信息
      await auth.fetchUserInfo()

      toast.success(t('auth.loginSuccess'))

      // 5. 跳转
      // 如果 URL 里有 redirect 参数，就跳过去；否则去首页
      await navigate({ to: redirectTo || '/' })

    } catch (error: any) {
      console.error(error)
      // 错误提示
      toast.error(error.message || t('auth.loginFailed'))
    } finally {
      setIsLoading(false)
    }
  }

  return (
      <Form {...form}>
        <form
            onSubmit={form.handleSubmit(onSubmit)}
            className={cn('grid gap-3', className)}
            {...props}
        >
          {/* Username 字段 */}
          <FormField
              control={form.control}
              name='username' // 👈 记得改 name
              render={({ field }) => (
                  <FormItem>
                    <FormLabel>{t('auth.username')}</FormLabel>
                    <FormControl>
                      <Input placeholder='admin' {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
              )}
          />

          {/* Password 字段保持不变 */}
          <FormField
              control={form.control}
              name='password'
              render={({ field }) => (
                  <FormItem>
                    <FormLabel>{t('auth.password')}</FormLabel>
                    <FormControl>
                      <PasswordInput placeholder='******' {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
              )}
          />

          <Button className='mt-2' disabled={isLoading}>
            {isLoading && <Loader2 className='mr-2 h-4 w-4 animate-spin' />}
            {t('auth.signIn')}
          </Button>
        </form>
      </Form>
  )
}
