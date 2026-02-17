CREATE TABLE IF NOT EXISTS user_profile (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  timezone VARCHAR(60) NOT NULL DEFAULT 'Asia/Shanghai',
  work_hours JSON NULL,
  chronotype VARCHAR(20) NULL,
  energy_curve JSON NULL,
  default_task_duration INT NULL,
  focus_block_minutes INT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uq_user_profile_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS user_availability (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  day_of_week TINYINT NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  source VARCHAR(20) NOT NULL DEFAULT 'manual',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_availability_user (user_id, day_of_week)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS agent_plan (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  plan_date DATE NOT NULL,
  plan_json JSON NULL,
  score DECIMAL(5,2) NULL,
  version INT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_plan_user_date (user_id, plan_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS agent_recommendation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  plan_id BIGINT NOT NULL,
  todo_id BIGINT NOT NULL,
  start_at DATETIME NULL,
  end_at DATETIME NULL,
  reason VARCHAR(255) NULL,
  confidence DECIMAL(4,2) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_reco_plan (plan_id),
  KEY idx_reco_todo (todo_id),
  CONSTRAINT fk_reco_plan FOREIGN KEY (plan_id) REFERENCES agent_plan(id) ON DELETE CASCADE,
  CONSTRAINT fk_reco_todo FOREIGN KEY (todo_id) REFERENCES todo(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS user_feedback (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  todo_id BIGINT NULL,
  plan_id BIGINT NULL,
  action VARCHAR(30) NOT NULL,
  reason VARCHAR(255) NULL,
  rating INT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_feedback_user (user_id),
  KEY idx_feedback_plan (plan_id),
  CONSTRAINT fk_feedback_plan FOREIGN KEY (plan_id) REFERENCES agent_plan(id) ON DELETE SET NULL,
  CONSTRAINT fk_feedback_todo FOREIGN KEY (todo_id) REFERENCES todo(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET @sql := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'todo'
        AND COLUMN_NAME = 'estimated_minutes'
    ),
    'SELECT 1',
    'ALTER TABLE todo ADD COLUMN estimated_minutes INT NULL'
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
        AND COLUMN_NAME = 'effort_level'
    ),
    'SELECT 1',
    'ALTER TABLE todo ADD COLUMN effort_level VARCHAR(20) NULL'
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
        AND COLUMN_NAME = 'context'
    ),
    'SELECT 1',
    'ALTER TABLE todo ADD COLUMN context VARCHAR(60) NULL'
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
        AND COLUMN_NAME = 'location'
    ),
    'SELECT 1',
    'ALTER TABLE todo ADD COLUMN location VARCHAR(120) NULL'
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
        AND COLUMN_NAME = 'energy_required'
    ),
    'SELECT 1',
    'ALTER TABLE todo ADD COLUMN energy_required VARCHAR(20) NULL'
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
        AND COLUMN_NAME = 'deadline_strict'
    ),
    'SELECT 1',
    'ALTER TABLE todo ADD COLUMN deadline_strict TINYINT(1) NOT NULL DEFAULT 0'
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
        AND COLUMN_NAME = 'importance_weight'
    ),
    'SELECT 1',
    'ALTER TABLE todo ADD COLUMN importance_weight DECIMAL(5,2) NOT NULL DEFAULT 0'
  )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
