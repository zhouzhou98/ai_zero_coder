create table zero_code_app
(
    id           bigint                             not null comment '主键'
        primary key,
    app_name     varchar(256)                       null comment '应用名称',
    cover        text                               null comment '封面url',
    init_prompt  text                               null comment '初始化提示词',
    code_type    int                                null comment '0 原生html 1 原生多文件 2 vue 3 react',
    deploy_sign  varchar(64)                        null comment '部署标识',
    deployed_at  datetime                           null comment '部署时间',
    priority     int      default 0                 null comment '优先级',
    user_id      bigint                             null comment '用户id',
    created_at   datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updated_at   datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    data_version int      default 0                 null comment '版本号'
)
    comment '应用';

INSERT INTO ai_zero_coder.zero_code_app (id, app_name, cover, init_prompt, code_type, deploy_sign, deployed_at, priority, user_id, created_at, updated_at, data_version) VALUES (1202691028805627904, '我需要一个简单的任务记录', null, '我需要一个简单的任务记录工具网站', 0, null, null, 0, 1195440912213614592, '2025-12-28 16:25:52', '2025-12-28 16:25:52', 0);
INSERT INTO ai_zero_coder.zero_code_app (id, app_name, cover, init_prompt, code_type, deploy_sign, deployed_at, priority, user_id, created_at, updated_at, data_version) VALUES (1206670615041249280, '我需要一个简单的任务记录', null, '我需要一个简单的任务记录天气预报的网站', 0, null, null, 0, 1195440912213614592, '2026-01-08 15:59:19', '2026-01-08 15:59:19', 0);
