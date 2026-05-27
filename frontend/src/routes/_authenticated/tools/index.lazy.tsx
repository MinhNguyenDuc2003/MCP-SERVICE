import { createLazyFileRoute } from '@tanstack/react-router'

import ToolPage from '@/pages/Tool'

export const Route = createLazyFileRoute('/_authenticated/tools/')({
  component: ToolPage,
})
