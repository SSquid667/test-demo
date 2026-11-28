import { request } from '@umijs/max';

/** 用户列表项：对应后端 User 实体，注意接口不要返回 userPassword */
export type UserItem = {
  id: number;
  userAccount?: string;
  userName?: string;
  planetCode?: string;
  avatarUrl?: string;
  phone?: string;
  email?: string;
  /** 1 = 管理员，其它为普通用户（见 src/access.ts 的 canAdmin） */
  userRole?: number;
  /** 后端状态字段，取值含义待确认 */
  userStatus?: number;
  /** 后端字段名就是 creatTime（少一个 e），不是笔误 */
  creatTime?: string;
  updateTime?: string;
};

/** 后端返回 MyBatis-Plus 的 IPage，序列化后长这样 */
type UserPage = {
  records: UserItem[];
  total: number;
};

/**
 * 分页查询用户
 *
 * GET /api/user/list?current=1&pageSize=10&userAccount=&userName=&userRole=&userStatus=
 *
 * 返回的是后端原始结构 { records, total }；
 * ProTable 要的是 { data, total }，名字不一样，所以在页面里转一下（见 index.tsx）。
 */
export async function getUserList(
  params: {
    current?: number;
    pageSize?: number;
    userAccount?: string;
    userName?: string;
    planetCode?: string;
    userRole?: number;
    userStatus?: number;
  },
  options?: { [key: string]: any },
) {
  return request<UserPage>('/api/user/list', {
    method: 'GET',
    params: { ...params },
    ...(options || {}),
  });
}

/** 删除用户，约定：POST /api/user/delete  body: { id } */
export async function deleteUser(
  body: { id: number },
  options?: { [key: string]: any },
) {
  return request<boolean>('/api/user/delete', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
