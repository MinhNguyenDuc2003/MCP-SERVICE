import { LockOutlined, UserOutlined } from '@ant-design/icons'
import { useNavigate } from '@tanstack/react-router'
import { Button, Card, Form, Input, Typography } from 'antd'
import { useState } from 'react'
import { toast } from 'react-toastify'

import { login } from '@/api/auth'
import { useAuth } from '@/contexts/AuthContext'
import { extractErrorMessage } from '@/utils/helpers'

const { Title } = Typography

interface LoginForm {
  username: string
  password: string
}

export default function LoginPage() {
  const { login: setUser } = useAuth()
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)

  const onFinish = async (values: LoginForm) => {
    setLoading(true)
    try {
      const res = await login({ username: values.username, password: values.password })
      setUser({
        username: res.username ?? values.username,
        roles: res.roles ?? [],
        accessToken: res.accessToken,
      })
      void navigate({ to: '/' })
    } catch (err) {
      toast.error(extractErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50">
      <Card className="w-full max-w-sm shadow-lg">
        <div className="text-center mb-8">
          <Title level={3} style={{ margin: 0, color: '#0074F6' }}>
            MCP Admin
          </Title>
          <Typography.Text type="secondary">Model Context Protocol</Typography.Text>
        </div>
        <Form layout="vertical" onFinish={(v) => void onFinish(v as LoginForm)}>
          <Form.Item name="username" rules={[{ required: true, message: 'Enter username' }]}>
            <Input prefix={<UserOutlined />} placeholder="Username" size="large" />
          </Form.Item>
          <Form.Item name="password" rules={[{ required: true, message: 'Enter password' }]}>
            <Input.Password prefix={<LockOutlined />} placeholder="Password" size="large" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" block size="large" loading={loading}>
              Login
            </Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  )
}
