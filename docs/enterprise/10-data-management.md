# 数据管理（Dev）

## 数据库

- 引擎：MySQL 8.0
- 库名：mybatis_demo
- 用户：Holmes
- 密码：000000
- 端口：3306

## 备份（Dev）

```bash
docker-compose exec mysql mysqldump -u Holmes -p000000 mybatis_demo > backup.sql
```

## 恢复（Dev）

```bash
docker-compose exec -T mysql mysql -u Holmes -p000000 mybatis_demo < backup.sql
```

## 说明

- 以上账号密码仅限开发环境使用。
