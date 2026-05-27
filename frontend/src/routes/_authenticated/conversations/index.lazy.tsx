import { createLazyFileRoute } from '@tanstack/react-router'

import ConversationPage from '@/pages/Conversation'

export const Route = createLazyFileRoute('/_authenticated/conversations/')({
  component: ConversationPage,
})
