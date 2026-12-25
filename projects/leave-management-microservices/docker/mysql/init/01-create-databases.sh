#!/bin/bash
# Runs once, only when the MySQL data volume is empty (first start).
set -euo pipefail

for db in employee_db leave_db employee_db_qa leave_db_qa; do
    mysql -u root -p"${MYSQL_ROOT_PASSWORD}" <<-SQL
	CREATE DATABASE IF NOT EXISTS \`${db}\`;
	GRANT ALL PRIVILEGES ON \`${db}\`.* TO '${MYSQL_USER}'@'%';
SQL
done
