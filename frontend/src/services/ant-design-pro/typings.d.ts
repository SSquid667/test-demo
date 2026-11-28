// @ts-ignore
/* eslint-disable */

declare namespace API {
  type CurrentUser = {
    // ===== 后端 User 实体字段 =====
    id?: number;
    userAccount?: string;
    userName?: string;
    avatarUrl?: string;
    gender?: number;
    phone?: string;
    email?: string;
    userStatus?: number;
    creatTime?: string;
    updateTime?: string;
    userRole?: number;
    planetCode?: string;
    // ===== Pro 模板自带字段（保留，防止其它组件报错）=====
    name?: string;
    avatar?: string;
    userid?: string;
    email?: string;
    signature?: string;
    title?: string;
    group?: string;
    tags?: { key?: string; label?: string }[];
    notifyCount?: number;
    unreadCount?: number;
    country?: string;
    access?: string;
    geographic?: {
      province?: { label?: string; key?: string };
      city?: { label?: string; key?: string };
    };
    address?: string;
    phone?: string;
  };

  type LoginResult = {
    status?: string;
    type?: string;
    currentAuthority?: string;
  };

  type PageParams = {
    current?: number;
    pageSize?: number;
  };

  type RuleListItem = {
    key?: number;
    disabled?: boolean;
    href?: string;
    avatar?: string;
    name?: string;
    owner?: string;
    desc?: string;
    callNo?: number;
    status?: number;
    updatedAt?: string;
    createdAt?: string;
    progress?: number;
  };

  type RuleList = {
    data?: RuleListItem[];
    /** 列表的内容总数 */
    total?: number;
    success?: boolean;
  };

  type FakeCaptcha = {
    code?: number;
    status?: string;
  };

  type LoginParams = {
    userAccount?: string;
    userPassword?: string;

    username?: string;
    password?: string;
    autoLogin?: boolean;
    type?: string;
  };

  type RegisterParams = {
    userAccount?: string;
    userPassword?: string;
    /** 确认密码，仅前端校验（两次输入是否一致），不提交给后端 */
    checkPassword?: string;
    planetCode?: string;
  };

  type ErrorResponse = {
    /** 业务约定的错误码 */
    errorCode: string;
    /** 业务上的错误信息 */
    errorMessage?: string;
    /** 业务上的请求是否成功 */
    success?: boolean;
  };

  type NoticeIconList = {
    data?: NoticeIconItem[];
    /** 列表的内容总数 */
    total?: number;
    success?: boolean;
  };

  type NoticeIconItemType = 'notification' | 'message' | 'event';

  type NoticeIconItem = {
    id?: string;
    extra?: string;
    key?: string;
    read?: boolean;
    avatar?: string;
    title?: string;
    status?: string;
    datetime?: string;
    description?: string;
    type?: NoticeIconItemType;
  };
  type PageResult<T> = {
  records: T[]; // 当前页数据列表
  total: number; // 总条数
  current: number; // 当前页码
  size: number; // 每页条数
  pages: number; //总页数
};

/**
 * 列表中单条用户数据（后端返回records里面的每一项）
 */
type UserItem = {
  id?: number;
  userName?: string;
  userAccount?: string;
  avatarUrl?: string;
  gender?: number;
  phone?: string;
  email?: string;
  userStatus?: number;
  userRole?: number;
  creatTime?: string;
  updateTime?: string;
};

/**
 * 查询参数类型（前端传给后端的params，current/pageSize/搜索条件）
 */
type UserListQuery = {
  current?: number;
  pageSize?: number;
  userAccount?: string;
  userName?: string;
  userRole?: number;
  userStatus?: number;
  phone?: string;
  email?: string;
};
 type UpdatePasswordParams = {
    oldPassword?: string;
    newPassword?: string;
    /** 确认密码，仅前端校验一致性，也会一起提交给后端 */
    checkPassword?: string;
  };
  /** 修改个人信息：只包含后端允许改的字段（账号/密码/角色不在这里） */
  type UpdateMyInfoParams = {
    userName?: string;
    avatarUrl?: string;
    /** 0 女 1 男 */
    gender?: number;
    phone?: string;
    email?: string;
  };
}
