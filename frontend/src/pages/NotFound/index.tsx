import { Button, Result } from 'antd'
import { useNavigate } from '@tanstack/react-router'

export default function NotFoundPage() {
  const navigate = useNavigate()
  return (
    <Result
      status="404"
      title="404"
      subTitle="Page not found"
      extra={
        <Button type="primary" onClick={() => void navigate({ to: '/' })}>
          Back Home
        </Button>
      }
    />
  )
}
