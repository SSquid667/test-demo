import { LockOutlined, UserOutlined } from '@ant-design/icons';
import { LoginForm, ProFormText } from '@ant-design/pro-components';
import { Helmet, history } from '@umijs/max';
import { message } from 'antd';
import { createStyles } from 'antd-style';
import React from 'react';
import { userRegister } from '@/services/ant-design-pro/api'; // 替换为你的注册接口
import Settings from '../../../../config/defaultSettings';

const useStyles = createStyles(() => {
  return {
    container: {
      display: 'flex',
      flexDirection: 'column',
      height: '100vh',
      overflow: 'auto',
      backgroundImage:
        "url('https://mdn.alipayobjects.com/yuyan_qk0oxh/afts/img/V-_oS6r-i7wAAAAAAAAAAAAAFl94AQBr')",
      backgroundSize: '100% 100%',
    },
  };
});

const Register: React.FC = () => {
  const { styles } = useStyles();

  const handleSubmit = async (values: API.RegisterParams) => {
    try {
      // checkPassword 必须一起提交：后端四个字段缺一个就直接返回 null（空响应体）
      const newUserId = await userRegister({
        userAccount: values.userAccount,
        userPassword: values.userPassword,
        checkPassword: values.checkPassword,
        planetCode: values.planetCode
      });
      // 后端返回新用户 id（正整数）才算成功，-1 是校验失败
      if (typeof newUserId === 'number' && newUserId > 0) {
        message.success('注册成功，即将跳转登录页');
        setTimeout(() => {
          history.push('/user/login');
        }, 1000);
      } else if (newUserId === -1) {
        message.error('注册失败，账号可能已存在或含特殊字符');
      } else {
        message.error('注册失败，请稍后重试');
      }
    } catch {
      message.error('注册失败，请稍后重试');
    }
  };

  return (
    <div className={styles.container}>
      <Helmet>
        <title>注册 - {Settings.title}</title>
      </Helmet>
      <div style={{ flex: '1', padding: '32px 0' }}>
        <LoginForm
          contentStyle={{ minWidth: 280, maxWidth: '75vw' }}
          logo={<img alt="logo" src="/logo.svg" />}
          title={Settings.title}
          subTitle="用户中心注册"
          submitter={{
            searchConfig: { submitText: '注册' },
            resetButtonProps: false, // 注册页隐藏重置按钮，不需要可删除此行
          }}
          onFinish={async (values) => {
            await handleSubmit(values as API.RegisterParams);
          }}
        >
          <ProFormText
            name="userAccount"
            fieldProps={{ size: 'large', prefix: <UserOutlined /> }}
            placeholder="请输入账号"
            rules={[
              { required: true, message: '请输入账号!' },
              { min: 4, message: '账号长度不能小于 4 位' },
            ]}
          />
          <ProFormText
            name="planetCode"
            fieldProps={{ size: 'large', prefix: <UserOutlined /> }}
            placeholder="请输入星球编号"
            rules={[
              { required: true, 
                message: '星球编号是必填项!' },
            ]}
          />
          <ProFormText.Password
            name="userPassword"
            fieldProps={{ size: 'large', prefix: <LockOutlined /> }}
            placeholder="请输入密码"
            rules={[
              { required: true, message: '请输入密码!' },
              { min: 8, message: '密码长度不能小于 8 位' },
            ]}
          />
          <ProFormText.Password
            name="checkPassword"
            fieldProps={{ size: 'large', prefix: <LockOutlined /> }}
            placeholder="请再次输入密码"
            rules={[
              { required: true, message: '请输入密码!' },
              { min: 8, message: '密码长度不能小于 8 位' },
              ({ getFieldValue }) => ({
                validator(_, value) {
                  if (!value || getFieldValue('userPassword') === value) {
                    return Promise.resolve();
                  }
                  return Promise.reject(new Error('两次输入的密码不一致'));
                },
              }),
            ]}
          />
        </LoginForm>
      </div>
    </div>
  );
};

export default Register;
