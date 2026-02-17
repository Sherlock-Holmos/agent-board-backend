# Todo Agent Knowledge

## Data Access Policy
- Do NOT generate or execute raw SQL.
- Use todo-service APIs through tools only.
- All writes must go through service APIs for validation and audit.

## Core Fields
- title: task title, required
- description: optional details
- dueDate: yyyy-MM-dd
- listName: list name, default "收集箱"
- tags: comma-separated text
- priority: P1|P2|P3|P4
- completed: true|false

## Tool Mapping
- createTodo: create a new task
- listTodos: list tasks by type (all,today,next7days,inbox,completed,deleted,noDate)
- searchTodos: keyword search
- getTodo: fetch details by id
- updateTodo: update fields by id
- completeTodo: mark completed
- uncompleteTodo: mark uncompleted
- deleteTodo: delete by id
- deleteTodoByTitle: delete by title with confirmation if multiple
- moveTodo: move to list
- getLists: list all lists
- getTags: list all tags

## Date Rules
- Always convert relative dates to yyyy-MM-dd before calling tools.
- If date is not provided, do not ask unless necessary.

## Safety
- If ambiguous (multiple matches), ask for confirmation.
- Never expose userId in responses.
