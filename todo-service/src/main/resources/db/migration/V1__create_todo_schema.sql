CREATE TABLE IF NOT EXISTS todo_list (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  color VARCHAR(20) NULL,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT(1) NOT NULL DEFAULT 0,
  UNIQUE KEY uq_list_user_name (user_id, name),
  KEY idx_list_user (user_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tag (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(60) NOT NULL,
  color VARCHAR(20) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT(1) NOT NULL DEFAULT 0,
  UNIQUE KEY uq_tag_user_name (user_id, name),
  KEY idx_tag_user (user_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS todo (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  list_id BIGINT NULL,
  title VARCHAR(255) NOT NULL,
  description TEXT NULL,
  list_name VARCHAR(100) NOT NULL DEFAULT '收集箱',
  tags VARCHAR(255) NULL,
  completed TINYINT(1) NOT NULL DEFAULT 0,
  priority VARCHAR(2) NOT NULL DEFAULT 'P4',
  due_date DATE NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT(1) NOT NULL DEFAULT 0,
  deleted_at DATETIME NULL,
  KEY idx_todo_user_status (user_id, deleted, completed),
  KEY idx_todo_due (user_id, due_date),
  KEY idx_todo_list (user_id, list_id),
  KEY idx_todo_list_name (user_id, list_name),
  KEY idx_todo_updated (user_id, updated_at),
  CONSTRAINT fk_todo_list FOREIGN KEY (list_id) REFERENCES todo_list(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET @sql := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'todo'
        AND COLUMN_NAME = 'list_id'
    ),
    'SELECT 1',
    'ALTER TABLE todo ADD COLUMN list_id BIGINT NULL'
  )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'todo'
        AND COLUMN_NAME = 'deleted_at'
    ),
    'SELECT 1',
    'ALTER TABLE todo ADD COLUMN deleted_at DATETIME NULL'
  )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS todo_tag (
  todo_id BIGINT NOT NULL,
  tag_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (todo_id, tag_id),
  KEY idx_todo_tag_tag (tag_id),
  CONSTRAINT fk_todo_tag_todo FOREIGN KEY (todo_id) REFERENCES todo(id) ON DELETE CASCADE,
  CONSTRAINT fk_todo_tag_tag FOREIGN KEY (tag_id) REFERENCES tag(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS subtask (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  todo_id BIGINT NOT NULL,
  title VARCHAR(255) NOT NULL,
  completed TINYINT(1) NOT NULL DEFAULT 0,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT(1) NOT NULL DEFAULT 0,
  KEY idx_subtask_todo (todo_id, deleted),
  CONSTRAINT fk_subtask_todo FOREIGN KEY (todo_id) REFERENCES todo(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS reminder (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  todo_id BIGINT NOT NULL,
  remind_at DATETIME NOT NULL,
  channel VARCHAR(20) NOT NULL DEFAULT 'app',
  status VARCHAR(20) NOT NULL DEFAULT 'pending',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_reminder_todo (todo_id),
  KEY idx_reminder_time (remind_at),
  CONSTRAINT fk_reminder_todo FOREIGN KEY (todo_id) REFERENCES todo(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS recurrence_rule (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  todo_id BIGINT NOT NULL,
  rrule TEXT NOT NULL,
  timezone VARCHAR(60) NOT NULL DEFAULT 'Asia/Shanghai',
  next_run_at DATETIME NULL,
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_recurrence_todo (todo_id),
  KEY idx_recurrence_next (next_run_at),
  CONSTRAINT fk_recurrence_todo FOREIGN KEY (todo_id) REFERENCES todo(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS attachment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  todo_id BIGINT NOT NULL,
  filename VARCHAR(255) NOT NULL,
  url VARCHAR(1024) NOT NULL,
  mime_type VARCHAR(120) NULL,
  size_bytes BIGINT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_attachment_todo (todo_id),
  CONSTRAINT fk_attachment_todo FOREIGN KEY (todo_id) REFERENCES todo(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS activity_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  todo_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  action VARCHAR(60) NOT NULL,
  payload JSON NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_activity_todo (todo_id),
  KEY idx_activity_user (user_id),
  CONSTRAINT fk_activity_todo FOREIGN KEY (todo_id) REFERENCES todo(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO todo_list (user_id, name, created_at, updated_at, deleted)
SELECT DISTINCT user_id, list_name, NOW(), NOW(), 0
FROM todo
WHERE list_name IS NOT NULL AND list_name <> ''
ON DUPLICATE KEY UPDATE updated_at=VALUES(updated_at);

UPDATE todo t
JOIN todo_list l ON l.user_id = t.user_id AND l.name = t.list_name
SET t.list_id = l.id
WHERE t.list_id IS NULL;

INSERT INTO tag (user_id, name, created_at, updated_at, deleted)
SELECT DISTINCT t.user_id, jt.tag, NOW(), NOW(), 0
FROM todo t
JOIN JSON_TABLE(
  CONCAT('["', REPLACE(REPLACE(t.tags, '"', '\\"'), ',', '","'), '"]'),
  '$[*]' COLUMNS(tag VARCHAR(60) PATH '$')
) jt
WHERE t.tags IS NOT NULL AND t.tags <> ''
ON DUPLICATE KEY UPDATE updated_at=VALUES(updated_at);

INSERT IGNORE INTO todo_tag (todo_id, tag_id, created_at)
SELECT t.id, tg.id, NOW()
FROM todo t
JOIN JSON_TABLE(
  CONCAT('["', REPLACE(REPLACE(t.tags, '"', '\\"'), ',', '","'), '"]'),
  '$[*]' COLUMNS(tag VARCHAR(60) PATH '$')
) jt
JOIN tag tg ON tg.user_id = t.user_id AND tg.name = jt.tag
WHERE t.tags IS NOT NULL AND t.tags <> '';
