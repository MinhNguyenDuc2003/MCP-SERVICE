import { DeleteOutlined, PlusOutlined } from '@ant-design/icons'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  Badge,
  Button,
  Card,
  Form,
  Input,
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

import { deleteTool, getToolsPaging, registerMcpTool, type RegisterToolRequest } from '@/api/tool'
import { QUERY_KEY } from '@/constants/query'
import type { Tool } from '@/types/models/agent'
import { extractErrorMessage } from '@/utils/helpers'

const { Title } = Typography

export default function ToolPage() {
  const qc = useQueryClient()
  const [page, setPage] = useState(1)
  const [registerOpen, setRegisterOpen] = useState(false)
  const [form] = Form.useForm()

  const { data, isFetching } = useQuery({
    queryKey: [QUERY_KEY.TOOLS, page],
    queryFn: () => getToolsPaging({ page: page - 1, size: 10 }),
  })

  const deleteMut = useMutation({
    mutationFn: deleteTool,
    onSuccess: () => {
      toast.success('Tool deleted')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.TOOLS] })
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const registerMut = useMutation({
    mutationFn: (req: RegisterToolRequest) => registerMcpTool(req),
    onSuccess: () => {
      toast.success('MCP tools registered')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.TOOLS] })
      setRegisterOpen(false)
      form.resetFields()
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  const columns = [
    {
      title: 'Name',
      dataIndex: 'name',
      render: (v: string) => <span className="font-medium">{v}</span>,
    },
    { title: 'Description', dataIndex: 'description', ellipsis: true },
    { title: 'Type', dataIndex: 'type', render: (v: string) => <Tag>{v ?? 'MCP'}</Tag> },
    { title: 'Base URL', dataIndex: 'baseUrl', ellipsis: true },
    {
      title: 'Status',
      dataIndex: 'active',
      render: (v: boolean) => (
        <Badge status={v ? 'success' : 'default'} text={v ? 'Active' : 'Inactive'} />
      ),
    },
    {
      title: 'Actions',
      render: (_: unknown, record: Tool) => (
        <Space>
          <Popconfirm title="Delete this tool?" onConfirm={() => deleteMut.mutate(record.id)}>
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
          Tools
        </Title>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => setRegisterOpen(true)}>
          Register MCP Tool
        </Button>
      </div>

      <Card>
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
        title="Register MCP Tool"
        open={registerOpen}
        onCancel={() => { setRegisterOpen(false); form.resetFields() }}
        onOk={() => form.submit()}
        confirmLoading={registerMut.isPending}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={(v) => registerMut.mutate(v as RegisterToolRequest)}
        >
          <Form.Item name="baseUrl" label="Base URL" rules={[{ required: true }]}>
            <Input placeholder="http://localhost:8090" />
          </Form.Item>
          <Form.Item name="endpoint" label="SSE Endpoint">
            <Input placeholder="/sse (default)" />
          </Form.Item>
          <Form.Item name="transportType" label="Transport Type" initialValue="SSE">
            <Select options={[{ label: 'SSE', value: 'SSE' }]} />
          </Form.Item>
          <Form.Item name={['authorization', 'type']} label="Auth Type" initialValue="NONE">
            <Select
              options={[
                { label: 'None', value: 'NONE' },
                { label: 'Bearer', value: 'BEARER' },
                { label: 'API Key', value: 'API_KEY' },
                { label: 'Basic', value: 'BASIC' },
              ]}
            />
          </Form.Item>
          <Form.Item
            noStyle
            shouldUpdate={(prev, cur) =>
              prev.authorization?.type !== cur.authorization?.type
            }
          >
            {({ getFieldValue }) =>
              getFieldValue(['authorization', 'type']) !== 'NONE' ? (
                <Form.Item name={['authorization', 'token']} label="Token / Credential">
                  <Input.Password />
                </Form.Item>
              ) : null
            }
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
