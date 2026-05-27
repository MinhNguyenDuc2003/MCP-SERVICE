import { useQuery } from '@tanstack/react-query'
import { Card, Col, DatePicker, Row, Statistic, Table, Typography } from 'antd'
import dayjs, { type Dayjs } from 'dayjs'
import { useState } from 'react'

import { getUsageFreshness, getUsageSummary } from '@/api/usage'
import { QUERY_KEY } from '@/constants/query'
import type { TokenUsageSummary } from '@/types/models/usage'

const { Title, Text } = Typography
const { RangePicker } = DatePicker

export default function UsagePage() {
  const [dateRange, setDateRange] = useState<[Dayjs, Dayjs]>([
    dayjs().subtract(7, 'days'),
    dayjs(),
  ])

  const { data: summary, isFetching } = useQuery({
    queryKey: [QUERY_KEY.USAGE_SUMMARY, dateRange[0].format('YYYY-MM-DD'), dateRange[1].format('YYYY-MM-DD')],
    queryFn: () =>
      getUsageSummary({
        fromDate: dateRange[0].format('YYYY-MM-DD'),
        toDate: dateRange[1].format('YYYY-MM-DD'),
      }),
  })

  const { data: freshness } = useQuery({
    queryKey: [QUERY_KEY.USAGE_FRESHNESS],
    queryFn: getUsageFreshness,
  })

  const totalPrompt = summary?.reduce((a, b) => a + (b.promptTokens ?? 0), 0) ?? 0
  const totalCompletion = summary?.reduce((a, b) => a + (b.completionTokens ?? 0), 0) ?? 0
  const totalAll = summary?.reduce((a, b) => a + (b.totalTokens ?? 0), 0) ?? 0

  const columns = [
    { title: 'Agent ID', dataIndex: 'agentId', ellipsis: true },
    { title: 'User', dataIndex: 'userId' },
    { title: 'Prompt Tokens', dataIndex: 'promptTokens', align: 'right' as const },
    { title: 'Completion Tokens', dataIndex: 'completionTokens', align: 'right' as const },
    { title: 'Total Tokens', dataIndex: 'totalTokens', align: 'right' as const },
    { title: 'Date', dataIndex: 'date' },
  ]

  return (
    <div>
      <div className="flex justify-between items-center mb-4">
        <Title level={4} style={{ margin: 0 }}>
          Token Usage
        </Title>
        {freshness && (
          <Text type="secondary" className="text-sm">
            Last updated: {freshness}
          </Text>
        )}
      </div>

      <div className="mb-4">
        <RangePicker
          value={dateRange}
          onChange={(v) => {
            if (v?.[0] && v?.[1]) setDateRange([v[0], v[1]])
          }}
        />
      </div>

      <Row gutter={[16, 16]} className="mb-4">
        <Col xs={24} sm={8}>
          <Card>
            <Statistic title="Total Prompt Tokens" value={totalPrompt} />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic title="Total Completion Tokens" value={totalCompletion} />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card>
            <Statistic title="Total Tokens" value={totalAll} valueStyle={{ color: '#0074F6' }} />
          </Card>
        </Col>
      </Row>

      <Card title="Usage Details">
        <Table
          rowKey={(r: TokenUsageSummary) => `${r.agentId}-${r.userId}-${r.date}`}
          columns={columns}
          dataSource={summary}
          loading={isFetching}
          pagination={{ pageSize: 20 }}
        />
      </Card>
    </div>
  )
}
