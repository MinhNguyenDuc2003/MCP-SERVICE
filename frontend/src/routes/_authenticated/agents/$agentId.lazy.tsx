import { createLazyFileRoute } from '@tanstack/react-router'

import AgentDetailPage from '@/pages/Agent/Detail'

export const Route = createLazyFileRoute('/_authenticated/agents/$agentId')({
  component: AgentDetailPage,
})
