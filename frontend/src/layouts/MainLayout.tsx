import {
  ApiOutlined,
  BarChartOutlined,
  CommentOutlined,
  DashboardOutlined,
  LogoutOutlined,
  RobotOutlined,
  SettingOutlined,
  ToolOutlined,
} from '@ant-design/icons'
import { ProLayout } from '@ant-design/pro-components'
import { useNavigate, useRouterState } from '@tanstack/react-router'
import { Avatar, Dropdown } from 'antd'
import { useTranslation } from 'react-i18next'

import { useAuth } from '@/contexts/AuthContext'

const menuItems = [
  { path: '/', name: 'Dashboard', icon: <DashboardOutlined /> },
  { path: '/agents/', name: 'Agents', icon: <RobotOutlined /> },
  { path: '/tools/', name: 'Tools', icon: <ApiOutlined /> },
  { path: '/conversations/', name: 'Conversations', icon: <CommentOutlined /> },
  { path: '/settings/', name: 'Settings', icon: <SettingOutlined /> },
  { path: '/usage/', name: 'Usage', icon: <BarChartOutlined /> },
]

export default function MainLayout({ children }: { children: React.ReactNode }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const routerState = useRouterState()
  const { t } = useTranslation()

  return (
    <ProLayout
      title="MCP Admin"
      logo={<ToolOutlined style={{ fontSize: 24, color: '#0074F6' }} />}
      layout="side"
      navTheme="light"
      colorPrimary="#0074F6"
      location={{ pathname: routerState.location.pathname }}
      menuDataRender={() => menuItems}
      menuItemRender={(item, dom) => (
        <span onClick={() => navigate({ to: item.path! })} style={{ cursor: 'pointer' }}>
          {dom}
        </span>
      )}
      avatarProps={{
        src: undefined,
        size: 'small',
        title: user?.username,
        render: (_props, dom) => (
          <Dropdown
            menu={{
              items: [
                {
                  key: 'logout',
                  icon: <LogoutOutlined />,
                  label: t('auth.logout'),
                  onClick: () => {
                    logout()
                    void navigate({ to: '/login' as never })
                  },
                },
              ],
            }}
          >
            <span style={{ cursor: 'pointer' }}>
              <Avatar size="small" style={{ backgroundColor: '#0074F6' }}>
                {user?.username?.[0]?.toUpperCase()}
              </Avatar>
              <span style={{ marginLeft: 8 }}>{user?.username}</span>
            </span>
          </Dropdown>
        ),
      }}
    >
      <div style={{ padding: '24px', minHeight: '100%' }}>{children}</div>
    </ProLayout>
  )
}
