import { createLazyFileRoute } from '@tanstack/react-router'

import SystemSettingPage from '@/pages/SystemSetting'

export const Route = createLazyFileRoute('/_authenticated/settings/')({
  component: SystemSettingPage,
})
