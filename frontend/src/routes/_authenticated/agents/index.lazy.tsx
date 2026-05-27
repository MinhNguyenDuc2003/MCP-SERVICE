import { createLazyFileRoute } from '@tanstack/react-router'

import AgentPage from '@/pages/Agent'

export const Route = createLazyFileRoute('/_authenticated/agents/')({
  component: AgentPage,
})
