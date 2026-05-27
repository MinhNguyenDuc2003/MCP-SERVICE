import { createRootRouteWithContext, Outlet } from '@tanstack/react-router'
import { ToastContainer } from 'react-toastify'
import 'react-toastify/dist/ReactToastify.css'

import type { AuthContextType } from '@/contexts/AuthContext'

export const Route = createRootRouteWithContext<{ auth: AuthContextType }>()({
  component: () => (
    <>
      <Outlet />
      <ToastContainer position="top-right" autoClose={3000} />
    </>
  ),
})
