#!/bin/bash
# Runs once, only when the MySQL data volume is empty (first start).
# Creates the QA database (<DB_NAME>_qa, e.g. leave_management_qa) and gives the app user access.
# The dev database and the app user are already created by the image from MYSQL_DATABASE / MYSQL_USER.
set -euo pipefail

mysql -u root -p"${MYSQL_ROOT_PASSWORD}" <<-SQL
    CREATE DATABASE IF NOT EXISTS \`${MYSQL_DATABASE}_qa\`;
    GRANT ALL PRIVILEGES ON \`${MYSQL_DATABASE}_qa\`.* TO '${MYSQL_USER}'@'%';
SQL
