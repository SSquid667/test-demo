// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** 获取当前的用户 GET /api/currentUser */
export async function currentUser(options?: { [key: string]: any }) {
  return request<API.CurrentUser>('/api/user/current', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 退出登录接口 POST /api/user/logout */
export async function outLogin(options?: { [key: string]: any }) {
  return request<boolean>('/api/user/logout', {
    method: 'POST',
    ...(options || {}),
  });
}

/** 登录接口 POST /api/login/account */
export async function login(body: API.LoginParams, options?: { [key: string]: any }) {
  return request<API.LoginResult>('/api/login/account', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}   
/** 用户登录 POST /api/user/login */
export async function userLogin(body: API.LoginParams, options?: { [key: string]: any }) {
  return request<API.CurrentUser>('/api/user/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
/** 此处后端没有提供注释 GET /api/notices */
export async function getNotices(options?: { [key: string]: any }) {
  return request<API.NoticeIconList>('/api/notices', {
    method: 'GET',
    ...(options || {}),
  });
}

export async function userRegister(body: API.RegisterParams, options?: { [key: string]: any }) {
  // 后端约定：成功返回新用户 id（正整数），-1 表示校验失败，空响应表示参数缺失
  return request<number>('/api/user/register', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
/** 修改自己的基本信息 POST /api/user/update，成功返回更新后的用户 */
export async function updateMyInfo(
  body: API.UpdateMyInfoParams,
  options?: { [key: string]: any },
) {
  return request<API.CurrentUser>('/api/user/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 上传头像 POST /api/user/update/avatar（multipart/form-data，字段名 file） */
export async function uploadAvatar(file: File, options?: { [key: string]: any }) {
  const formData = new FormData();
  formData.append('file', file);
  return request<API.CurrentUser>('/api/user/update/avatar', {
    method: 'POST',
    // 交给浏览器自己带 boundary，别手动写 Content-Type
    data: formData,
    ...(options || {}),
  });
}

/** 修改密码 POST /api/user/update/password */
export async function updatePassword(
  body: API.UpdatePasswordParams,
  options?: { [key: string]: any },
) {
  return request<boolean>('/api/user/update/password', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}