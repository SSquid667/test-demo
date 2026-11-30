import { updateMyInfo } from '@/services/ant-design-pro/api';
import { useModel } from '@umijs/max';
import {
  Button,
  Card,
  Form,
  Input,
  Radio,
  Space,
  message,
} from 'antd';
import React from 'react';

const AccountSettings: React.FC = () => {
  const { initialState, setInitialState } = useModel('@@initialState');
  const currentUser = initialState?.currentUser;
  const [saving, setSaving] = React.useState(false);

  if (!currentUser) {
    return <Card loading />;
  }

  const handleFinish = async (values: API.UpdateMyInfoParams) => {
    setSaving(true);

    try {
      const updatedUser = await updateMyInfo(values); //调用后端接口更新用户信息

      await setInitialState((state) => ({
        ...state,
        currentUser: updatedUser,
      }));

      message.success('个人资料保存成功');
    } catch {
      message.error('保存失败，请检查输入内容');
    } finally {
      setSaving(false);
    }
  };

  return (
    <Card title="个人设置">
      <Form
        layout="vertical"
        style={{ maxWidth: 480 }}
        initialValues={{
          userName: currentUser.userName,
          gender: currentUser.gender,
          phone: currentUser.phone,
          email: currentUser.email,
        }}
        onFinish={handleFinish}
      >
        <Form.Item
          name="userName"
          label="昵称"
          rules={[
            {
              max: 30,
              message: '昵称不能超过 30 个字符',
            },
          ]}
        >
          <Input placeholder="请输入昵称" allowClear />
        </Form.Item>

        <Form.Item name="gender" label="性别">
          <Radio.Group>
            <Radio value={0}>女</Radio>
            <Radio value={1}>男</Radio>
          </Radio.Group>
        </Form.Item>

        <Form.Item
          name="phone"
          label="手机号"
          rules={[
            {
              pattern: /^1[3-9]\d{9}$/,
              message: '请输入正确的中国大陆手机号',
            },
          ]}
        >
          <Input placeholder="请输入手机号" allowClear />
        </Form.Item>

        <Form.Item
          name="email"
          label="邮箱"
          rules={[
            {
              type: 'email',
              message: '请输入正确的邮箱地址',
            },
          ]}
        >
          <Input placeholder="请输入邮箱" allowClear />
        </Form.Item>

        <Form.Item>
          <Space>
            <Button
              type="primary"
              htmlType="submit"
              loading={saving}
            >
              保存资料
            </Button>
          </Space>
        </Form.Item>
      </Form>
    </Card>
  );
};

export default AccountSettings;