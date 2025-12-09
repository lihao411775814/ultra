# 国际化和 Mock 数据使用说明

## 国际化功能

### 功能说明
项目已集成 i18next 和 react-i18next，支持中文和英文两种语言切换。

### 使用方法

1. **切换语言**
   - 在登录页面右上角有语言切换按钮
   - 在主界面 Header 右侧有语言切换按钮（地球图标）
   - 在已登录状态下，也可以点击侧边栏底部的用户头像，在下拉菜单中选择语言

2. **添加新的翻译文本**
   - 在 `src/i18n/locales/zh-CN.json` 中添加中文翻译
   - 在 `src/i18n/locales/en-US.json` 中添加英文翻译
   - 在组件中使用 `useTranslation` hook：
   ```tsx
   import { useTranslation } from 'react-i18next'
   
   function MyComponent() {
     const { t } = useTranslation()
     return <div>{t('common.confirm')}</div>
   }
   ```

3. **语言持久化**
   - 用户选择的语言会保存在 localStorage 中，刷新页面后仍然保持

## Mock 数据功能

### 功能说明
项目已集成 mockjs 和 vite-plugin-mock，在开发环境下可以模拟后端接口，无需启动后端服务即可进行前端开发。

### 测试账号

- **管理员账号**
  - 用户名: `admin`
  - 密码: `admin123`

- **普通用户账号**
  - 用户名: `user`
  - 密码: `user123`

### Mock 接口列表

1. **登录接口** - `POST /api/login`
   - 请求参数: `{ username: string, password: string }`
   - 返回: `{ code: 200, msg: string, data: string }` (data 为 token)

2. **获取用户信息** - `GET /api/getInfo`
   - 需要 Authorization header: `Bearer {token}`
   - 返回: `{ code: 200, msg: string, data: { user, roles, permissions } }`

3. **退出登录** - `POST /api/logout`
   - 返回: `{ code: 200, msg: string, data: null }`

### 配置说明

- Mock 配置位于 `src/utils/mock.ts`
- 仅在开发环境（`import.meta.env.DEV`）下启用
- 生产环境会自动禁用，使用真实后端接口

### 如何关闭 Mock

有几种方式可以关闭 Mock：

1. **通过环境变量关闭（推荐）**
   
   在项目根目录创建 `.env` 文件（或修改现有的），添加：
   ```bash
   VITE_ENABLE_MOCK=false
   ```
   
   然后重启开发服务器。

2. **修改代码关闭**
   
   编辑 `src/utils/mock.ts` 文件，将：
   ```typescript
   const enableMock = import.meta.env.DEV && import.meta.env.VITE_ENABLE_MOCK !== 'false'
   ```
   
   改为：
   ```typescript
   const enableMock = false
   ```

3. **生产环境自动关闭**
   
   Mock 只在开发环境（`pnpm dev`）下生效，生产环境构建（`pnpm build`）时会自动禁用。

### 添加新的 Mock 接口

在 `src/utils/mock.ts` 中添加新的接口配置：

```typescript
// 在 mockRequestInterceptor 函数中添加新的接口判断
const isYourEndpoint = (fullUrl.includes('/api/your-endpoint') || url.includes('/your-endpoint')) && method === 'post'

if (isLogin || isGetInfo || isLogout || isYourEndpoint) {
  // ... mock 逻辑
}

// 在 mockResponseInterceptor 函数中添加响应处理
if ((fullUrl.includes('/your-endpoint') || url.includes('/your-endpoint')) && method === 'post') {
  // 返回模拟数据
  return Promise.resolve({
    data: {
      code: 200,
      msg: '操作成功',
      data: { /* 你的数据 */ }
    },
    status: 200,
    statusText: 'OK',
    headers: {},
    config,
  } as any)
}
```

### 添加新的 Mock 接口

在 `src/mock/index.ts` 中添加新的接口配置：

```typescript
{
  url: '/api/your-endpoint',
  method: 'post',
  timeout: 200,
  response: ({ body }) => {
    return {
      code: 200,
      msg: '操作成功',
      data: { /* 你的数据 */ }
    }
  },
}
```

### 注意事项

- Mock 数据仅在开发环境生效
- 如果后端服务已启动，Vite 的代理配置会优先转发到真实后端
- 如需强制使用 Mock，可以临时注释掉 `vite.config.ts` 中的 proxy 配置

