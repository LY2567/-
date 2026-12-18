-- ============================================================
-- 校园宠物假期寄养与代喂撮合平台 · 数据库初始化脚本
-- MySQL 8.0+ / utf8mb4
-- 执行方式：mysql -uroot -p < sql/init.sql
-- 说明：脚本会重建 pet_boarding 库中的业务表，并写入演示数据。
--       演示账号密码统一为 123456（BCrypt 存储）。
-- ============================================================

CREATE DATABASE IF NOT EXISTS `pet_boarding`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `pet_boarding`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
DROP TABLE IF EXISTS `abnormal_report`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `abnormal_report` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `handle_action` varchar(16) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `handle_remark` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `handled_at` datetime(6) DEFAULT NULL,
  `handler_id` bigint DEFAULT NULL,
  `images` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `order_id` bigint NOT NULL,
  `sitter_id` bigint NOT NULL,
  `status` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `application`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `demand_id` bigint NOT NULL,
  `message` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `sitter_id` bigint NOT NULL,
  `status` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_demand_sitter` (`demand_id`,`sitter_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `boarding_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `boarding_order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `actual_days` int DEFAULT NULL,
  `amount` decimal(10,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `days` int NOT NULL,
  `demand_id` bigint NOT NULL,
  `end_date` date NOT NULL,
  `extra_fee` decimal(10,2) NOT NULL,
  `finish_time` datetime(6) DEFAULT NULL,
  `handover_note` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `mode` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL,
  `order_no` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `owner_id` bigint NOT NULL,
  `pay_time` datetime(6) DEFAULT NULL,
  `pet_id` bigint NOT NULL,
  `receive_images` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `receive_time` datetime(6) DEFAULT NULL,
  `remark` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `send_images` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `send_time` datetime(6) DEFAULT NULL,
  `service_fee` decimal(10,2) NOT NULL,
  `sitter_id` bigint NOT NULL,
  `start_date` date NOT NULL,
  `start_time` datetime(6) DEFAULT NULL,
  `status` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `version` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  UNIQUE KEY `uk_demand` (`demand_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `daily_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `daily_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `content` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `feed` bit(1) DEFAULT NULL,
  `images` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `log_date` date NOT NULL,
  `is_makeup` bit(1) NOT NULL,
  `medicine` bit(1) DEFAULT NULL,
  `medicine_note` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `mood` varchar(16) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `order_id` bigint NOT NULL,
  `walk` bit(1) DEFAULT NULL,
  `water` bit(1) DEFAULT NULL,
  `weight` decimal(5,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_log_date` (`order_id`,`log_date`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `demand`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `demand` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `contact_phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `demand_no` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `end_date` date NOT NULL,
  `expire_at` datetime(6) NOT NULL,
  `mode` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL,
  `owner_id` bigint NOT NULL,
  `pet_id` bigint NOT NULL,
  `requirements` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `start_date` date NOT NULL,
  `status` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK244b0ih6pf8naktdy1d332rpe` (`demand_no`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `pet`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pet` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `allergy` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `avatar` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `birthday` date DEFAULT NULL,
  `breed` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `images` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `medicine` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `name` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `owner_id` bigint NOT NULL,
  `personality_tags` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `species` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL,
  `sterilized` bit(1) DEFAULT NULL,
  `vaccinated` bit(1) DEFAULT NULL,
  `weight` decimal(5,2) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `review` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `content` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `from_user_id` bigint NOT NULL,
  `order_id` bigint NOT NULL,
  `score` int NOT NULL,
  `tags` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `to_user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_from` (`order_id`,`from_user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `sitter_profile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sitter_profile` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `accept_pet_types` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `audit_remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `audited_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `credit_score` int NOT NULL,
  `experience_years` int DEFAULT NULL,
  `intro` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `living_type` varchar(24) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `proof_images` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `total_orders` int NOT NULL,
  `user_id` bigint NOT NULL,
  `verify_status` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKe0ynomkxt5j4bduuxibt7nd8a` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `avatar` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `nickname` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `password` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL,
  `username` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK589idila9li6a4arw1t8ht1gx` (`phone`),
  UNIQUE KEY `UKsb8bbouer5wak8vyiiy4pf2bx` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `wallet`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wallet` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `balance` decimal(10,2) NOT NULL,
  `frozen` decimal(10,2) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKhgee4p1hiwadqinr0avxlq4eb` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `wallet_txn`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wallet_txn` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `amount` decimal(10,2) NOT NULL,
  `balance_after` decimal(10,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `order_id` bigint DEFAULT NULL,
  `remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `type` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_wallet_user` (`user_id`),
  KEY `idx_wallet_order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;



-- ---------------------------- 演示数据 ----------------------------


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

LOCK TABLES `abnormal_report` WRITE;
/*!40000 ALTER TABLE `abnormal_report` DISABLE KEYS */;
/*!40000 ALTER TABLE `abnormal_report` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `application` WRITE;
/*!40000 ALTER TABLE `application` DISABLE KEYS */;
INSERT INTO `application` VALUES (1,'2026-12-13 14:10:20.949802',3,'我住校外，离学校两站路，可以上门照顾布丁，有两年养猫经验。',3,'PENDING');
/*!40000 ALTER TABLE `application` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `boarding_order` WRITE;
/*!40000 ALTER TABLE `boarding_order` DISABLE KEYS */;
INSERT INTO `boarding_order` VALUES (1,3,120.00,'2026-12-01 20:15:00.000000',3,1,'2026-12-04',0.00,'2026-12-04 19:00:00.000000','团子状态很好，附了送回时的照片。','BOARDING','BO20261201001',1,'2026-12-01 20:30:00.000000',3,NULL,'2026-12-04 18:30:00.000000',NULL,NULL,'2026-12-04 10:00:00.000000',9.60,2,'2026-12-02','2026-12-02 09:00:00.000000','COMPLETED',40.00,0);
INSERT INTO `boarding_order` VALUES (2,NULL,200.00,'2026-12-10 21:00:00.000000',4,2,'2026-12-15',0.00,NULL,NULL,'BOARDING','BO20261211002',1,'2026-12-10 21:10:00.000000',2,NULL,NULL,NULL,NULL,NULL,0.00,2,'2026-12-12','2026-12-12 09:30:00.000000','BOARDING',50.00,0);
/*!40000 ALTER TABLE `boarding_order` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `daily_log` WRITE;
/*!40000 ALTER TABLE `daily_log` DISABLE KEYS */;
INSERT INTO `daily_log` VALUES (1,'今天团子吃了大半碗粮，精神状态不错。','2026-12-02 20:30:00.000000',_binary '',NULL,'2026-12-02',_binary '\0',_binary '\0',NULL,'GOOD',1,_binary '\0',_binary '',5.20);
INSERT INTO `daily_log` VALUES (2,'今天团子吃了大半碗粮，精神状态不错。','2026-12-03 20:30:00.000000',_binary '',NULL,'2026-12-03',_binary '\0',_binary '\0',NULL,'GOOD',1,_binary '\0',_binary '',5.20);
INSERT INTO `daily_log` VALUES (3,'今天团子吃了大半碗粮，精神状态不错。','2026-12-04 20:30:00.000000',_binary '',NULL,'2026-12-04',_binary '\0',_binary '\0',NULL,'GOOD',1,_binary '\0',_binary '',5.20);
INSERT INTO `daily_log` VALUES (4,'豆豆今天遛了两次，晚饭吃得很干净。','2026-12-12 20:30:00.000000',_binary '',NULL,'2026-12-12',_binary '\0',_binary '\0',NULL,'GOOD',2,_binary '',_binary '',9.80);
/*!40000 ALTER TABLE `daily_log` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `demand` WRITE;
/*!40000 ALTER TABLE `demand` DISABLE KEYS */;
INSERT INTO `demand` VALUES (1,'13800000001','2026-12-09 20:10:20.941015','DM202612136685','2026-12-02','2026-12-01 23:59:00.000000','BOARDING',1,3,'每天帮忙梳毛，晚上视频报平安。','2026-11-30','MATCHED',40.00);
INSERT INTO `demand` VALUES (2,'13800000001','2026-12-09 20:10:20.943947','DM202612138256','2026-12-15','2026-12-11 23:59:00.000000','BOARDING',1,2,'早晚各遛一次，出门必须牵引绳，不能喂鸡骨头。','2026-12-12','MATCHED',50.00);
INSERT INTO `demand` VALUES (3,'13800000001','2026-12-09 20:10:20.945896','DM202612133635','2026-12-20','2026-12-18 23:59:00.000000','BOARDING',1,1,'布丁怕生，需要安静环境；每天发一次照片和视频，猫粮自带。','2026-12-18','PUBLISHED',45.00);
INSERT INTO `demand` VALUES (4,'13800000001','2026-12-09 20:10:20.947849','DM202612134954','2026-12-19','2026-12-17 23:59:00.000000','DROP_IN',1,2,'上门添粮换水、清理猫砂/狗厕所，顺便遛 20 分钟。','2026-12-17','PUBLISHED',35.00);
/*!40000 ALTER TABLE `demand` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `pet` WRITE;
/*!40000 ALTER TABLE `pet` DISABLE KEYS */;
INSERT INTO `pet` VALUES (1,'无',NULL,'2022-05-01','英国短毛猫','2026-12-13 20:10:20.932226',NULL,'无','布丁',1,'亲人,贪吃,怕生','CAT',_binary '',_binary '',4.60);
INSERT INTO `pet` VALUES (2,'鸡肉过敏',NULL,'2023-03-12','柯基','2026-12-13 20:10:20.936131',NULL,'每月驱虫','豆豆',1,'精力旺,爱叫,亲人','DOG',_binary '\0',_binary '',9.80);
INSERT INTO `pet` VALUES (3,'无',NULL,'2021-11-20','中华田园猫','2026-12-13 20:10:20.938086',NULL,'无','团子',1,'高冷,安静','CAT',_binary '',_binary '',5.20);
/*!40000 ALTER TABLE `pet` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `review` WRITE;
/*!40000 ALTER TABLE `review` DISABLE KEYS */;
INSERT INTO `review` VALUES (1,'每天都有照片，团子接回来还胖了一点。','2026-12-04 20:00:00.000000',1,1,5,'准时,细心,沟通顺畅',2);
INSERT INTO `review` VALUES (2,'主人很好沟通，团子很乖。','2026-12-04 20:00:00.000000',2,1,5,'沟通顺畅,宠物可爱',1);
/*!40000 ALTER TABLE `review` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `sitter_profile` WRITE;
/*!40000 ALTER TABLE `sitter_profile` DISABLE KEYS */;
INSERT INTO `sitter_profile` VALUES (1,'CAT,DOG',NULL,'2026-11-23 20:10:20.925400','2026-12-13 20:10:20.925400',96,3,'本人校外租房，有两年猫咪寄养经验，可每天发视频反馈。','OFF_CAMPUS','/demo/proof-room.svg',8,2,'APPROVED');
INSERT INTO `sitter_profile` VALUES (2,'CAT',NULL,'2026-11-23 20:10:20.928321','2026-12-13 20:10:20.928321',92,2,'喜欢猫，宿舍附近租房，可上门喂猫、铲屎。','OFF_CAMPUS','/demo/proof-room.svg',4,3,'APPROVED');
INSERT INTO `sitter_profile` VALUES (3,'CAT,DOG',NULL,NULL,'2026-12-13 20:10:20.930281',100,1,'刚提交认证，等待平台审核。','CAMPUS_DORM','/demo/proof-room.svg',0,4,'PENDING');
/*!40000 ALTER TABLE `sitter_profile` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,NULL,'2026-12-13 20:10:20.882424','林小满','$2a$10$z8vdV1mQgLpUFOclbZkTa.dIPg09rQwP2ZVau3UYn3qOZRpikojsm','13800000001','OWNER','ACTIVE','owner');
INSERT INTO `user` VALUES (2,NULL,'2026-12-13 20:10:20.919534','陈屿','$2a$10$z8vdV1mQgLpUFOclbZkTa.dIPg09rQwP2ZVau3UYn3qOZRpikojsm','13800000002','SITTER','ACTIVE','sitter');
INSERT INTO `user` VALUES (3,NULL,'2026-12-13 20:10:20.921484','周晴','$2a$10$z8vdV1mQgLpUFOclbZkTa.dIPg09rQwP2ZVau3UYn3qOZRpikojsm','13800000003','SITTER','ACTIVE','sitter2');
INSERT INTO `user` VALUES (4,NULL,'2026-12-13 20:10:20.922461','苏禾','$2a$10$z8vdV1mQgLpUFOclbZkTa.dIPg09rQwP2ZVau3UYn3qOZRpikojsm','13800000004','SITTER','ACTIVE','sitter3');
INSERT INTO `user` VALUES (5,NULL,'2026-12-13 20:10:20.924413','平台管理员','$2a$10$z8vdV1mQgLpUFOclbZkTa.dIPg09rQwP2ZVau3UYn3qOZRpikojsm','13800000005','ADMIN','ACTIVE','admin');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `wallet` WRITE;
/*!40000 ALTER TABLE `wallet` DISABLE KEYS */;
INSERT INTO `wallet` VALUES (1,4680.00,200.00,'2026-12-13 20:10:20.982569',1);
INSERT INTO `wallet` VALUES (2,110.40,0.00,'2026-12-13 20:10:20.984525',2);
INSERT INTO `wallet` VALUES (3,300.00,0.00,'2026-12-13 20:10:20.986476',3);
INSERT INTO `wallet` VALUES (4,0.00,0.00,'2026-12-13 20:10:20.987452',5);
/*!40000 ALTER TABLE `wallet` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `wallet_txn` WRITE;
/*!40000 ALTER TABLE `wallet_txn` DISABLE KEYS */;
INSERT INTO `wallet_txn` VALUES (1,-120.00,4880.00,'2026-12-01 20:15:00.000000',1,'托管冻结：BO20261201001','FREEZE',1);
INSERT INTO `wallet_txn` VALUES (2,0.00,4880.00,'2026-12-04 19:00:00.000000',1,'托管解冻：BO20261201001','UNFREEZE',1);
INSERT INTO `wallet_txn` VALUES (3,120.00,120.00,'2026-12-04 19:00:00.000000',1,'寄养服务收入','INCOME',2);
INSERT INTO `wallet_txn` VALUES (4,-9.60,110.40,'2026-12-04 19:00:00.000000',1,'平台服务费 8%','SERVICE_FEE',2);
INSERT INTO `wallet_txn` VALUES (5,-200.00,4680.00,'2026-12-10 21:10:00.000000',2,'托管冻结：BO20261211002','FREEZE',1);
/*!40000 ALTER TABLE `wallet_txn` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;



SET FOREIGN_KEY_CHECKS = 1;
