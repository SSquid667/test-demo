import { currentUser as queryCurrentUser } from '@/services/ant-design-pro/api';
import type { RequestConfig, RunTimeLayoutConfig } from '@umijs/max';
import { history } from '@umijs/max';
import { errorConfig } from './requestErrorConfig';
import {
  AvatarDropdown,
  AvatarName,
} from '@/components/Guide/RightContent/AvatarDropdown';
export async function getInitialState(): Promise<{
  currentUser?: API.CurrentUser;
  fetchUserInfo?: () => Promise<API.CurrentUser | undefined>;
}> {
  const fetchUserInfo = async () => {
    try {
      return await queryCurrentUser({
        skipErrorHandler: true,
      });
    } catch {
      return undefined;
    }
  };

  const publicPaths = ['/user/login', '/user/register'];

  if (!publicPaths.includes(history.location.pathname)) {
    const currentUser = await fetchUserInfo();

    return {
      currentUser,
      fetchUserInfo,
    };
  }

  return {
    fetchUserInfo,
  };
}

export const layout: RunTimeLayoutConfig = ({ initialState }) => {
  return {
    menu: {
      locale: false,
    },
    collapsedButtonRender: false,
     avatarProps: {
      src: initialState?.currentUser?.avatarUrl,
      title: <AvatarName/>,
      render: (_, avatarChildren) => (
        <AvatarDropdown menu>
          {avatarChildren}
        </AvatarDropdown>
      ),
      
    },

    onPageChange: () => {
      const { location } = history;//location为当前路由信息，包含pathname、search等属性，
    //   {
    // pathname: '/admin/user',
    // search: '?current=2',
    // hash: '',
    //   }
      const publicPaths = ['/user/login', '/user/register'];

      if (!initialState?.currentUser && !publicPaths.includes(location.pathname)) {
        history.push({
          pathname: '/user/login',
          search: new URLSearchParams({//redirect参数用于在登录后跳转回原页面
            redirect: location.pathname + location.search,//拼接当前路由的pathname和search参数，形成完整的URL路径
          }).toString(),
        });
      }
    },
  };
};

export const request: RequestConfig = {
  timeout: 10000,
  withCredentials: true,
  ...errorConfig,
};