import { UploadOutlined, UserOutlined } from '@ant-design/icons';
import { ProForm, ProFormSelect, ProFormText } from '@ant-design/pro-components';
import { useModel } from '@umijs/max';
import { Avatar, Button, message, Upload } from 'antd';
import React, { useState } from 'react';
import { updateMyInfo, uploadAvatar } from '@/services/ant-design-pro/api';
import useStyles from './index.style';

/** 和后端保持一致：2MB */
const MAX_AVATAR_SIZE = 2 * 1024 * 1024;

const GENDER_OPTIONS = [
  { label: '女', value: 0 },
  { label: '男', value: 1 },
];

const BaseView: React.FC = () => {
  const { styles } = useStyles();
  // 当前登录用户由 getInitialState 启动时拉取，这里直接读，不再请求模板里的假接口
  const { initialState, setInitialState } = useModel('@@initialState');
  const loginUser = initialState?.currentUser;
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);

  const handleAvatarUpload = async (file: File) => {
    if (!file.type.startsWith('image/')) {
      message.error('只能上传图片');
      return;
    }
    if (file.size > MAX_AVATAR_SIZE) {
      message.error('头像不能超过 2MB');
      return;
    }
    setUploading(true);
    try {
      const updated = await uploadAvatar(file);
      // 后端回传新的 avatarUrl，合并进全局状态后头像立即换掉
      await setInitialState((s) => ({
        ...s,
        currentUser: { ...s?.currentUser, ...updated },
      }));
      message.success('头像已更新');
    } catch {
      // 具体错误信息由 requestErrorConfig 统一弹出
    } finally {
      setUploading(false);
    }
  };

  const handleFinish = async (values: API.UpdateMyInfoParams) => {
    setSaving(true);
    try {
      const updated = await updateMyInfo({
        userName: values.userName,
        email: values.email,
        phone: values.phone,
        gender: values.gender,
      });
      // 后端回传的是更新后的脱敏用户，直接合并进全局状态，头像/昵称处处同步
      await setInitialState((s) => ({
        ...s,
        currentUser: { ...s?.currentUser, ...updated },
      }));
      message.success('保存成功');
    } catch {
      // 具体错误信息由 requestErrorConfig 统一弹出，这里不重复提示
    } finally {
      setSaving(false);
    }
  };

  const avatarUrl = loginUser?.avatarUrl || '';

  return (
    <div className={styles.baseView}>
      <div className={styles.left}>
        <ProForm
          layout="vertical"
          onFinish={handleFinish}
          loading={saving}
          submitter={{
            searchConfig: {
              submitText: '保存',
            },
            render: (_, dom) => dom[1],
          }}
          initialValues={{
            userName: loginUser?.userName ?? '',
            email: loginUser?.email ?? '',
            phone: loginUser?.phone ?? '',
            gender: loginUser?.gender,
          }}
        >
          <ProFormText
            width="md"
            name="userName"
            label="昵称"
            placeholder="没有昵称时个人中心会显示账号"
            fieldProps={{ maxLength: 30, showCount: true }}
          />
          <ProFormText
            width="md"
            name="email"
            label="邮箱"
            placeholder="用于接收通知，可留空"
            rules={[{ type: 'email', message: '邮箱格式不正确' }]}
            fieldProps={{ maxLength: 100 }}
          />
          <ProFormText
            width="md"
            name="phone"
            label="手机号"
            placeholder="11 位手机号，可留空"
            rules={[
              {
                pattern: /^1[3-9]\d{9}$/,
                message: '请输入正确的 11 位手机号',
              },
            ]}
            fieldProps={{ maxLength: 11 }}
          />
          <ProFormSelect
            width="sm"
            name="gender"
            label="性别"
            options={GENDER_OPTIONS}
            placeholder="未设置"
          />
        </ProForm>
      </div>
      <div className={styles.right}>
        <div className={styles.avatar_title}>头像</div>
        <Avatar
          className={styles.avatar}
          size={144}
          shape="circle"
          src={avatarUrl || undefined}
          alt="头像"
          icon={<UserOutlined />}
        />
        {/* 宽度对齐 144px 的头像并居中，按钮就落在头像正下方 */}
        <div className={styles.button_view}>
          <Upload
            showUploadList={false}
            accept="image/png,image/jpeg,image/gif,image/webp"
            beforeUpload={(file) => {
              // 返回 LIST_IGNORE 阻止 antd 自己发请求，走我们封装的接口
              void handleAvatarUpload(file);
              return Upload.LIST_IGNORE;
            }}
            disabled={uploading}
          >
            <Button loading={uploading} icon={<UploadOutlined />}>
              更换头像
            </Button>
          </Upload>
        </div>
      </div>
    </div>
  );
};

export default BaseView;
