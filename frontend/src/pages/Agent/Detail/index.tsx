import {
  ArrowLeftOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  DeleteOutlined,
  FileAddOutlined,
  LinkOutlined,
  PlusOutlined,
} from '@ant-design/icons'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useNavigate, useParams } from '@tanstack/react-router'
import {
  Badge,
  Button,
  Card,
  Col,
  Form,
  Input,
  Modal,
  Popconfirm,
  Row,
  Space,
  Switch,
  Table,
  Tabs,
  Tag,
  Typography,
  Upload,
} from 'antd'
import type { UploadFile } from 'antd'
import { useState } from 'react'
import { toast } from 'react-toastify'

import {
  assignTool,
  deleteKnowledge,
  getAgent,
  getKnowledgePaging,
  getToolsWithStatus,
  importFile,
  importInline,
  importUrl,
  removeTool,
  updateToolStatus,
} from '@/api/agent'
import { QUERY_KEY } from '@/constants/query'
import type { AgentKnowledge, ToolWithAssignmentStatus } from '@/types/models/agent'
import { extractErrorMessage } from '@/utils/helpers'

const { Title, Text } = Typography

export default function AgentDetailPage() {
  const { agentId } = useParams({ from: '/_authenticated/agents/$agentId' })
  const navigate = useNavigate()
  const qc = useQueryClient()

  const [knowledgePage, setKnowledgePage] = useState(1)
  const [importModalOpen, setImportModalOpen] = useState(false)
  const [importType, setImportType] = useState<'file' | 'url' | 'inline'>('file')
  const [fileList, setFileList] = useState<UploadFile[]>([])
  const [importForm] = Form.useForm()

  const { data: agent } = useQuery({
    queryKey: [QUERY_KEY.AGENT_DETAIL, agentId],
    queryFn: () => getAgent(agentId),
  })

  const { data: toolsWithStatus, isFetching: toolsFetching } = useQuery({
    queryKey: [QUERY_KEY.AGENT_TOOLS_STATUS, agentId],
    queryFn: () => getToolsWithStatus(agentId),
  })

  const { data: knowledge, isFetching: knowledgeFetching } = useQuery({
    queryKey: [QUERY_KEY.AGENT_KNOWLEDGE, agentId, knowledgePage],
    queryFn: () => getKnowledgePaging(agentId, { page: knowledgePage - 1, size: 10 }),
  })

  const assignMut = useMutation({
    mutationFn: (toolId: string) => assignTool(agentId, toolId),
    onSuccess: () => {
      toast.success('Tool assigned')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.AGENT_TOOLS_STATUS, agentId] })
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const removeMut = useMutation({
    mutationFn: (toolId: string) => removeTool(agentId, toolId),
    onSuccess: () => {
      toast.success('Tool removed')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.AGENT_TOOLS_STATUS, agentId] })
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const statusMut = useMutation({
    mutationFn: ({ toolId, active }: { toolId: string; active: boolean }) =>
      updateToolStatus(agentId, toolId, active),
    onSuccess: () => void qc.invalidateQueries({ queryKey: [QUERY_KEY.AGENT_TOOLS_STATUS, agentId] }),
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const deleteKnowledgeMut = useMutation({
    mutationFn: (knowledgeId: string) => deleteKnowledge(agentId, knowledgeId),
    onSuccess: () => {
      toast.success('Knowledge deleted')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.AGENT_KNOWLEDGE, agentId] })
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const importMut = useMutation({
    mutationFn: async (values: Record<string, string>) => {
      if (importType === 'file') {
        if (!fileList[0]?.originFileObj) throw new Error('No file selected')
        return importFile(agentId, fileList[0].originFileObj, values.name)
      }
      if (importType === 'url') return importUrl(agentId, values.url, values.name)
      return importInline(agentId, values.content, values.name)
    },
    onSuccess: () => {
      toast.success('Knowledge imported')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.AGENT_KNOWLEDGE, agentId] })
      setImportModalOpen(false)
      importForm.resetFields()
      setFileList([])
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const toolColumns = [
    {
      title: 'Name',
      dataIndex: 'name',
      render: (name: string) => <span className="font-medium">{name}</span>,
    },
    { title: 'Description', dataIndex: 'description', ellipsis: true },
    {
      title: 'Assigned',
      dataIndex: 'assigned',
      render: (assigned: boolean) =>
        assigned ? (
          <CheckCircleOutlined style={{ color: '#22C55E' }} />
        ) : (
          <CloseCircleOutlined style={{ color: '#d9d9d9' }} />
        ),
    },
    {
      title: 'Active',
      render: (_: unknown, record: ToolWithAssignmentStatus) =>
        record.assigned ? (
          <Switch
            checked={record.agentToolActive}
            onChange={(v) => statusMut.mutate({ toolId: record.id, active: v })}
            size="small"
          />
        ) : null,
    },
    {
      title: 'Actions',
      render: (_: unknown, record: ToolWithAssignmentStatus) =>
        record.assigned ? (
          <Popconfirm title="Remove tool?" onConfirm={() => removeMut.mutate(record.id)}>
            <Button size="small" danger icon={<DeleteOutlined />} />
          </Popconfirm>
        ) : (
          <Button
            size="small"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => assignMut.mutate(record.id)}
          >
            Assign
          </Button>
        ),
    },
  ]

  const knowledgeColumns = [
    { title: 'Name', dataIndex: 'name', render: (v: string) => <span className="font-medium">{v}</span> },
    {
      title: 'Type',
      dataIndex: 'sourceType',
      render: (v: string) => <Tag>{v}</Tag>,
    },
    {
      title: 'Status',
      dataIndex: 'status',
      render: (v: string) => {
        const color = v === 'READY' ? 'green' : v === 'FAILED' ? 'red' : 'blue'
        return <Badge color={color} text={v} />
      },
    },
    { title: 'Chunks', dataIndex: 'chunkCount' },
    {
      title: 'Actions',
      render: (_: unknown, record: AgentKnowledge) => (
        <Popconfirm title="Delete knowledge?" onConfirm={() => deleteKnowledgeMut.mutate(record.id)}>
          <Button size="small" danger icon={<DeleteOutlined />} />
        </Popconfirm>
      ),
    },
  ]

  return (
    <div>
      <div className="flex items-center gap-3 mb-6">
        <Button icon={<ArrowLeftOutlined />} onClick={() => void navigate({ to: '/agents' })} />
        <Title level={4} style={{ margin: 0 }}>
          {agent?.name ?? '...'}
        </Title>
        <Tag>{agent?.provider}</Tag>
        <Tag color="blue">{agent?.model}</Tag>
      </div>

      <Row gutter={[16, 16]} className="mb-4">
        <Col xs={24} sm={8}>
          <Card size="small">
            <Text type="secondary">Provider</Text>
            <div className="font-medium">{agent?.provider}</div>
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card size="small">
            <Text type="secondary">Model</Text>
            <div className="font-medium">{agent?.model}</div>
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card size="small">
            <Text type="secondary">Temperature</Text>
            <div className="font-medium">{agent?.temperature ?? '—'}</div>
          </Card>
        </Col>
      </Row>

      <Tabs
        defaultActiveKey="tools"
        items={[
          {
            key: 'tools',
            label: 'Tools',
            children: (
              <Card>
                <Table
                  rowKey="id"
                  columns={toolColumns}
                  dataSource={toolsWithStatus}
                  loading={toolsFetching}
                  pagination={false}
                />
              </Card>
            ),
          },
          {
            key: 'knowledge',
            label: 'Knowledge',
            children: (
              <Card
                extra={
                  <Button
                    type="primary"
                    size="small"
                    icon={<PlusOutlined />}
                    onClick={() => setImportModalOpen(true)}
                  >
                    Import
                  </Button>
                }
              >
                <Table
                  rowKey="id"
                  columns={knowledgeColumns}
                  dataSource={knowledge?.content}
                  loading={knowledgeFetching}
                  pagination={{
                    current: knowledgePage,
                    total: knowledge?.totalElements,
                    pageSize: 10,
                    onChange: setKnowledgePage,
                    showSizeChanger: false,
                  }}
                />
              </Card>
            ),
          },
        ]}
      />

      <Modal
        title="Import Knowledge"
        open={importModalOpen}
        onCancel={() => { setImportModalOpen(false); importForm.resetFields(); setFileList([]) }}
        onOk={() => importForm.submit()}
        confirmLoading={importMut.isPending}
        destroyOnClose
      >
        <div className="flex gap-2 mb-4">
          {[
            { key: 'file', label: 'File', icon: <FileAddOutlined /> },
            { key: 'url', label: 'URL', icon: <LinkOutlined /> },
            { key: 'inline', label: 'Text', icon: null },
          ].map((t) => (
            <Button
              key={t.key}
              type={importType === t.key ? 'primary' : 'default'}
              onClick={() => setImportType(t.key as typeof importType)}
              size="small"
              icon={t.icon}
            >
              {t.label}
            </Button>
          ))}
        </div>

        <Form
          form={importForm}
          layout="vertical"
          onFinish={(v) => importMut.mutate(v as Record<string, string>)}
        >
          <Form.Item name="name" label="Name">
            <Input />
          </Form.Item>
          {importType === 'file' && (
            <Form.Item label="File">
              <Upload
                fileList={fileList}
                beforeUpload={() => false}
                onChange={({ fileList: fl }) => setFileList(fl)}
                maxCount={1}
              >
                <Button icon={<FileAddOutlined />}>Select file</Button>
              </Upload>
            </Form.Item>
          )}
          {importType === 'url' && (
            <Form.Item name="url" label="URL" rules={[{ required: true }]}>
              <Input placeholder="https://..." />
            </Form.Item>
          )}
          {importType === 'inline' && (
            <Form.Item name="content" label="Content" rules={[{ required: true }]}>
              <Input.TextArea rows={6} />
            </Form.Item>
          )}
        </Form>
      </Modal>
    </div>
  )
}
