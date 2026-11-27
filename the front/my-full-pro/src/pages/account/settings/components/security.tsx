import { LockOutlined } from '@ant-design/icons';
import { ProForm, ProFormText } from '@ant-design/pro-components';
import type { ProFormInstance } from '@ant-design/pro-components';
import { history, useModel } from '@umijs/max';
import { List, message, Modal } from 'antd';
import React, { useRef, useState } from 'react';
import { outLogin, updatePassword } from '@/services/ant-design-pro/api';

/** 手机号脱敏：13812345678 -> 138****5678 */
const maskPhone = (phone?: string) =>
  phone && phone.length >= 7 ? `${phone.slice(0, 3)}****${phone.slice(-4)}` : phone || '未绑定';

/** 邮箱脱敏：antdesign@alipay.com -> ant***@alipay.com */
const maskEmail = (email?: string) => {
  if (!email) {
    return '未绑定';
  }
  const [name, domain] = email.split('@');
  if (!domain) {
    return email;
  }
  return `${name.slice(0, 3)}***@${domain}`;
};

const SecurityView: React.FC = () => {
  // 手机/邮箱直接从全局状态读，不用再请求一次
  const { initialState } = useModel('@@initialState');
  const currentUser = initialState?.currentUser;

  const [open, setOpen] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const formRef = useRef<ProFormInstance | undefined>(undefined);

  const handleFinish = async (values: API.UpdatePasswordParams) => {
    setSubmitting(true);
    try {
      const ok = await updatePassword(values);
      if (!ok) {
        message.error('修改失败，请检查原密码是否正确');
        return;
      }
      message.success('密码修改成功，请重新登录');
      setOpen(false);
      // 密码变了，让用户重新登录一次最稳妥
      try {
        await outLogin();
      } catch {
        // 后端退出失败也要让用户走人，不能卡在弹窗里
      }
      history.push('/user/login');
    } catch {
      // 后端的错误信息已经由 requestErrorConfig 统一弹出来了，这里不重复弹
    } finally {
      setSubmitting(false);
    }
  };

  const data = [
    {
      title: '账户密码',
      description: '建议定期更换密码，保护账号安全',
      actions: [
        <a key="Modify" onClick={() => setOpen(true)}>
          修改
        </a>,
      ],
    },
    {
      title: '密保手机',
      description: `已绑定手机：${maskPhone(currentUser?.phone)}`,
      actions: [<a key="Modify">更换</a>],
    },
    {
      title: '备用邮箱',
      description: `已绑定邮箱：${maskEmail(currentUser?.email)}`,
      actions: [<a key="Modify">更换</a>],
    },
  ];

  return (
    <>
      <List
        itemLayout="horizontal"
        dataSource={data}
        renderItem={(item) => (
          <List.Item actions={item.actions}>
            <List.Item.Meta title={item.title} description={item.description} />
          </List.Item>
        )}
      />

      <Modal
        title="修改密码"
        open={open}
        // 点确定时交给表单去 submit，校验不过就不会触发 onFinish
        onOk={() => formRef.current?.submit()}
        confirmLoading={submitting}
        onCancel={() => setOpen(false)}
        maskClosable={false}
        // 每次打开清空上次的输入，避免残留
        afterOpenChange={(visible) => {
          if (visible) {
            formRef.current?.resetFields();
          }
        }}
      >
        <ProForm
          formRef={formRef}
          layout="vertical"
          // Modal 自己有确定/取消，这里关掉表单自带的提交按钮，否则会出现两套按钮
          submitter={false}
          onFinish={handleFinish}
        >
          <ProFormText.Password
            name="oldPassword"
            label="原密码"
            fieldProps={{ size: 'large', prefix: <LockOutlined /> }}
            rules={[{ required: true, message: '请输入原密码' }]}
          />
          <ProFormText.Password
            name="newPassword"
            label="新密码"
            fieldProps={{ size: 'large', prefix: <LockOutlined /> }}
            rules={[
              { required: true, message: '请输入新密码' },
              { min: 8, message: '密码长度不能小于 8 位' },
            ]}
          />
          <ProFormText.Password
            name="checkPassword"
            label="确认新密码"
            fieldProps={{ size: 'large', prefix: <LockOutlined /> }}
            rules={[
              { required: true, message: '请再次输入新密码' },
              ({ getFieldValue }) => ({
                validator(_, value) {
                  if (!value || getFieldValue('newPassword') === value) {
                    return Promise.resolve();
                  }
                  return Promise.reject(new Error('两次输入的密码不一致'));
                },
              }),
            ]}
          />
        </ProForm>
      </Modal>
    </>
  );
};

export default SecurityView;
