import { createLazyFileRoute } from '@tanstack/react-router'

import UsagePage from '@/pages/Usage'

export const Route = createLazyFileRoute('/_authenticated/usage/')({
  component: UsagePage,
})
