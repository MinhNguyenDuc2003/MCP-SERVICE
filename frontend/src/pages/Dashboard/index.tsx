import { ApiOutlined, CommentOutlined, RobotOutlined } from '@ant-design/icons'
import { useQuery } from '@tanstack/react-query'
import { Card, Col, Row, Statistic, Typography } from 'antd'

import { getActiveAgents } from '@/api/agent'
import { getActiveTool } from '@/api/tool'
import { QUERY_KEY } from '@/constants/query'

const { Title } = Typography

export default function DashboardPage() {
  const { data: agents } = useQuery({
    queryKey: [QUERY_KEY.AGENTS, 'active'],
    queryFn: getActiveAgents,
  })

  const { data: tools } = useQuery({
    queryKey: [QUERY_KEY.TOOLS, 'active'],
    queryFn: getActiveTool,
  })

  return (
    <div>
      <Title level={4} style={{ marginBottom: 24 }}>
        Dashboard
      </Title>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic
              title="Active Agents"
              value={agents?.length ?? 0}
              prefix={<RobotOutlined style={{ color: '#0074F6' }} />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic
              title="Active Tools"
              value={tools?.length ?? 0}
              prefix={<ApiOutlined style={{ color: '#22C55E' }} />}
            />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic
              title="Conversations"
              value="—"
              prefix={<CommentOutlined style={{ color: '#F59E0B' }} />}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 24 }}>
        <Col span={24}>
          <Card title="Active Agents">
            {agents?.length ? (
              <div className="space-y-2">
                {agents.map((agent) => (
                  <div
                    key={agent.id}
                    className="flex items-center gap-3 p-3 rounded-lg bg-gray-50 border"
                  >
                    <RobotOutlined style={{ color: '#0074F6', fontSize: 18 }} />
                    <div>
                      <div className="font-medium">{agent.name}</div>
                      <div className="text-xs text-gray-500">
                        {agent.provider} · {agent.model}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <Typography.Text type="secondary">No active agents</Typography.Text>
            )}
          </Card>
        </Col>
      </Row>
    </div>
  )
}
