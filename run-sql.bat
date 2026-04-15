@echo off
chcp 65001 >nul
mysql -u root -p191713 --default-character-set=utf8mb4 CampusHub < "e:\JavaHnist\CampusHub-backend\src\main\resources\sql\create_activity_qa.sql"
