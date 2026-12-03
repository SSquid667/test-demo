import { updateMyInfo,uploadAvatar, } from '@/services/ant-design-pro/api';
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
import { Avatar, Upload } from 'antd';
import { UserOutlined, UploadOutlined } from '@ant-design/icons';
const MAX_AVATAR_SIZE = 2 * 1024 * 1024;

const ALLOWED_AVATAR_TYPES = [
  'image/jpeg',
  'image/png',
  'image/gif',
  'image/webp',
];
const AccountSettings: React.FC = () => {
  const [uploading, setUploading] = React.useState(false);
  const handleAvatarUpload = async (file: File) => {
  if (!ALLOWED_AVATAR_TYPES.includes(file.type)) {
    message.error('只支持 JPG、PNG、GIF、WEBP 格式');
    return Upload.LIST_IGNORE;
  }

  if (file.size > MAX_AVATAR_SIZE) {
    message.error('头像不能超过 2MB');
    return Upload.LIST_IGNORE;
  }

  setUploading(true);

  try {
    const updatedUser = await uploadAvatar(file as File);

    await setInitialState((state) => ({
      ...state,
      currentUser: updatedUser,
    }));

    message.success('头像上传成功');
  } catch {
    message.error('头像上传失败，请稍后重试');
  } finally {
    setUploading(false);
  }

  return Upload.LIST_IGNORE;
}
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
      <div
  style={{
    display: 'flex',
    alignItems: 'center',
    gap: 24,
    marginBottom: 24,
    flexWrap: 'wrap',
  }}
>
  <Avatar
    size={96}
    src={currentUser.avatarUrl}
    icon={<UserOutlined />}
  />

  <div>
    <Upload
      accept="image/jpeg,image/png,image/gif,image/webp"
      beforeUpload={handleAvatarUpload}
      showUploadList={false}
      disabled={uploading}
    >
      <Button
        icon={<UploadOutlined />}
        loading={uploading}
      >
        上传新头像
      </Button>
    </Upload>

    <div
      style={{
        marginTop: 8,
        color: '#888',
      }}
    >
      支持 JPG、PNG、GIF、WEBP，大小不能超过 2MB。
    </div>
  </div>
</div>
      <Form
        layout="vertical"
        style={{ maxWidth: 480 }}
        initialValues={{
          userName: currentUser.userName,
          gender: currentUser.gender,
          phone: currentUser.phone,
          email: currentUser.email,
        }}
        onFinish={handleFinish}//表示把 handleFinish 注册为表单提交成功后的回调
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