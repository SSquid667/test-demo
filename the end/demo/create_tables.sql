-- auto-generated definition
create table user
(
    id            bigint auto_increment
        primary key,
    user_name     varchar(256)                       null comment '用户昵称',
    user_account  varchar(256)                       null comment '用户账号',
    avatar_url    varchar(1024)                      null comment '用户头像',
    gender        tinyint                            null comment '性别',
    user_password varchar(256)                       not null comment '密码',
    phone         varchar(256)                       null comment '电话',
    email         varchar(256)                       null comment '邮箱',
    user_status   int      default 0                 null comment '用户账号的状态（0正常）',
    creat_time    datetime default CURRENT_TIMESTAMP null comment '创建时间',
    update_time   datetime default CURRENT_TIMESTAMP null comment '更新时间',
    is_delete     tinyint  default 0                 null,
    user_role     int      default 0                 not null comment '用户权限 0-默认用户 1-管理员',
    planet_code   varchar(512)                       null comment '星球编号',
    constraint uk_user_account unique (user_account),
    constraint uk_planet_code unique (planet_code)
)
    comment '用户表'
    engine = InnoDB
    default charset = utf8mb4;

