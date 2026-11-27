import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { useModel } from '@umijs/max';
import { Avatar, Button, message, Popconfirm, Space, Tag, Tooltip } from 'antd';
import dayjs from 'dayjs';
import React, { useRef, useState } from 'react';
import type { UserItem } from './service';
import { deleteUser, getUserList } from './service';

/** 角色取值参考 src/access.ts：只有 userRole === 1 是管理员 */
const ROLE_MAP: Record<number, { text: string; color: string }> = {
  1: { text: '管理员', color: 'gold' },
  0: { text: '普通用户', color: 'blue' },
};

/** 状态含义我这边定不了，先按常规的 0 正常 / 1 禁用写，跟你后端不一致就改这里 */
const STATUS_MAP: Record<number, { text: string; color: string }> = {
  0: { text: '正常', color: 'success' },
  1: { text: '禁用', color: 'error' },
};

/** 数字枚举渲染成 Tag；遇到没登记过的值直接把原始数字显示出来，方便对照后端取值 */
const renderEnumTag = (
  map: Record<number, { text: string; color: string }>,
  value?: number,
) => {
  if (value === undefined || value === null) {
    return '-';
  }
  const hit = map[value];
  return hit ? (
    <Tag color={hit.color}>{hit.text}</Tag>
  ) : (
    <Tag>未知({value})</Tag>
  );
};

const UserManage: React.FC = () => {
  const actionRef = useRef<ActionType | null>(null);
  const { initialState } = useModel('@@initialState');
  const currentUserId = initialState?.currentUser?.id;
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);

  /** 单条和批量都走这里：后端只提供按 id 单个删除，多个 id 就并发打多次 */
  const removeUsers = async (ids: number[]) => {
    if (ids.length === 0) {
      return;
    }
    const results = await Promise.allSettled(
      ids.map((id) => deleteUser({ id })),
    );
    const failed = results.filter((item) => item.status === 'rejected').length;

    if (failed === 0) {
      message.success(`已删除 ${ids.length} 个用户`);
    } else if (failed === ids.length) {
      message.error('删除失败，请稍后重试');
    } else {
      message.warning(`${ids.length - failed} 个删除成功，${failed} 个失败`);
    }

    setSelectedRowKeys([]);
    actionRef.current?.reload();
  };

  const columns: ProColumns<UserItem>[] = [
    {
      title: '账号',
      dataIndex: 'userAccount',
      render: (_, record) => (
        <Space>
          <Avatar size="small" src={record.avatarUrl} />
          <span>{record.userAccount}</span>
        </Space>
      ),
      fieldProps: { placeholder: '请输入账号' },
    },
    {
      title: '星球编号',
      dataIndex: 'planetCode',
      fieldProps: { placeholder: '请输入星球编号' },
    },
    {
      title: '昵称',
      dataIndex: 'userName',
      fieldProps: { placeholder: '请输入昵称' },
    },
    {
      title: '角色',
      dataIndex: 'userRole',
      valueType: 'select',
      valueEnum: {
        1: { text: '管理员' },
        0: { text: '普通用户' },
      },
      render: (_, record) => renderEnumTag(ROLE_MAP, record.userRole),
    },
    {
      title: '状态',
      dataIndex: 'userStatus',
      valueType: 'select',
      valueEnum: {
        0: { text: '正常' },
        1: { text: '禁用' },
      },
      render: (_, record) => renderEnumTag(STATUS_MAP, record.userStatus),
    },
    {
      title: '手机号',
      dataIndex: 'phone',
      hideInSearch: true,
      render: (_, record) => record.phone || '-',
    },
    {
      title: '邮箱',
      dataIndex: 'email',
      hideInSearch: true,
      render: (_, record) => record.email || '-',
    },
    {
      title: '创建时间',
      dataIndex: 'creatTime',
      hideInSearch: true,
      render: (_, record) => {
        // 后端字段也可能是 createTime，两个都兜一下
        const time = record.creatTime ?? (record as any).createTime;
        return time && dayjs(time).isValid()
          ? dayjs(time).format('YYYY-MM-DD HH:mm')
          : '-';
      },
    },
    {
      title: '操作',
      valueType: 'option',
      key: 'option',
      render: (_, record) => {
        const isSelf = record.id === currentUserId;
        return [
          <Popconfirm
            key="delete"
            title="确定删除该用户吗？"
            okButtonProps={{ danger: true }}
            disabled={isSelf}
            onConfirm={() => removeUsers([record.id])}
          >
            <Tooltip title={isSelf ? '不能删除当前登录的账号' : ''}>
              <Button
                type="link"
                size="small"
                danger
                disabled={isSelf}
                style={{ padding: 0 }}
              >
                删除
              </Button>
            </Tooltip>
          </Popconfirm>,
        ];
      },
    },
  ];

  return (
    <PageContainer>
      <ProTable<UserItem>
        headerTitle="用户列表"
        actionRef={actionRef}
        rowKey="id"
        search={{ labelWidth: 'auto' }}
        pagination={{ defaultPageSize: 10, showSizeChanger: true }}
        rowSelection={{
          selectedRowKeys,
          onChange: setSelectedRowKeys,
          getCheckboxProps: (record) => ({
            // 当前登录的账号不允许勾选删除
            disabled: record.id === currentUserId,
          }),
        }}
        toolBarRender={() => [
          <Popconfirm
            key="batchDelete"
            title={`确定删除选中的 ${selectedRowKeys.length} 个用户吗？`}
            okButtonProps={{ danger: true }}
            disabled={selectedRowKeys.length === 0}
            onConfirm={() =>
              removeUsers(selectedRowKeys.map((key) => Number(key)))
            }
          >
            <Button danger disabled={selectedRowKeys.length === 0}>
              批量删除
            </Button>
          </Popconfirm>,
        ]}
        // params 里 ProTable 已经给好了 current / pageSize / 各个搜索字段，
        // 直接透传给后端即可，不用一个个挑出来
        request={async (params) => {
          const res = await getUserList(params);
          // 后端给 { records, total }，ProTable 要 { data, total }，名字转一下
          return { data: res.records, total: res.total };
        }}
        columns={columns}
      />
    </PageContainer>
  );
};

export default UserManage;
