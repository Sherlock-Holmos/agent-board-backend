CREATE TABLE IF NOT EXISTS user_profile_base (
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
  UNIQUE KEY uq_profile_base_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS user_profile_recent (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  timezone VARCHAR(60) NULL,
  work_hours JSON NULL,
  chronotype VARCHAR(20) NULL,
  energy_curve JSON NULL,
  default_task_duration INT NULL,
  focus_block_minutes INT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uq_profile_recent_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS user_profile_policy (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  base_weight DECIMAL(4,2) NOT NULL DEFAULT 0.7,
  recent_weight DECIMAL(4,2) NOT NULL DEFAULT 0.3,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uq_profile_policy_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO user_profile_base (user_id, timezone, work_hours, chronotype, energy_curve, default_task_duration, focus_block_minutes, created_at, updated_at)
SELECT user_id, timezone, work_hours, chronotype, energy_curve, default_task_duration, focus_block_minutes, created_at, updated_at
FROM user_profile
ON DUPLICATE KEY UPDATE
  timezone=VALUES(timezone),
  work_hours=VALUES(work_hours),
  chronotype=VALUES(chronotype),
  energy_curve=VALUES(energy_curve),
  default_task_duration=VALUES(default_task_duration),
  focus_block_minutes=VALUES(focus_block_minutes),
  updated_at=VALUES(updated_at);

INSERT INTO user_profile_policy (user_id, base_weight, recent_weight, created_at, updated_at)
SELECT user_id, 0.7, 0.3, NOW(), NOW()
FROM user_profile
ON DUPLICATE KEY UPDATE updated_at=VALUES(updated_at);
