CREATE TABLE IF NOT EXISTS user_preference (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  timezone VARCHAR(60) NULL,
  work_hours JSON NULL,
  chronotype VARCHAR(20) NULL,
  energy_curve JSON NULL,
  default_task_duration INT NULL,
  focus_block_minutes INT NULL,
  preferred_contexts JSON NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uq_user_preference_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
