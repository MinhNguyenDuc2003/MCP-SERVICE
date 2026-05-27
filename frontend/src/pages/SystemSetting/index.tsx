import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Button, Card, Form, Input, Spin, Typography } from 'antd'
import { useEffect } from 'react'
import { toast } from 'react-toastify'

import { getSystemSetting, updateSystemSetting, type SystemSetting } from '@/api/systemSetting'
import { QUERY_KEY } from '@/constants/query'
import { extractErrorMessage } from '@/utils/helpers'

const { Title } = Typography

export default function SystemSettingPage() {
  const qc = useQueryClient()
  const [form] = Form.useForm()

  const { data, isFetching } = useQuery({
    queryKey: [QUERY_KEY.SETTINGS],
    queryFn: getSystemSetting,
  })

  useEffect(() => {
    if (data) form.setFieldsValue(data)
  }, [data, form])

  const updateMut = useMutation({
    mutationFn: (values: Partial<SystemSetting>) => updateSystemSetting(values),
    onSuccess: () => {
      toast.success('Settings saved')
      void qc.invalidateQueries({ queryKey: [QUERY_KEY.SETTINGS] })
    },
    onError: (e) => toast.error(extractErrorMessage(e)),
  })

  return (
    <div>
      <Title level={4} style={{ marginBottom: 24 }}>
        System Settings
      </Title>
      {isFetching ? (
        <div className="flex justify-center py-12">
          <Spin />
        </div>
      ) : (
        <Card style={{ maxWidth: 600 }}>
          <Form
            form={form}
            layout="vertical"
            onFinish={(v) => updateMut.mutate(v as Partial<SystemSetting>)}
          >
            <Form.Item name="key" label="Key">
              <Input disabled />
            </Form.Item>
            <Form.Item name="value" label="Value">
              <Input.TextArea rows={4} />
            </Form.Item>
            <Form.Item name="description" label="Description">
              <Input.TextArea rows={2} />
            </Form.Item>
            <Form.Item>
              <Button type="primary" htmlType="submit" loading={updateMut.isPending}>
                Save Settings
              </Button>
            </Form.Item>
          </Form>
        </Card>
      )}
    </div>
  )
}
