import {
  MailOutlined,
  MobileOutlined,
  UserOutlined,
} from '@ant-design/icons';
import { PageContainer, ProDescriptions } from '@ant-design/pro-components';
import { useModel } from '@umijs/max';
import { Avatar, Card, Col, Empty, Row, Tag } from 'antd';
import dayjs from 'dayjs';
import React from 'react';

/** 性别取值跟后端确认后再改这里（鱼皮项目里 0/1 的含义容易记反） */
const GENDER_MAP: Record<number, string> = {
  0: '女',
  1: '男',
};

/** 跟 src/access.ts 的 canAdmin 对齐：只有 userRole === 1 是管理员 */
const ROLE_MAP: Record<number, { text: string; color: string }> = {
  1: { text: '管理员', color: 'gold' },
  0: { text: '普通用户', color: 'blue' },
};

const Center: React.FC = () => {
  // 直接读全局状态：getInitialState 启动时已经拉过了，这里不用再请求
  const { initialState } = useModel('@@initialState');
  const currentUser = initialState?.currentUser;

  if (!currentUser) {
    return (
      <PageContainer>
        <Card>
          <Empty description="没有拿到用户信息，请重新登录" />
        </Card>
      </PageContainer>
    );
  }

  const role =
    currentUser.userRole !== undefined ? ROLE_MAP[currentUser.userRole] : undefined;
  // 后端字段名是 creatTime（少个 e），也可能是 createTime，两个都兜一下
  const createTime = currentUser.creatTime ?? (currentUser as any).createTime;

  return (
    <PageContainer>
      <Row gutter={24}>
        {/* 左：名片 */}
        <Col lg={7} md={24} style={{ marginBottom: 24 }}>
          <Card>
            <div style={{ textAlign: 'center' }}>
              <Avatar size={104} src={currentUser.avatarUrl}>
                {/* 没设置头像时用昵称首字母兜底，避免出现破图 */}
                {(currentUser.userName || currentUser.userAccount || '?').charAt(0)}
              </Avatar>
              <div style={{ fontSize: 20, marginTop: 16 }}>
                {currentUser.userName || currentUser.userAccount}
              </div>
              <div style={{ color: 'rgba(0,0,0,0.45)', marginTop: 4 }}>
                @{currentUser.userAccount}
              </div>
              {role && (
                <div style={{ marginTop: 12 }}>
                  <Tag color={role.color}>{role.text}</Tag>
                </div>
              )}
            </div>
          </Card>
        </Col>

        {/* 右：资料 */}
        <Col lg={17} md={24}>
          <Card title="账号资料">
            <ProDescriptions column={2}>
              <ProDescriptions.Item label="账号">
                <UserOutlined /> {currentUser.userAccount}
              </ProDescriptions.Item>
              <ProDescriptions.Item label="昵称">
                {currentUser.userName || '-'}
              </ProDescriptions.Item>
              <ProDescriptions.Item label="邮箱">
                <MailOutlined /> {currentUser.email || '-'}
              </ProDescriptions.Item>
              <ProDescriptions.Item label="手机号">
                <MobileOutlined /> {currentUser.phone || '-'}
              </ProDescriptions.Item>
              <ProDescriptions.Item label="性别">
                {currentUser.gender !== undefined
                  ? GENDER_MAP[currentUser.gender]
                  : '-'}
              </ProDescriptions.Item>
              <ProDescriptions.Item label="注册时间">
                {createTime && dayjs(createTime).isValid()
                  ? dayjs(createTime).format('YYYY-MM-DD HH:mm')
                  : '-'}
              </ProDescriptions.Item>
              {/* 个人简介等后端加上字段后再放开这块 */}
              {/* <ProDescriptions.Item label="个人简介" span={2}>
                {currentUser.profile || '-'}
              </ProDescriptions.Item> */}
            </ProDescriptions>
          </Card>
        </Col>
      </Row>
    </PageContainer>
  );
};

export default Center;
