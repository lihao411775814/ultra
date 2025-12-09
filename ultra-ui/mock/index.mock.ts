import { MockMethod } from 'vite-plugin-mock'
import Mock from 'mockjs'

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

export default [
  // 登录接口
  {
    url: '/api/login',
    method: 'post',
    timeout: 200,
    response: ({ body }: { body: { username: string; password: string } }) => {
      const { username, password } = body
      
      console.log('Mock: 收到登录请求', { username, password })

      // 查找用户
      const user = mockUsers.find(
        (u) => u.username === username && u.password === password
      )

      if (!user) {
        return {
          code: 500,
          msg: '用户名或密码错误',
          data: null,
        }
      }

      // 生成 token
      const token = generateToken()
      
      console.log('Mock: 登录成功，返回 token', token)

      return {
        code: 200,
        msg: '操作成功',
        data: token,
      }
    },
  },
  // 获取用户信息接口
  {
    url: '/api/getInfo',
    method: 'get',
    timeout: 200,
    response: ({ headers }: { headers: Record<string, string> }) => {
      // 从 headers 中获取 token（实际应该解析 token 获取用户信息）
      // 这里简化处理，直接返回第一个用户的信息
      const user = mockUsers[0]

      return {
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
      }
    },
  },
  // 退出登录接口
  {
    url: '/api/logout',
    method: 'post',
    timeout: 200,
    response: () => {
      return {
        code: 200,
        msg: '操作成功',
        data: null,
      }
    },
  },
] as MockMethod[]

