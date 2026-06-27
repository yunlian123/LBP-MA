-- AI 图像生成任务表
CREATE TABLE IF NOT EXISTS ai_image_task (
    id              VARCHAR(64)  NOT NULL COMMENT '任务ID（UUID）',
    user_id         bigint       NOT NULL COMMENT '用户ID',
    prompt          TEXT         NOT NULL COMMENT '提示词',
    negative_prompt TEXT         DEFAULT NULL COMMENT '反向提示词',
    model           VARCHAR(50)  DEFAULT 'wanx-v1' COMMENT '使用模型',
    width           INT          DEFAULT 1024 COMMENT '图片宽度',
    height          INT          DEFAULT 1024 COMMENT '图片高度',
    status          VARCHAR(20)  DEFAULT 'PENDING' COMMENT '状态：PENDING/RUNNING/COMPLETED/FAILED',
    image_url       VARCHAR(500) DEFAULT NULL COMMENT '生成图片URL',
    error_msg       TEXT         DEFAULT NULL COMMENT '错误信息',
    tokens          INT          DEFAULT 0 COMMENT '消耗token数',
    create_by       VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI图像生成任务表';
