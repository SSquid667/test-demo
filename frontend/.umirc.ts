import { defineConfig } from '@umijs/max';

export default defineConfig({
  antd: {},
  access: {},
  model: {},
  initialState: {},
  request: {},
  layout: {
    title: '@umijs/max',
  },
  routes: [
    {
    path: '/',
    redirect: '/home',
  },
  {
    name: '首页',
    path: '/home',
    component: './Home',
  },
  {
    path: '/user/login',
    layout: false,
    component: './user/login',
  },
  {
    path: '/user/register',
    layout: false,
    component: './user/register',
  },
  {
    name: '用户管理',
    path: '/admin/user',
    component: './Admin/UserManage',
    access: 'canAdmin',
  },
  ],
  npmClient: 'pnpm',
  proxy:{
    '/api':{
      target:'http://localhost:8080',
      changeOrigin: true,//修改代理请求中的Host请求头
    }
  },
});

