import { UserOutlined } from '@ant-design/icons';
import { history, useModel } from '@umijs/max';
import {
  Avatar,
  Button,
  Card,
  Descriptions,
  Space,
  Tag,
} from 'antd';
import React from 'react';
import dayjs from 'dayjs';
const formatDateTime = (value?: string) => {
  if (!value) {
    return '-';
  }

  return dayjs(value).format('YYYY-MM-DD HH:mm:ss');
};
const AccountCenter: React.FC = () => {
    const { initialState } = useModel('@@initialState');
    const currentUser = initialState?.currentUser;
    if(!currentUser || !currentUser.id) {
        return <Card loading/>;
    }
    const genderText = currentUser.gender === 1 ? '男' : currentUser.gender === 0 ? '女' : '未知';
    const roleText = currentUser.userRole === 1 ? '管理员' : currentUser.userRole === 0 ? '普通用户' : '未知';
    const items = [
        {
            key: 'userAccount',
            label: '账号',
            children: currentUser.userAccount||'--'
        },
        {
      key: 'userName',
      label: '昵称',
      children: currentUser.userName || '未设置',
    },
    {
      key: 'gender',
      label: '性别',
      children: genderText,
    },
    {
      key: 'phone',
      label: '手机号',
      children: currentUser.phone || '未设置',
    },
    {
      key: 'email',
      label: '邮箱',
      children: currentUser.email || '未设置',
    },
    {
      key: 'planetCode',
      label: '星球编号',
      children: currentUser.planetCode || '-',
    },
    {
      key: 'userRole',
      label: '角色',
      children: roleText,
    },
    {
      key: 'creatTime',
      label: '注册时间',
      children: formatDateTime(currentUser.creatTime) || '-',
    }
    ];
    return (
        <Card
      title="个人中心"
      extra={
        <Button
          type="primary"
          onClick={() => history.push('/account/settings')}
        >
          编辑资料
        </Button>
      }
    >
      <Space align="start" size="large" wrap>
        <Avatar
          size={88}
          src={currentUser.avatarUrl}
          icon={<UserOutlined />}
        />

        <Space direction="vertical" size={8}>
          <strong style={{ fontSize: 22 }}>
            {currentUser.userName || currentUser.userAccount}
          </strong>

          <Space wrap>
            <Tag color={currentUser.userRole === 1 ? 'gold' : 'blue'}>
              {roleText}
            </Tag>
            <Tag>{genderText}</Tag>
          </Space>
        </Space>
      </Space>

      <Descriptions
        style={{ marginTop: 24 }}
        bordered
        column={1}
        items={items}
      />
    </Card>
    );
}
export default AccountCenter;