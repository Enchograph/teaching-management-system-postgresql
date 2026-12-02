# 高校教学管理系统 JDBC 项目

运行环境：PostgreSQL 16、JDK 17 或更新版本、Maven 3.9+、pgJDBC 42.7.11。

## 初始化与运行

在本目录打开 PowerShell。将 psql 加入 PATH，按本机 PostgreSQL 配置设置连接参数。使用空演示库执行建表和导入。

```powershell
$env:PGHOST = '127.0.0.1'
$env:PGPORT = '5432'
$env:PGUSER = 'postgres'
$securePassword = Read-Host '数据库密码' -AsSecureString
$env:PGPASSWORD = [System.Net.NetworkCredential]::new('', $securePassword).Password
psql -X -v ON_ERROR_STOP=1 -d postgres -f sql/create_database.sql
psql -X -v ON_ERROR_STOP=1 -d course_management -f sql/create_tables.sql
psql -X -v ON_ERROR_STOP=1 -d course_management -f sql/insert_data.sql
$env:DB_URL = "jdbc:postgresql://$($env:PGHOST):$($env:PGPORT)/course_management"
$env:DB_USER = $env:PGUSER
$env:DB_PASSWORD = $env:PGPASSWORD
mvn -B -ntp -DskipTests package
mvn -q exec:java
```

入口为 `Main`。菜单 1–4 为学生 CRUD，菜单 5–6 为学生成绩单和教学班统计，菜单 7–9 为选课、退课和录分。查询学生 `S2026001` 可得到两条成绩记录。

### 源码结构

- `src/util/DBUtil.java` 管理数据库连接和异常提示。
- `src/dao/StudentDAO.java` 管理学生资料，`CourseDAO.java` 查询学生课程成绩，`TeacherDAO.java` 查询授课班级统计，`EnrollmentDAO.java` 执行选课、退课和录分的 SQL。
- `src/service/EnrollmentService.java` 管理批量选课事务，`src/Main.java` 提供菜单。
- `tests/` 保存 CLI 和数据库集成测试。

## 测试

测试只能连接独立的 `course_management_test` 库，会清空其六张表并重载样本。

```powershell
psql -X -v ON_ERROR_STOP=1 -d postgres -c "CREATE DATABASE course_management_test ENCODING 'UTF8' TEMPLATE template0"
psql -X -v ON_ERROR_STOP=1 -d course_management_test -f sql/create_tables.sql -f sql/insert_data.sql
$env:DB_URL = "jdbc:postgresql://$($env:PGHOST):$($env:PGPORT)/course_management_test"
mvn -B -ntp verify
```

已有测试库时跳过创建，已有表时也跳过建表和初始导入。报告见 `target/surefire-reports/`。
