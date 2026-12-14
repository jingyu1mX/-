-- ============================================
-- 智能客服模块：会话与消息持久化
-- ============================================

CREATE TABLE IF NOT EXISTS ai_chat_session (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  user_id       INT NOT NULL COMMENT '对应用户表 user.id',
  title         VARCHAR(128) NOT NULL DEFAULT '新对话' COMMENT '会话标题，取首条消息前 15 字',
  last_message  VARCHAR(512) NULL COMMENT '最后一条消息内容（冗余，便于列表展示）',
  last_time     DATETIME NULL COMMENT '最后活跃时间',
  create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_last (user_id, last_time DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能客服会话';

CREATE TABLE IF NOT EXISTS ai_chat_message (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  session_id    INT NOT NULL COMMENT '外键 ai_chat_session.id',
  user_id       INT NOT NULL COMMENT '冗余，便于按用户快速清理',
  role          VARCHAR(16) NOT NULL COMMENT 'system / user / assistant',
  content       TEXT NOT NULL,
  create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_session_time (session_id, create_time ASC),
  INDEX idx_user_time (user_id, create_time DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能客服消息历史';
