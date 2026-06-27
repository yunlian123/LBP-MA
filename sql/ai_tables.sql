-- ----------------------------
-- AI应用模块建表脚本
-- ----------------------------

-- ----------------------------
-- 表1：AI模型配置表
-- ----------------------------
drop table if exists ai_model;
create table ai_model (
    model_id        bigint(20)      not null auto_increment    comment '模型ID',
    model_name      varchar(100)    not null                   comment '模型名称',
    model_code      varchar(100)    not null                   comment '模型编码（唯一标识）',
    provider        char(1)         default '0'                comment '供应商（0-OpenAI 1-阿里通义 2-百度文心 3-其他）',
    api_url         varchar(500)    default ''                 comment 'API接口地址',
    api_key         varchar(500)    default ''                 comment 'API密钥',
    model_params    varchar(2000)   default ''                 comment '模型参数（JSON格式）',
    status          char(1)         default '0'                comment '状态（0-启用 1-停用）',
    order_num       int(4)          default 0                  comment '显示顺序',
    create_by       varchar(64)     default ''                 comment '创建者',
    create_time     datetime                                   comment '创建时间',
    update_by       varchar(64)     default ''                 comment '更新者',
    update_time     datetime                                   comment '更新时间',
    remark          varchar(500)    default null               comment '备注',
    primary key (model_id),
    unique key uk_model_code (model_code)
) engine=innodb auto_increment=1 comment = 'AI模型配置表';

-- ----------------------------
-- 初始化-AI模型配置数据
-- ----------------------------
insert into ai_model values(1, 'GPT-4o',        'gpt-4o',        '0', 'https://api.openai.com/v1/chat/completions',  '', '{"temperature":0.7,"max_tokens":4096}', '0', 1, 'admin', sysdate(), '', null, 'OpenAI GPT-4o模型');
insert into ai_model values(2, '通义千问Max',    'qwen-max',      '1', 'https://dashscope.aliyuncs.com/api/v1',       '', '{"temperature":0.8,"max_tokens":2048}', '0', 2, 'admin', sysdate(), '', null, '阿里通义千问Max模型');
insert into ai_model values(3, '文心一言4.0',    'ernie-bot-4',   '2', 'https://aip.baidubce.com/rpc/2.0/ai',         '', '{"temperature":0.7,"max_tokens":2048}', '0', 3, 'admin', sysdate(), '', null, '百度文心一言4.0模型');

-- ----------------------------
-- 表2：AI对话会话表
-- ----------------------------
drop table if exists ai_conversation;
create table ai_conversation (
    id              bigint          not null auto_increment      comment '会话id',
    title           varchar(100)    not null default '新对话'    comment '会话标题',
    user_id         bigint          not null                     comment '用户id',
    model           varchar(50)     not null default 'qwen-plus' comment '使用模型',
    status          tinyint         not null default 1           comment '状态(1正常 0删除)',
    create_by       varchar(64)     default ''                   comment '创建者',
    create_time     datetime        default null                 comment '创建时间',
    update_time     datetime        default null                 comment '更新时间',
    primary key (id),
    key idx_user_id (user_id)
) engine=innodb default charset=utf8mb4 comment='ai对话会话表';

-- ----------------------------
-- 表3：AI对话消息表
-- ----------------------------
drop table if exists ai_message;
create table ai_message (
    id              bigint          not null auto_increment      comment '消息id',
    conversation_id bigint          not null                     comment '会话id',
    role            varchar(20)     not null                     comment '角色(user/assistant)',
    content         longtext        not null                     comment '消息内容',
    tokens          int             default 0                    comment '消耗token数',
    create_time     datetime        default null                 comment '创建时间',
    primary key (id),
    key idx_conversation_id (conversation_id)
) engine=innodb default charset=utf8mb4 comment='ai对话消息表';

-- ----------------------------
-- 菜单初始化：AI应用
-- 表结构: menu_id,menu_name,parent_id,order_num,url,target,menu_type,visible,is_refresh,perms,icon,create_by,create_time,update_by,update_time,remark
-- ----------------------------
-- 一级菜单：AI应用
insert into sys_menu values(2100, 'AI应用', 0, 5, 'ai', null, 'M', '0', '1', null, 'fa fa-robot', 'admin', sysdate(), '', null, 'AI应用管理目录');

-- 二级菜单：模型配置
insert into sys_menu values(2101, '模型配置', 2100, 1, 'ai/model', '', 'C', '0', '1', 'ai:model:list', 'fa fa-cube', 'admin', sysdate(), '', null, 'AI模型配置菜单');

-- 模型配置按钮
insert into sys_menu values(2102, '模型查询', 2101, 1, '#', '', 'F', '0', '1', 'ai:model:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(2103, '模型新增', 2101, 2, '#', '', 'F', '0', '1', 'ai:model:add',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(2104, '模型修改', 2101, 3, '#', '', 'F', '0', '1', 'ai:model:edit',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(2105, '模型删除', 2101, 4, '#', '', 'F', '0', '1', 'ai:model:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(2106, '模型导出', 2101, 5, '#', '', 'F', '0', '1', 'ai:model:export', '#', 'admin', sysdate(), '', null, '');

-- 二级菜单：AI对话
insert into sys_menu values(5, 'AI对话', 0, 0, '/ai/chat', 'menuItem', 'C', '0', '1', '', 'fa fa-user', 'admin', sysdate(), '', null, 'AI对话菜单');
