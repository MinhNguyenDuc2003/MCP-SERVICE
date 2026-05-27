import {
  DeleteOutlined,
  MessageOutlined,
  PlusOutlined,
  SendOutlined,
} from '@ant-design/icons'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  Avatar,
  Button,
  Card,
  Input,
  List,
  Popconfirm,
  Select,
  Spin,
  Typography,
} from 'antd'
import { useEffect, useRef, useState } from 'react'
import { toast } from 'react-toastify'

import { createConversation, deleteConversation, getConversationsPaging, getMessages } from '@/api/conversation'
import { getActiveAgents } from '@/api/agent'
import { ENVIRONMENT } from '@/constants/environment'
import { QUERY_KEY } from '@/constants/query'
import type { ChatMessage, Conversation } from '@/types/models/conversation'
import { extractErrorMessage } from '@/utils/helpers'

const { Title, Text } = Typography

export default function ConversationPage() {
  const qc = useQueryClient()
  const [selectedConv, setSelectedConv] = useState<Conversation | null>(null)
  const [selectedAgent, setSelectedAgent] = useState<string>('')
  const [message, setMessage] = useState('')
  const [messages, setMessages] = useState<ChatMessage[]>([])
  const [streaming, setStreaming] = useState(false)
  const messagesEndRef = useRef<HTMLDivElement>(null)

  const { data: conversations, isFetching } = useQuery({
    queryKey: [QUERY_KEY.CONVERSATIONS],
    queryFn: () => getConversationsPaging({ page: 0, size: 50 }),
  })

  const { data: agents } = useQuery({
    queryKey: [QUERY_KEY.AGENTS, 'active'],
    queryFn: getActiveAgents,
  })

  const { data: existingMessages } = useQuery({
    queryKey: [QUERY_KEY.MESSAGES, selectedConv?.id],
    queryFn: () => getMessages(selectedConv!.id),
    enabled: !!selectedConv,
  })

  useEffect(() => {
    if (existingMessages) setMessages(existingMessages)
  }, [existingMessages])

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const createMut = useMutation({
    mutationFn: () => createConversation(),
    onSuccess: (conv) => {
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.CONVERSATIONS] })
      setSelectedConv(conv)
      setMessages([])
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const deleteMut = useMutation({
    mutationFn: deleteConversation,
    onSuccess: () => {
      toast.success('Conversation deleted')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.CONVERSATIONS] })
      if (selectedConv) setSelectedConv(null)
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const sendMessage = async () => {
    if (!message.trim() || !selectedConv || !selectedAgent) {
      toast.warning('Select an agent and enter a message')
      return
    }

    const userMsg: ChatMessage = {
      id: Date.now().toString(),
      conversationId: selectedConv.id,
      type: 'QUESTION',
      content: message,
    }
    setMessages((prev) => [...prev, userMsg])
    const currentMsg = message
    setMessage('')
    setStreaming(true)

    const token = localStorage.getItem('access_token')
    const form = new FormData()
    form.append('content', currentMsg)
    form.append('agentId', selectedAgent)

    const answerMsg: ChatMessage = {
      id: (Date.now() + 1).toString(),
      conversationId: selectedConv.id,
      type: 'ANSWER',
      content: '',
    }
    setMessages((prev) => [...prev, answerMsg])

    try {
      const res = await fetch(
        `${ENVIRONMENT.API_ENDPOINT}/api/conversations/${selectedConv.id}/messages`,
        {
          method: 'POST',
          headers: { Authorization: `Bearer ${token ?? ''}` },
          body: form,
        },
      )

      if (!res.ok || !res.body) {
        throw new Error('Stream failed')
      }

      const reader = res.body.getReader()
      const decoder = new TextDecoder()
      let full = ''

      while (true) {
        const { done, value } = await reader.read()
        if (done) break
        const chunk = decoder.decode(value)
        const lines = chunk.split('\n')
        for (const line of lines) {
          if (line.startsWith('data:')) {
            const data = line.slice(5).trim()
            if (data && data !== '[DONE]') {
              full += data
              setMessages((prev) =>
                prev.map((m) => (m.id === answerMsg.id ? { ...m, content: full } : m)),
              )
            }
          }
        }
      }
    } catch {
      setMessages((prev) =>
        prev.map((m) =>
          m.id === answerMsg.id ? { ...m, content: '[Error receiving response]' } : m,
        ),
      )
    } finally {
      setStreaming(false)
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.MESSAGES, selectedConv.id] })
    }
  }

  return (
    <div>
      <Title level={4} style={{ marginBottom: 16 }}>
        Conversations
      </Title>
      <div className="flex gap-4 h-[calc(100vh-180px)]">
        {/* Sidebar */}
        <Card className="w-64 flex-shrink-0 overflow-y-auto" bodyStyle={{ padding: 0 }}>
          <div className="p-3 border-b">
            <Button
              type="primary"
              block
              icon={<PlusOutlined />}
              onClick={() => createMut.mutate()}
              loading={createMut.isPending}
            >
              New Chat
            </Button>
          </div>
          <List
            loading={isFetching}
            dataSource={conversations?.content ?? []}
            renderItem={(conv) => (
              <List.Item
                className={`cursor-pointer hover:bg-gray-50 px-3 py-2 ${selectedConv?.id === conv.id ? 'bg-blue-50' : ''}`}
                style={{ border: 'none' }}
                onClick={() => { setSelectedConv(conv); setMessages([]) }}
              >
                <div className="w-full">
                  <div className="flex justify-between items-start">
                    <Text className="text-sm font-medium truncate flex-1" ellipsis>
                      {conv.title || 'New conversation'}
                    </Text>
                    <Popconfirm
                      title="Delete?"
                      onConfirm={(e) => { e?.stopPropagation(); deleteMut.mutate(conv.id) }}
                    >
                      <Button
                        size="small"
                        type="text"
                        danger
                        icon={<DeleteOutlined />}
                        onClick={(e) => e.stopPropagation()}
                      />
                    </Popconfirm>
                  </div>
                </div>
              </List.Item>
            )}
          />
        </Card>

        {/* Chat area */}
        <div className="flex-1 flex flex-col">
          {selectedConv ? (
            <>
              <Card className="mb-3 flex-shrink-0" size="small">
                <div className="flex items-center gap-3">
                  <Text type="secondary">Agent:</Text>
                  <Select
                    style={{ width: 240 }}
                    placeholder="Select agent"
                    value={selectedAgent || undefined}
                    onChange={setSelectedAgent}
                    options={agents?.map((a) => ({ label: a.name, value: a.id }))}
                  />
                </div>
              </Card>

              <Card className="flex-1 overflow-y-auto mb-3" bodyStyle={{ padding: 16 }}>
                {messages.length === 0 ? (
                  <div className="flex flex-col items-center justify-center h-full text-gray-400">
                    <MessageOutlined style={{ fontSize: 48 }} />
                    <Text type="secondary" className="mt-2">
                      Start a conversation
                    </Text>
                  </div>
                ) : (
                  <div className="space-y-4">
                    {messages.map((msg) => (
                      <div
                        key={msg.id}
                        className={`flex gap-3 ${msg.type === 'QUESTION' ? 'flex-row-reverse' : ''}`}
                      >
                        <Avatar
                          style={{
                            backgroundColor: msg.type === 'QUESTION' ? '#0074F6' : '#6B7280',
                            flexShrink: 0,
                          }}
                        >
                          {msg.type === 'QUESTION' ? 'U' : 'AI'}
                        </Avatar>
                        <div
                          className={`max-w-[70%] rounded-lg p-3 ${
                            msg.type === 'QUESTION'
                              ? 'bg-blue-500 text-white'
                              : 'bg-gray-100 text-gray-800'
                          }`}
                        >
                          <pre className="whitespace-pre-wrap font-sans text-sm">
                            {msg.content || <Spin size="small" />}
                          </pre>
                        </div>
                      </div>
                    ))}
                    <div ref={messagesEndRef} />
                  </div>
                )}
              </Card>

              <div className="flex gap-2">
                <Input
                  value={message}
                  onChange={(e) => setMessage(e.target.value)}
                  placeholder="Type a message..."
                  onPressEnter={(e) => { if (!e.shiftKey) void sendMessage() }}
                  disabled={streaming}
                  size="large"
                />
                <Button
                  type="primary"
                  icon={<SendOutlined />}
                  onClick={() => void sendMessage()}
                  loading={streaming}
                  size="large"
                />
              </div>
            </>
          ) : (
            <Card className="flex-1 flex items-center justify-center">
              <div className="text-center text-gray-400">
                <MessageOutlined style={{ fontSize: 64 }} />
                <div className="mt-4">Select a conversation or create a new one</div>
              </div>
            </Card>
          )}
        </div>
      </div>
    </div>
  )
}
