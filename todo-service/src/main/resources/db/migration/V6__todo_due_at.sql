SET @sql := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'todo'
        AND COLUMN_NAME = 'due_at'
    ),
    'SELECT 1',
    'ALTER TABLE todo ADD COLUMN due_at DATETIME NULL'
  )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE todo
SET due_at = CONCAT(due_date, ' 00:00:00')
WHERE due_at IS NULL AND due_date IS NOT NULL;

SET @sql := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'todo'
        AND INDEX_NAME = 'idx_todo_due_at'
    ),
    'SELECT 1',
    'CREATE INDEX idx_todo_due_at ON todo (user_id, due_at)'
  )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
