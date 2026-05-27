# Project Template — React Enterprise Frontend

Tài liệu này mô tả đầy đủ cấu trúc, công nghệ và các pattern được sử dụng trong project này. Dùng làm blueprint để khởi tạo các project React enterprise có cùng kiến trúc.

---

## Mục lục

1. [Tech Stack](#1-tech-stack)
2. [Khởi tạo project](#2-khởi-tạo-project)
3. [Cấu trúc thư mục](#3-cấu-trúc-thư-mục)
4. [Cấu hình file](#4-cấu-hình-file)
5. [Kiến trúc ứng dụng](#5-kiến-trúc-ứng-dụng)
6. [Các pattern quan trọng](#6-các-pattern-quan-trọng)
7. [Quy ước đặt tên & coding style](#7-quy-ước-đặt-tên--coding-style)
8. [Checklist khởi tạo project mới](#8-checklist-khởi-tạo-project-mới)

---

## 1. Tech Stack

### Core Framework
| Thư viện | Phiên bản | Mục đích |
|---|---|---|
| React | ^18.2.0 | UI framework |
| TypeScript | ^5.4.3 | Type safety |
| Vite | ^5.2.7 | Build tool (dùng SWC transpiler) |

### Routing
| Thư viện | Phiên bản | Ghi chú |
|---|---|---|
| @tanstack/react-router | ^1.24.0 | File-based routing, type-safe |
| @tanstack/router-vite-plugin | ^1.24.1 | Auto-generate routeTree.gen.ts |

### Data Fetching & State
| Thư viện | Phiên bản | Mục đích |
|---|---|---|
| @tanstack/react-query | ^5.28.9 | Server state, caching |
| zustand | ^4.5.2 | Client state (dự phòng) |
| axios | ^1.6.8 | HTTP client |

### UI Components
| Thư viện | Phiên bản | Mục đích |
|---|---|---|
| antd | ^5.18.3 | Component library chính |
| @ant-design/icons | ^5.3.7 | Icon set |
| @ant-design/pro-components | ^2.7.10 | ProLayout, ProTable |
| react-toastify | ^10.0.5 | Notifications / Toast |
| apexcharts + react-apexcharts | ^3.50.0 | Charts / Dashboard |

### Real-time
| Thư viện | Phiên bản | Mục đích |
|---|---|---|
| socket.io-client | ^4.7.5 | WebSocket (Socket.io) |

### Styling
| Thư viện | Phiên bản | Mục đích |
|---|---|---|
| tailwindcss | ^3.4.3 | Utility CSS |
| sass | ^1.77.6 | SCSS support |
| postcss + autoprefixer | ^8.4.38 / ^10.4.19 | CSS post-processing |
| tailwindcss-font-inter | ^3.0.1 | Inter font integration |

### Internationalization
| Thư viện | Phiên bản | Mục đích |
|---|---|---|
| i18next | ^23.10.1 | i18n engine |
| react-i18next | ^14.1.0 | React binding |

### Utilities
| Thư viện | Phiên bản | Mục đích |
|---|---|---|
| dayjs | ^1.11.11 | Date manipulation |
| lodash | ^4.17.21 | Utility functions |
| zod | ^3.22.4 | Schema validation |
| howler | ^2.2.4 | Audio playback |
| xlsx | ^0.18.5 | Excel export |
| nprogress | ^0.2.0 | Route transition progress bar |
| react-virtuoso | ^4.10.1 | Virtual scroll |
| react-infinite-scroll-component | ^6.1.0 | Infinite scroll |
| rc-virtual-list | ^3.14.5 | Virtual list (Ant Design) |

### Dev Tools & Code Quality
| Thư viện | Phiên bản | Mục đích |
|---|---|---|
| eslint | ^8.57.0 | Linting |
| prettier | 3.3.2 | Code formatting |
| husky | ^9.0.11 | Git hooks |
| @commitlint/cli | ^19.2.1 | Commit message lint |
| lint-staged | ^15.2.2 | Pre-commit hooks |
| tsc-files | ^1.1.4 | Type-check staged files |
| @cspell/eslint-plugin | ^8.6.1 | Spell checking |
| eslint-plugin-simple-import-sort | ^12.0.0 | Import order |

---

## 2. Khởi tạo project

### Bước 1 — Tạo project Vite với React + TypeScript

```bash
npm create vite@latest <project-name> -- --template react-ts
cd <project-name>
```

### Bước 2 — Cài dependencies

```bash
# Core
npm install @tanstack/react-router @tanstack/react-query axios zustand

# UI
npm install antd @ant-design/icons @ant-design/pro-components react-toastify

# Styling
npm install tailwindcss postcss autoprefixer sass tailwindcss-font-inter
npx tailwindcss init -p

# Real-time
npm install socket.io-client

# i18n
npm install i18next react-i18next

# Utilities
npm install dayjs lodash zod nprogress react-virtuoso react-infinite-scroll-component xlsx howler

# Dev tools
npm install -D @tanstack/router-vite-plugin @tanstack/react-query-devtools @tanstack/router-devtools
npm install -D @vitejs/plugin-react-swc vite-tsconfig-paths vite-plugin-eslint
npm install -D typescript @types/react @types/react-dom @types/node @types/lodash @types/howler @types/nprogress
npm install -D eslint @typescript-eslint/eslint-plugin @typescript-eslint/parser
npm install -D eslint-plugin-react-hooks eslint-plugin-react-refresh eslint-plugin-prettier eslint-config-prettier
npm install -D @cspell/eslint-plugin eslint-plugin-simple-import-sort eslint-import-resolver-alias
npm install -D prettier husky @commitlint/cli @commitlint/config-conventional lint-staged tsc-files
npm install -D axios-mock-adapter apexcharts react-apexcharts rc-virtual-list
```

### Bước 3 — Khởi tạo Husky

```bash
npx husky init
```

---

## 3. Cấu trúc thư mục

```
<project-name>/
├── public/
├── src/
│   ├── main.tsx                   # Entry point
│   ├── App.tsx                    # Root component (theme, providers, router)
│   ├── App.scss
│   ├── index.css
│   ├── vite-env.d.ts
│   ├── routeTree.gen.ts           # Auto-generated bởi TanStack Router plugin
│   │
│   ├── api/                       # API integration layer
│   │   ├── auth.ts
│   │   ├── common.ts
│   │   └── <feature>.ts           # Mỗi feature 1 file
│   │
│   ├── assets/
│   │   ├── icon/
│   │   └── logo.png
│   │
│   ├── components/
│   │   ├── atoms/                 # Atomic components (button, modal, icon...)
│   │   │   ├── icon/              # Custom SVG icon components
│   │   │   ├── CustomButton.tsx
│   │   │   ├── CustomPagination.tsx
│   │   │   ├── ModalConfirm.tsx
│   │   │   └── ...
│   │   ├── templates/             # Feature-level components
│   │   │   ├── auth/
│   │   │   ├── dashboard/
│   │   │   └── <feature>/
│   │   └── Loading/
│   │       └── index.tsx
│   │
│   ├── constants/
│   │   ├── api.ts                 # API endpoint constants
│   │   ├── environment.ts         # import.meta.env wrappers
│   │   ├── global.ts              # Global constants
│   │   ├── path.ts                # Route path constants
│   │   ├── query.ts               # React Query key constants
│   │   ├── regex.ts               # Regex patterns
│   │   └── index.ts               # Re-export all
│   │
│   ├── contexts/
│   │   ├── ApplicationContext.tsx # Global UI state
│   │   ├── AuthContext.tsx        # Auth state
│   │   ├── ErrorLoggerContext.tsx
│   │   ├── I18nextContext.tsx
│   │   ├── ReactQueryContext.tsx
│   │   ├── RouterContext.tsx
│   │   └── SocketContext.tsx      # WebSocket state
│   │
│   ├── hooks/
│   │   ├── auth/
│   │   │   ├── useAuth.ts
│   │   │   └── useLogin.ts
│   │   ├── useApplication.tsx
│   │   ├── useMutationForApp.ts
│   │   └── use<Feature>.ts        # Feature-specific hooks
│   │
│   ├── layouts/
│   │   ├── MainLayout.tsx         # ProLayout wrapper (protected)
│   │   └── Header.tsx
│   │
│   ├── lib/
│   │   ├── axios.ts               # Axios instance + interceptors
│   │   ├── query-client.ts        # React Query client setup
│   │   ├── router.ts              # TanStack Router instance
│   │   └── i18n/
│   │       ├── index.ts
│   │       └── resources/
│   │           ├── en.json
│   │           └── jp.json        # Thêm locale tùy project
│   │
│   ├── pages/                     # Page components (tương ứng routes)
│   │   ├── Auth/Login/
│   │   ├── Dashboard/
│   │   ├── ErrorBoundary/
│   │   ├── NotFound/
│   │   └── <Feature>/
│   │
│   ├── routes/                    # TanStack Router file-based routes
│   │   ├── __root.tsx             # Root route với auth context
│   │   ├── _authenticated.tsx     # Protected layout route
│   │   ├── login.tsx
│   │   └── _authenticated/
│   │       ├── index.tsx          # Home (/)
│   │       └── <feature>/
│   │           └── index.lazy.tsx # Lazy-loaded route
│   │
│   ├── scss/
│   │   └── index.scss             # Global SCSS (auto-imported qua Vite)
│   │
│   ├── types/
│   │   ├── api/                   # API request/response types
│   │   │   ├── auth.ts
│   │   │   ├── common.ts
│   │   │   └── <feature>.ts
│   │   ├── models/                # Domain models & enums
│   │   │   ├── auth.ts
│   │   │   ├── common.ts
│   │   │   └── <feature>.ts
│   │   └── lib/
│   │       ├── i18n.ts            # i18next type augmentation
│   │       └── index.ts
│   │
│   └── utils/
│       ├── formatting.ts          # Data formatting helpers
│       ├── helpers.ts             # General utility functions
│       └── validationRules.ts     # Zod / Ant Design form validation
│
├── .eslintrc.cjs
├── .prettierrc
├── .prettierignore
├── .commitlintrc.cjs
├── .gitignore
├── .husky/
│   └── pre-commit
├── dictionaries.txt               # CSpell custom dictionary
├── env.example
├── index.html
├── package.json
├── postcss.config.js
├── tailwind.config.js
├── tsconfig.json
├── tsconfig.node.json
└── vite.config.ts
```

---

## 4. Cấu hình file

### `vite.config.ts`

```typescript
import { TanStackRouterVite } from '@tanstack/router-vite-plugin'
import react from '@vitejs/plugin-react-swc'
import path from 'path'
import { defineConfig } from 'vite'
import eslint from 'vite-plugin-eslint'
import tsconfigPaths from 'vite-tsconfig-paths'

export default defineConfig({
  plugins: [
    TanStackRouterVite(),
    react(),
    tsconfigPaths(),
    eslint({ failOnError: false }),
  ],
  resolve: {
    alias: { '@': path.resolve(__dirname, './src') },
  },
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: `@use "@/scss/index.scss" as *;`,
      },
    },
  },
})
```

### `tsconfig.json`

```json
{
  "compilerOptions": {
    "target": "ES2020",
    "lib": ["ES2020", "DOM", "DOM.Iterable"],
    "module": "ESNext",
    "jsx": "react-jsx",
    "moduleResolution": "bundler",
    "strict": true,
    "baseUrl": ".",
    "paths": { "@/*": ["src/*"] },
    "skipLibCheck": true,
    "allowImportingTsExtensions": true,
    "resolveJsonModule": true,
    "isolatedModules": true,
    "noEmit": true,
    "noUnusedLocals": true,
    "noUnusedParameters": true,
    "noFallthroughCasesInSwitch": true
  },
  "include": ["src"],
  "references": [{ "path": "./tsconfig.node.json" }]
}
```

### `tailwind.config.js`

```javascript
/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        primary: '#0074F6',
        secondary: '#6B7280',
        success: '#22C55E',
        warning: '#F59E0B',
        danger: '#EF4444',
        info: '#3B82F6',
        // Thêm màu brand tùy project
      },
    },
  },
  plugins: [
    require('tailwindcss-font-inter'),
    // Plugin scrollbar tùy chỉnh
    function ({ addUtilities }) {
      addUtilities({
        '.scrollbar-thin': {
          'scrollbar-width': 'thin',
        },
        '.scrollbar-hide': {
          '-ms-overflow-style': 'none',
          'scrollbar-width': 'none',
          '&::-webkit-scrollbar': { display: 'none' },
        },
      })
    },
  ],
}
```

### `.eslintrc.cjs`

```javascript
module.exports = {
  root: true,
  env: { browser: true, es2020: true },
  extends: [
    'eslint:recommended',
    'plugin:@typescript-eslint/recommended',
    'plugin:react-hooks/recommended',
    'plugin:prettier/recommended',
  ],
  ignorePatterns: ['dist', '.eslintrc.cjs', 'src/routeTree.gen.ts'],
  parser: '@typescript-eslint/parser',
  plugins: [
    'react-refresh',
    '@cspell',
    'simple-import-sort',
    '@tanstack/query',
  ],
  rules: {
    'react-refresh/only-export-components': ['warn', { allowConstantExport: true }],
    'no-console': 'warn',
    'no-eval': 'error',
    '@typescript-eslint/no-unused-vars': 'warn',
    'react/react-in-jsx-scope': 'off',
    'simple-import-sort/imports': 'error',
    'simple-import-sort/exports': 'error',
    '@cspell/spellchecker': ['warn', { cspell: { words: [] } }],
  },
  settings: {
    'import/resolver': {
      alias: { map: [['@', './src']], extensions: ['.ts', '.tsx', '.js', '.jsx'] },
    },
  },
}
```

### `.prettierrc`

```json
{
  "semi": false,
  "singleQuote": true,
  "trailingComma": "all",
  "printWidth": 100,
  "tabWidth": 2,
  "bracketSpacing": true,
  "arrowParens": "always"
}
```

### `.commitlintrc.cjs`

```javascript
module.exports = {
  extends: ['@commitlint/config-conventional'],
}
```

### `package.json` — scripts & lint-staged

```json
{
  "scripts": {
    "dev": "vite",
    "build": "tsc && vite build",
    "lint": "eslint . --ext ts,tsx --report-unused-disable-directives --max-warnings 0",
    "preview": "vite preview",
    "check-ts": "tsc --noEmit",
    "check-format": "prettier --check .",
    "format": "prettier --write ."
  },
  "lint-staged": {
    "*.{ts,tsx}": ["tsc-files --noEmit"],
    "*.{js,ts,jsx,tsx}": ["eslint --fix", "prettier --write"],
    "*.md": ["prettier --write"]
  }
}
```

### `.husky/pre-commit`

```bash
npx lint-staged
```

### `env.example`

```
VITE_APP_URL=https://your-domain.com
VITE_API_ENDPOINT=https://your-domain.com/api/v1
VITE_SOCKET_ENDPOINT=https://your-domain.com
VITE_SOCKET_PATH=/socket.io
VITE_MAX_IDLE_TIME=180
VITE_MAX_FILE_SIZE=15
```

---

## 5. Kiến trúc ứng dụng

### 5.1 Entry point — `src/main.tsx`

```tsx
import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App'
import I18nextContext from '@/contexts/I18nextContext'

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <I18nextContext>
      <App />
    </I18nextContext>
  </React.StrictMode>,
)
```

### 5.2 Root App — `src/App.tsx`

```tsx
import { ConfigProvider } from 'antd'
import { RouterProvider } from '@tanstack/react-router'
import ReactQueryContext from '@/contexts/ReactQueryContext'
import { router } from '@/lib/router'
import 'react-toastify/dist/ReactToastify.css'

export default function App() {
  return (
    <ConfigProvider
      theme={{
        token: {
          fontFamily: 'Inter var',
          colorPrimary: '#0074F6',
          borderRadius: 8,
          controlHeight: 32,
        },
      }}
    >
      <ReactQueryContext>
        <RouterProvider router={router} />
      </ReactQueryContext>
    </ConfigProvider>
  )
}
```

### 5.3 Axios Instance — `src/lib/axios.ts`

```typescript
import axios from 'axios'
import { ENVIRONMENT } from '@/constants/environment'

const APIService = axios.create({
  baseURL: ENVIRONMENT.API_ENDPOINT,
  timeout: 60000,
  headers: { 'Content-Type': 'application/json' },
})

// Request interceptor — gắn Bearer token
APIService.interceptors.request.use((config) => {
  const token = localStorage.getItem('access_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Response interceptor — extract data, handle 401
APIService.interceptors.response.use(
  (response) => response.data,
  async (error) => {
    const originalRequest = error.config
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true
      // handleRefreshToken logic...
    }
    return Promise.reject(error)
  },
)

export default APIService
```

### 5.4 React Query Client — `src/lib/query-client.ts`

```typescript
import { QueryCache, QueryClient } from '@tanstack/react-query'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnMount: false,
      refetchOnWindowFocus: false,
    },
  },
  queryCache: new QueryCache({
    onError: (error) => {
      // Global error handling
      console.error(error)
    },
  }),
})

export default queryClient
```

### 5.5 Router — `src/lib/router.ts`

```typescript
import { createRouter } from '@tanstack/react-router'
import { routeTree } from '@/routeTree.gen'
import NProgress from 'nprogress'

export const router = createRouter({
  routeTree,
  context: { auth: undefined! },
})

router.subscribe('onBeforeLoad', () => NProgress.start())
router.subscribe('onLoad', () => NProgress.done())

declare module '@tanstack/react-router' {
  interface Register {
    router: typeof router
  }
}
```

### 5.6 Route Structure — `src/routes/`

**`__root.tsx`** — Root route với auth context:
```tsx
import { createRootRouteWithContext, Outlet } from '@tanstack/react-router'
import { AuthContextType } from '@/contexts/AuthContext'

export const Route = createRootRouteWithContext<{ auth: AuthContextType }>()({
  component: Outlet,
})
```

**`_authenticated.tsx`** — Protected layout:
```tsx
import { createFileRoute, redirect } from '@tanstack/react-router'

export const Route = createFileRoute('/_authenticated')({
  beforeLoad: ({ context, location }) => {
    if (!context.auth.isAuthenticated) {
      throw redirect({ to: '/login', search: { redirect: location.href } })
    }
  },
  component: MainLayout,
})
```

**`_authenticated/dashboard/index.lazy.tsx`** — Lazy-loaded route:
```tsx
import { createLazyFileRoute } from '@tanstack/react-router'
import DashboardPage from '@/pages/Dashboard'

export const Route = createLazyFileRoute('/_authenticated/dashboard/')({
  component: DashboardPage,
})
```

### 5.7 WebSocket — `src/contexts/SocketContext.tsx`

```tsx
import { createContext, useContext, useEffect, useState } from 'react'
import { io, Socket } from 'socket.io-client'
import { ENVIRONMENT } from '@/constants/environment'

interface SocketContextType {
  socket: Socket | null
  isConnected: boolean
}

export const SocketContext = createContext<SocketContextType>({
  socket: null,
  isConnected: false,
})

export function SocketProvider({ children }: { children: React.ReactNode }) {
  const [socket, setSocket] = useState<Socket | null>(null)
  const [isConnected, setIsConnected] = useState(false)

  useEffect(() => {
    const token = localStorage.getItem('access_token')
    const newSocket = io(ENVIRONMENT.SOCKET_ENDPOINT, {
      path: ENVIRONMENT.SOCKET_PATH,
      auth: { token },
      reconnectionAttempts: 5,
    })
    newSocket.on('connect', () => setIsConnected(true))
    newSocket.on('disconnect', () => setIsConnected(false))
    setSocket(newSocket)
    return () => { newSocket.close() }
  }, [])

  return (
    <SocketContext.Provider value={{ socket, isConnected }}>
      {children}
    </SocketContext.Provider>
  )
}

export const useSocket = () => useContext(SocketContext)
```

### 5.8 i18n — `src/lib/i18n/index.ts`

```typescript
import i18n from 'i18next'
import { initReactI18next } from 'react-i18next'
import en from './resources/en.json'
import jp from './resources/jp.json'

i18n.use(initReactI18next).init({
  resources: { en: { translation: en }, jp: { translation: jp } },
  lng: localStorage.getItem('language') || 'en',
  fallbackLng: 'en',
  interpolation: { escapeValue: false },
})

export default i18n
```

---

## 6. Các pattern quan trọng

### 6.1 API file pattern

```typescript
// src/api/auth.ts
import APIService from '@/lib/axios'
import { API } from '@/constants/api'
import type { LoginRequest, LoginResponse } from '@/types/api/auth'

export const login = (data: LoginRequest) =>
  APIService.post<LoginResponse>(API.AUTH.LOGIN, data)

export const refreshToken = (token: string) =>
  APIService.post<LoginResponse>(API.AUTH.REFRESH_TOKEN, { token })
```

```typescript
// src/constants/api.ts
export const API = {
  AUTH: {
    LOGIN: () => '/auth/login',
    REFRESH_TOKEN: () => '/auth/refresh-token',
    LOGOUT: () => '/auth/logout',
  },
  USER: {
    PROFILE: () => '/users/profile',
    LIST: () => '/users',
    DETAIL: (id: string) => `/users/${id}`,
  },
  // Thêm feature khác...
}
```

### 6.2 Custom hook pattern (Data fetching)

```typescript
// src/hooks/useUserData.ts
import { useQuery } from '@tanstack/react-query'
import { QUERY_KEY } from '@/constants/query'
import { getUserProfile } from '@/api/user'

export function useUserProfile(userId: string) {
  return useQuery({
    queryKey: [QUERY_KEY.USER_PROFILE, userId],
    queryFn: () => getUserProfile(userId),
    enabled: !!userId,
  })
}
```

```typescript
// src/constants/query.ts
export const QUERY_KEY = {
  USER_PROFILE: 'user-profile',
  USER_LIST: 'user-list',
  DASHBOARD: 'dashboard',
  // Thêm keys...
} as const
```

### 6.3 Type definitions pattern

```typescript
// src/types/api/auth.ts — API request/response shapes
export interface LoginRequest {
  email: string
  password: string
}
export interface LoginResponse {
  access_token: string
  refresh_token: string
  user: UserProfile
}
```

```typescript
// src/types/models/auth.ts — Domain models & enums
export interface UserProfile {
  id: string
  name: string
  email: string
  role: UserRole
}
export enum UserRole {
  ADMIN = 'ADMIN',
  USER = 'USER',
}
```

### 6.4 Context pattern

```tsx
// src/contexts/AuthContext.tsx
import { createContext, useContext, useState } from 'react'
import type { UserProfile } from '@/types/models/auth'

export interface AuthContextType {
  isAuthenticated: boolean
  user: UserProfile | null
  setUser: (user: UserProfile | null) => void
  logout: () => void
}

export const AuthContext = createContext<AuthContextType>({} as AuthContextType)

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<UserProfile | null>(null)

  const logout = () => {
    setUser(null)
    localStorage.clear()
  }

  return (
    <AuthContext.Provider value={{ isAuthenticated: !!user, user, setUser, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
```

### 6.5 Atom component pattern

```tsx
// src/components/atoms/CustomButton.tsx
import { Button, ButtonProps } from 'antd'
import { cn } from '@/utils/helpers'  // classnames utility

interface CustomButtonProps extends ButtonProps {
  variant?: 'primary' | 'secondary' | 'danger'
}

export default function CustomButton({
  variant = 'primary',
  className,
  children,
  ...props
}: CustomButtonProps) {
  return (
    <Button
      type={variant === 'primary' ? 'primary' : 'default'}
      danger={variant === 'danger'}
      className={cn('rounded-lg font-medium', className)}
      {...props}
    >
      {children}
    </Button>
  )
}
```

### 6.6 Environment constants pattern

```typescript
// src/constants/environment.ts
export const ENVIRONMENT = {
  APP_URL: import.meta.env.VITE_APP_URL as string,
  API_ENDPOINT: import.meta.env.VITE_API_ENDPOINT as string,
  SOCKET_ENDPOINT: import.meta.env.VITE_SOCKET_ENDPOINT as string,
  SOCKET_PATH: import.meta.env.VITE_SOCKET_PATH as string,
  MAX_IDLE_TIME: Number(import.meta.env.VITE_MAX_IDLE_TIME ?? 180),
  MAX_FILE_SIZE: Number(import.meta.env.VITE_MAX_FILE_SIZE ?? 15),
} as const
```

---

## 7. Quy ước đặt tên & coding style

### Files & Folders
- **Components:** `PascalCase.tsx` (ví dụ: `CustomButton.tsx`, `MainLayout.tsx`)
- **Hooks:** `camelCase.ts` bắt đầu bằng `use` (ví dụ: `useAuth.ts`, `useUserData.ts`)
- **Utilities / Constants:** `camelCase.ts` (ví dụ: `helpers.ts`, `api.ts`)
- **Types:** `camelCase.ts` theo feature (ví dụ: `auth.ts`, `user.ts`)
- **Routes:** theo convention TanStack Router
  - Root: `__root.tsx`
  - Layout: `_authenticated.tsx` (prefix `_`)
  - Lazy: `index.lazy.tsx`

### Components
- Dùng **named export** cho components, **default export** cho pages/routes
- Props interface đặt ngay trước component: `interface ComponentNameProps { ... }`
- Không dùng React.FC, dùng function declaration thông thường

### Imports (auto-sort bởi ESLint)
1. React, React-dom
2. Third-party libraries
3. Internal aliases `@/`
4. Relative imports `./`

### Commit messages (Conventional Commits)
```
feat: thêm tính năng X
fix: sửa lỗi Y trong component Z
chore: cập nhật dependencies
docs: cập nhật README
refactor: tái cấu trúc module auth
style: format code
test: thêm unit test cho useAuth
```

---

## 8. Checklist khởi tạo project mới

### Setup cơ bản
- [ ] Tạo project với Vite + React + TypeScript
- [ ] Cài tất cả dependencies theo danh sách ở mục 1
- [ ] Copy cấu hình: `vite.config.ts`, `tsconfig.json`, `tailwind.config.js`
- [ ] Copy cấu hình lint: `.eslintrc.cjs`, `.prettierrc`, `.commitlintrc.cjs`
- [ ] Tạo `env.example` và `.env.local` với giá trị thực
- [ ] Setup Husky: `npx husky init`, thêm `lint-staged` vào `package.json`

### Tạo cấu trúc thư mục
- [ ] Tạo đầy đủ các thư mục: `api/`, `components/atoms/`, `components/templates/`, `constants/`, `contexts/`, `hooks/`, `layouts/`, `lib/`, `pages/`, `routes/`, `scss/`, `types/api/`, `types/models/`, `utils/`

### Cấu hình core libs
- [ ] Setup Axios instance với interceptors (`src/lib/axios.ts`)
- [ ] Setup React Query client (`src/lib/query-client.ts`)
- [ ] Setup TanStack Router instance (`src/lib/router.ts`)
- [ ] Setup i18n với ngôn ngữ cần thiết (`src/lib/i18n/`)

### Routes & Layouts
- [ ] Tạo `__root.tsx` với AuthContext
- [ ] Tạo `_authenticated.tsx` với auth guard và MainLayout
- [ ] Tạo `login.tsx` route
- [ ] Tạo `_authenticated/index.tsx` (home route)
- [ ] Tạo NotFound page và ErrorBoundary page

### Contexts
- [ ] `AuthContext.tsx` — Auth state
- [ ] `ReactQueryContext.tsx` — Query client provider
- [ ] `ApplicationContext.tsx` — Global app state (tùy feature)
- [ ] `SocketContext.tsx` — WebSocket (nếu cần real-time)
- [ ] `I18nextContext.tsx` — i18n provider

### Constants
- [ ] `constants/api.ts` — Tất cả API endpoints
- [ ] `constants/environment.ts` — Environment variables
- [ ] `constants/path.ts` — Route paths
- [ ] `constants/query.ts` — React Query keys
- [ ] `constants/global.ts` — Các hằng số toàn cục

### Ant Design Theme
- [ ] Cấu hình `ConfigProvider` trong `App.tsx` với màu brand và font
- [ ] Cài font Inter hoặc font theo design

### Verify
- [ ] `npm run dev` chạy được
- [ ] `npm run build` không lỗi
- [ ] `npm run lint` không lỗi
- [ ] Commit một commit test để kiểm tra husky + commitlint

---

*Template này dựa trên project Misumi Chat Workspace Frontend — React 18, Vite 5, TanStack Router v1, Ant Design v5, Socket.io v4.*
