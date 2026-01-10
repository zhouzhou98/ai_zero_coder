create table zero_code_user
(
    id           bigint                             not null comment '主键'
        primary key,
    username     varchar(32)                        null comment '用户名',
    password     varchar(32)                        null comment '密码',
    user_role    tinyint  default 0                 null comment '用户角色 0 普通用户 1 管理者',
    created_at   datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updated_at   datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    data_version int      default 0                 not null comment '版本号',
    constraint zero_code_user_pk_2
        unique (username)
)
    comment '用户表';

create index zero_code_user_username_password_index
    on zero_code_user (username, password);

INSERT INTO ai_zero_coder.zero_code_user (id, username, password, user_role, created_at, updated_at, data_version) VALUES (1195440912213614592, '18826354908', 'bf66c176ea733465a3ece0bb8fd551c3', 0, '2025-12-08 16:16:29', '2025-12-08 16:16:29', 0);
INSERT INTO ai_zero_coder.zero_code_user (id, username, password, user_role, created_at, updated_at, data_version) VALUES (1196486207265402880, '18826354918', 'bf66c176ea733465a3ece0bb8fd551c3', 0, '2025-12-11 13:30:07', '2025-12-11 13:30:07', 0);
