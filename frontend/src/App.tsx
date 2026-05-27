import { ConfigProvider } from 'antd'
import { RouterProvider } from '@tanstack/react-router'

import { AuthProvider, useAuth } from '@/contexts/AuthContext'
import ReactQueryContext from '@/contexts/ReactQueryContext'
import { router } from '@/lib/router'
import 'react-toastify/dist/ReactToastify.css'

function InnerApp() {
  const auth = useAuth()
  return <RouterProvider router={router} context={{ auth }} />
}

export default function App() {
  return (
    <ConfigProvider
      theme={{
        token: {
          fontFamily:
            "-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif",
          colorPrimary: '#0074F6',
          borderRadius: 8,
          controlHeight: 32,
        },
      }}
    >
      <ReactQueryContext>
        <AuthProvider>
          <InnerApp />
        </AuthProvider>
      </ReactQueryContext>
    </ConfigProvider>
  )
}
