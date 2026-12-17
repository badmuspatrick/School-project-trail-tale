#!/bin/bash
# Starts MariaDB, then TrailTales, in one container for a Render demo.
# The data is rebuilt from database/seed-data.sql on every start.
set -e

export DB_HOST=127.0.0.1 DB_PORT=3306 DB_NAME=trailtales DB_USERNAME=trailtale
# Only used inside this container, so a new one is made on every start
DB_PASSWORD=$(head -c 24 /dev/urandom | base64 | tr -dc 'A-Za-z0-9')
export DB_PASSWORD

mkdir -p /run/mysqld
chown mysql:mysql /run/mysqld

# Small memory settings, because Render's free plan has 512 MB
mariadbd --user=mysql --bind-address=127.0.0.1 \
  --innodb-buffer-pool-size=32M --key-buffer-size=8M \
  --performance-schema=OFF --max-connections=20 &

until mariadb-admin ping --silent; do sleep 1; done

mariadb -e "CREATE DATABASE IF NOT EXISTS trailtales;
CREATE OR REPLACE USER 'trailtale'@'127.0.0.1' IDENTIFIED BY '$DB_PASSWORD';
CREATE OR REPLACE USER 'trailtale'@'localhost' IDENTIFIED BY '$DB_PASSWORD';
GRANT ALL ON trailtales.* TO 'trailtale'@'127.0.0.1';
GRANT ALL ON trailtales.* TO 'trailtale'@'localhost';"

exec java -Xmx192m -XX:+UseSerialGC -XX:MaxMetaspaceSize=128m \
  -jar app.jar \
  --server.port="${PORT:-10000}" \
  --server.forward-headers-strategy=framework \
  --spring.datasource.hikari.maximum-pool-size=5 \
  --logging.level.org.springframework.security=INFO
