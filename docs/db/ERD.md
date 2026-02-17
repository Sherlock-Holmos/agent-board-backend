# Todo System ERD

```mermaid
erDiagram
  TODO_LIST {
    BIGINT id PK
    BIGINT user_id
    VARCHAR name
    VARCHAR color
    INT sort_order
    DATETIME created_at
    DATETIME updated_at
    TINYINT deleted
  }

  TAG {
    BIGINT id PK
    BIGINT user_id
    VARCHAR name
    VARCHAR color
    DATETIME created_at
    DATETIME updated_at
    TINYINT deleted
  }

  TODO {
    BIGINT id PK
    BIGINT user_id
    BIGINT list_id FK
    VARCHAR title
    TEXT description
    VARCHAR list_name
    VARCHAR tags
    TINYINT completed
    VARCHAR priority
    DATE due_date
    DATETIME created_at
    DATETIME updated_at
    TINYINT deleted
    DATETIME deleted_at
  }

  TODO_TAG {
    BIGINT todo_id PK
    BIGINT tag_id PK
    DATETIME created_at
  }

  SUBTASK {
    BIGINT id PK
    BIGINT todo_id FK
    VARCHAR title
    TINYINT completed
    INT sort_order
    DATETIME created_at
    DATETIME updated_at
    TINYINT deleted
  }

  REMINDER {
    BIGINT id PK
    BIGINT todo_id FK
    DATETIME remind_at
    VARCHAR channel
    VARCHAR status
    DATETIME created_at
    DATETIME updated_at
  }

  RECURRENCE_RULE {
    BIGINT id PK
    BIGINT todo_id FK
    TEXT rrule
    VARCHAR timezone
    DATETIME next_run_at
    TINYINT active
    DATETIME created_at
    DATETIME updated_at
  }

  ATTACHMENT {
    BIGINT id PK
    BIGINT todo_id FK
    VARCHAR filename
    VARCHAR url
    VARCHAR mime_type
    BIGINT size_bytes
    DATETIME created_at
  }

  ACTIVITY_LOG {
    BIGINT id PK
    BIGINT todo_id FK
    BIGINT user_id
    VARCHAR action
    JSON payload
    DATETIME created_at
  }

  TODO_LIST ||--o{ TODO : contains
  TODO ||--o{ TODO_TAG : has
  TAG ||--o{ TODO_TAG : used_by
  TODO ||--o{ SUBTASK : owns
  TODO ||--o{ REMINDER : notifies
  TODO ||--o{ RECURRENCE_RULE : repeats
  TODO ||--o{ ATTACHMENT : stores
  TODO ||--o{ ACTIVITY_LOG : logs
```
