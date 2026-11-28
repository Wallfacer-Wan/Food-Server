-- ============================================================
-- Food 社区 · 初始表结构 (第 1 期：核心域)
-- 说明：新版从空库起步，不迁移旧库数据。密码算法为 BCrypt。
-- ============================================================

CREATE TABLE `user`
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(64)  NOT NULL COMMENT '账号',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    nickname    VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
    image       VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    fan         INT          NOT NULL DEFAULT 0 COMMENT '粉丝数',
    attention   INT          NOT NULL DEFAULT 0 COMMENT '关注数',
    token       VARCHAR(128) DEFAULT NULL COMMENT 'IM token(预留)',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

CREATE TABLE `post`
(
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '菜谱ID',
    title      VARCHAR(200) NOT NULL COMMENT '标题',
    image      VARCHAR(512) DEFAULT NULL COMMENT '封面URL',
    user_id    BIGINT       NOT NULL COMMENT '发帖用户ID',
    nickname   VARCHAR(64)  DEFAULT NULL COMMENT '作者昵称(冗余)',
    username   VARCHAR(64)  DEFAULT NULL COMMENT '作者账号(冗余)',
    history    TEXT COMMENT '故事',
    content    TEXT COMMENT '内容',
    ingredient TEXT COMMENT '食材JSON',
    nutrition  VARCHAR(512) DEFAULT NULL COMMENT '营养信息',
    type       INT          DEFAULT 0 COMMENT '菜谱类型',
    likes      INT          NOT NULL DEFAULT 0 COMMENT '点赞数',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_post_user (user_id),
    KEY idx_post_type (type),
    KEY idx_post_create (create_time)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='菜谱表';

CREATE TABLE `measure`
(
    id      BIGINT       NOT NULL AUTO_INCREMENT COMMENT '步骤ID',
    number  INT          NOT NULL COMMENT '步骤号',
    content TEXT COMMENT '步骤说明',
    picture VARCHAR(512) DEFAULT NULL COMMENT '步骤图URL',
    post_id BIGINT       NOT NULL COMMENT '菜谱ID',
    PRIMARY KEY (id),
    KEY idx_measure_post (post_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='菜谱步骤表';

CREATE TABLE `comment`
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    user_id     BIGINT       NOT NULL COMMENT '评论用户ID',
    username    VARCHAR(64)  DEFAULT NULL COMMENT '评论用户账号',
    nickname    VARCHAR(64)  DEFAULT NULL COMMENT '评论用户昵称',
    post_id     BIGINT       NOT NULL COMMENT '菜谱ID',
    content     VARCHAR(1000) NOT NULL COMMENT '评论内容',
    parent_id   BIGINT       NOT NULL DEFAULT 0 COMMENT '父评论ID(0为顶层)',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_comment_post (post_id),
    KEY idx_comment_parent (parent_id),
    KEY idx_comment_user (user_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='评论表';

CREATE TABLE `attention`
(
    id           BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    fan_id       BIGINT NOT NULL COMMENT '关注人ID',
    attention_id BIGINT NOT NULL COMMENT '被关注人ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_attention_pair (fan_id, attention_id),
    KEY idx_attention_target (attention_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='关注关系表';
