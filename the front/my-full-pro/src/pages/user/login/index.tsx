import { LockOutlined, UserOutlined } from '@ant-design/icons';
import { LoginForm, ProFormText } from '@ant-design/pro-components';
import { Helmet, history, useModel } from '@umijs/max';
import { message } from 'antd';
import { createStyles } from 'antd-style';
import React from 'react';
import { userLogin } from '@/services/ant-design-pro/api';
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

const Login: React.FC = () => {
  const { styles } = useStyles();
  const { initialState, setInitialState } = useModel('@@initialState');

  /** 登录成功后重新拉一次当前用户，写进全局状态 */
  const fetchUserInfo = async () => {
    const userInfo = await initialState?.fetchUserInfo?.();
    if (userInfo) {
      await setInitialState((s) => ({ ...s, currentUser: userInfo }));
    }
  };


  const handleSubmit = async (values: API.LoginParams) => {
    try {
      const user = await userLogin({
        userAccount: values.userAccount,
        userPassword: values.userPassword,
      });
      
      if (user?.id) {
        message.success('登录成功');
        await fetchUserInfo();
        // 登录前被路由守卫拦截时，URL 上会带 ?redirect=来源页，登录后跳回去
        const redirect = new URL(window.location.href).searchParams.get('redirect');
        // 只放行站内相对路径，防止 ?redirect=//evil.com 这类外部跳转
        const target = redirect?.startsWith('/') && !redirect.startsWith('//') ? redirect : '/';
        // 延迟到下一轮宏任务，确保 React 状态更新完成
        setTimeout(() => {
          history.push(target);
        }, 0);
        return;
      }
      message.error('登录失败，账号或密码错误');
    } catch (error) {
      message.error('登录失败，请稍后重试');
    }
  };

  return (
    <div className={styles.container}>
      <Helmet>
        <title>登录 - {Settings.title}</title>
      </Helmet>
      <div style={{ flex: '1', padding: '32px 0' }}>
        <LoginForm
          contentStyle={{ minWidth: 280, maxWidth: '75vw' }}
          logo={<img alt="logo" src="/logo.svg" />}
          title={Settings.title}
          subTitle="用户中心"
          onFinish={async (values) => {
            await handleSubmit(values as API.LoginParams);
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
          <ProFormText.Password
            name="userPassword"
            fieldProps={{ size: 'large', prefix: <LockOutlined /> }}
            placeholder="请输入密码"
            rules={[
              { required: true, message: '请输入密码!' },
              { min: 8, message: '密码长度不能小于 8 位' },
            ]}
          />
        </LoginForm>
      </div>
    </div>
  );
};

export default Login;