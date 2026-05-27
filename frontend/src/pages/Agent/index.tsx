import {
  DeleteOutlined,
  EditOutlined,
  PlusOutlined,
  RobotOutlined,
  SettingOutlined,
} from '@ant-design/icons'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useNavigate } from '@tanstack/react-router'
import {
  Badge,
  Button,
  Card,
  Form,
  Input,
  InputNumber,
  Modal,
  Popconfirm,
  Select,
  Space,
  Table,
  Tag,
  Typography,
} from 'antd'
import { useState } from 'react'
import { toast } from 'react-toastify'

import { createAgent, deleteAgent, getAgentsPaging, updateAgent } from '@/api/agent'
import { QUERY_KEY } from '@/constants/query'
import type { Agent } from '@/types/models/agent'
import { extractErrorMessage } from '@/utils/helpers'

const { Title } = Typography

const PROVIDER_OPTIONS = [
  { label: 'OpenAI', value: 'OPENAI' },
  { label: 'Anthropic', value: 'ANTHROPIC' },
  { label: 'Google Gemini', value: 'GEMINI' },
  { label: 'OpenAI Compatible', value: 'OPENAI_COMPATIBLE' },
]

export default function AgentPage() {
  const navigate = useNavigate()
  const qc = useQueryClient()
  const [page, setPage] = useState(1)
  const [search, setSearch] = useState('')
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState<Agent | null>(null)
  const [form] = Form.useForm()

  const { data, isFetching } = useQuery({
    queryKey: [QUERY_KEY.AGENTS, page, search],
    queryFn: () => getAgentsPaging({ page: page - 1, size: 10, search }),
  })

  const createMut = useMutation({
    mutationFn: createAgent,
    onSuccess: () => {
      toast.success('Agent created')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.AGENTS] })
      setModalOpen(false)
      form.resetFields()
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const updateMut = useMutation({
    mutationFn: ({ id, data }: { id: string; data: Partial<Agent> }) => updateAgent(id, data),
    onSuccess: () => {
      toast.success('Agent updated')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.AGENTS] })
      setModalOpen(false)
      form.resetFields()
      setEditing(null)
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const deleteMut = useMutation({
    mutationFn: deleteAgent,
    onSuccess: () => {
      toast.success('Agent deleted')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.AGENTS] })
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const openCreate = () => {
    setEditing(null)
    form.resetFields()
    setModalOpen(true)
  }

  const openEdit = (agent: Agent) => {
    setEditing(agent)
    form.setFieldsValue(agent)
    setModalOpen(true)
  }

  const onSubmit = (values: Partial<Agent>) => {
    if (editing) {
      updateMut.mutate({ id: editing.id, data: values })
    } else {
      createMut.mutate(values)
    }
  }

  const columns = [
    {
      title: 'Name',
      dataIndex: 'name',
      render: (name: string, record: Agent) => (
        <Space>
          <RobotOutlined style={{ color: '#0074F6' }} />
          <span className="font-medium">{name}</span>
          {!record.active && <Tag color="default">Inactive</Tag>}
        </Space>
      ),
    },
    { title: 'Provider', dataIndex: 'provider', render: (v: string) => <Tag>{v}</Tag> },
    { title: 'Model', dataIndex: 'model' },
    {
      title: 'Status',
      dataIndex: 'active',
      render: (v: boolean) => (
        <Badge status={v ? 'success' : 'default'} text={v ? 'Active' : 'Inactive'} />
      ),
    },
    {
      title: 'Actions',
      render: (_: unknown, record: Agent) => (
        <Space>
          <Button
            size="small"
            icon={<SettingOutlined />}
            onClick={() => void navigate({ to: '/agents/$agentId', params: { agentId: record.id } })}
          >
            Manage
          </Button>
          <Button size="small" icon={<EditOutlined />} onClick={() => openEdit(record)}>
            Edit
          </Button>
          <Popconfirm
            title="Delete this agent?"
            onConfirm={() => deleteMut.mutate(record.id)}
            okText="Yes"
            cancelText="No"
          >
            <Button size="small" danger icon={<DeleteOutlined />} />
          </Popconfirm>
        </Space>
      ),
    },
  ]

  return (
    <div>
      <div className="flex justify-between items-center mb-4">
        <Title level={4} style={{ margin: 0 }}>
          Agents
        </Title>
        <Button type="primary" icon={<PlusOutlined />} onClick={openCreate}>
          Create Agent
        </Button>
      </div>

      <Card>
        <div className="mb-4">
          <Input.Search
            placeholder="Search agents..."
            style={{ width: 280 }}
            onSearch={(v) => { setSearch(v); setPage(1) }}
            allowClear
          />
        </div>
        <Table
          rowKey="id"
          columns={columns}
          dataSource={data?.content}
          loading={isFetching}
          pagination={{
            current: page,
            total: data?.totalElements,
            pageSize: 10,
            onChange: setPage,
            showSizeChanger: false,
          }}
        />
      </Card>

      <Modal
        title={editing ? 'Edit Agent' : 'Create Agent'}
        open={modalOpen}
        onCancel={() => { setModalOpen(false); setEditing(null) }}
        onOk={() => form.submit()}
        confirmLoading={createMut.isPending || updateMut.isPending}
        width={600}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={(v) => onSubmit(v as Partial<Agent>)}
          initialValues={{ temperature: 1.0, topP: 1.0, maxTokens: 2048, frequencyPenalty: 0, presencePenalty: 0 }}
        >
          <Form.Item name="name" label="Name" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="description" label="Description">
            <Input.TextArea rows={2} />
          </Form.Item>
          <Form.Item name="provider" label="Provider" rules={[{ required: true }]}>
            <Select options={PROVIDER_OPTIONS} />
          </Form.Item>
          <Form.Item name="model" label="Model" rules={[{ required: true }]}>
            <Input placeholder="e.g. gpt-4o, claude-3-5-sonnet-20241022" />
          </Form.Item>
          <Form.Item name="apiKey" label="API Key">
            <Input.Password />
          </Form.Item>
          <Form.Item name="baseUrl" label="Base URL">
            <Input placeholder="Leave empty for default" />
          </Form.Item>
          <div className="grid grid-cols-2 gap-4">
            <Form.Item name="temperature" label="Temperature">
              <InputNumber min={0} max={2} step={0.1} style={{ width: '100%' }} />
            </Form.Item>
            <Form.Item name="maxTokens" label="Max Tokens">
              <InputNumber min={1} max={128000} style={{ width: '100%' }} />
            </Form.Item>
          </div>
          <div className="grid grid-cols-3 gap-4">
            <Form.Item name="topP" label="Top P">
              <InputNumber min={0} max={1} step={0.1} style={{ width: '100%' }} />
            </Form.Item>
            <Form.Item name="frequencyPenalty" label="Frequency Penalty">
              <InputNumber min={-2} max={2} step={0.1} style={{ width: '100%' }} />
            </Form.Item>
            <Form.Item name="presencePenalty" label="Presence Penalty">
              <InputNumber min={-2} max={2} step={0.1} style={{ width: '100%' }} />
            </Form.Item>
          </div>
        </Form>
      </Modal>
    </div>
  )
}
