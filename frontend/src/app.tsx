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
      const { location } = history;
      const publicPaths = ['/user/login', '/user/register'];

      if (!initialState?.currentUser && !publicPaths.includes(location.pathname)) {
        history.push({
          pathname: '/user/login',
          search: new URLSearchParams({
            redirect: location.pathname + location.search,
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