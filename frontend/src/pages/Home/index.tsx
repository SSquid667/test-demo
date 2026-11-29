import { PageContainer, ProCard } from '@ant-design/pro-components';
import { history, useModel } from '@umijs/max';
import { Button, Descriptions, Space, Tag, Typography } from 'antd';

const HomePage: React.FC = () => {
  const { initialState } = useModel('@@initialState');
  const { currentUser } = initialState || {};

  const displayName =
    currentUser?.userName || currentUser?.userAccount || '当前用户';
  const isAdmin = currentUser?.userRole === 1;

  return (
    <PageContainer ghost>
      <ProCard title="用户中心" bordered headerBordered>
        <Typography.Title level={3} style={{ marginTop: 0 }}>
          欢迎，{displayName}
        </Typography.Title>

        <Typography.Paragraph type="secondary">
          当前系统支持用户注册、登录、Session
          鉴权、管理员用户管理以及个人资料维护。
        </Typography.Paragraph>

        <Descriptions column={1} size="small">
          <Descriptions.Item label="登录账号">
            {currentUser?.userAccount || '未获取'}
          </Descriptions.Item>
          <Descriptions.Item label="用户昵称">
            {currentUser?.userName || '未设置'}
          </Descriptions.Item>
          <Descriptions.Item label="用户角色">
            {isAdmin ? '管理员' : '普通用户'}
          </Descriptions.Item>
          <Descriptions.Item label="账号状态">
            <Tag color={currentUser?.userStatus === 0 ? 'green' : 'red'}>
              {currentUser?.userStatus === 0 ? '正常' : '异常'}
            </Tag>
          </Descriptions.Item>
        </Descriptions>

        <Space wrap style={{ marginTop: 16 }}>
          {isAdmin && (
            <Button
              type="primary"
              onClick={() => history.push('/admin/user')}
            >
              进入用户管理
            </Button>
          )}
        </Space>
      </ProCard>

      <ProCard
        title="已实现功能"
        bordered
        headerBordered
        style={{ marginTop: 16 }}
      >
        <Space wrap size={[8, 8]}>
          <Tag color="blue">用户注册</Tag>
          <Tag color="blue">用户登录</Tag>
          <Tag color="blue">Session 鉴权</Tag>
          <Tag color="blue">退出登录</Tag>
          <Tag color="blue">用户分页</Tag>
          <Tag color="blue">用户搜索</Tag>
          <Tag color="blue">逻辑删除</Tag>
          <Tag color="blue">资料与密码修改</Tag>
        </Space>
      </ProCard>
    </PageContainer>
  );
};

export default HomePage;