-- MySQL dump 10.13  Distrib 9.6.0, for Win64 (x86_64)
--
-- Host: localhost    Database: erp_db
-- ------------------------------------------------------
-- Server version	9.6.0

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

--
-- Table structure for table `crm_customer`
--

DROP TABLE IF EXISTS `crm_customer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `crm_customer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '客户ID',
  `customer_name` varchar(100) NOT NULL COMMENT '客户名称',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0禁用,1启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删,1已删)',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `crm_customer`
--

LOCK TABLES `crm_customer` WRITE;
/*!40000 ALTER TABLE `crm_customer` DISABLE KEYS */;
INSERT INTO `crm_customer` VALUES (1,'广州天河商贸有限公司','王经理','13900000001','wang@tianhe-trade.com','广州市天河区体育西路100号','长期合作客户，信用良好',1,'2026-06-23 20:55:38','2026-06-23 20:55:38',0),(2,'深圳华远进出口公司','赵总','13900000002','zhao@huayuan-import.com','深圳市南山区科技园南路50号','新开发客户',1,'2026-06-23 20:55:38','2026-06-23 20:55:38',0),(3,'1','1',NULL,NULL,'1','',1,'2026-06-24 00:24:19','2026-06-24 00:24:24',1),(4,'1','1','1',NULL,'1','',1,'2026-06-24 09:20:17','2026-06-24 09:20:17',0);
/*!40000 ALTER TABLE `crm_customer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inv_inbound`
--

DROP TABLE IF EXISTS `inv_inbound`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inv_inbound` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '入库ID',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `material_id` bigint NOT NULL COMMENT '物料ID',
  `product_id` bigint DEFAULT NULL COMMENT '产品ID',
  `quantity` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '入库数量',
  `inbound_type` varchar(50) NOT NULL COMMENT '入库类型(采购入库/生产入库/退货入库/其他)',
  `operator` varchar(50) DEFAULT NULL COMMENT '操作人',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
  PRIMARY KEY (`id`),
  KEY `idx_in_warehouse` (`warehouse_id`),
  KEY `idx_in_material` (`material_id`),
  KEY `idx_in_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='入库记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inv_inbound`
--

LOCK TABLES `inv_inbound` WRITE;
/*!40000 ALTER TABLE `inv_inbound` DISABLE KEYS */;
/*!40000 ALTER TABLE `inv_inbound` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inv_inventory`
--

DROP TABLE IF EXISTS `inv_inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inv_inventory` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '库存ID',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `material_id` bigint NOT NULL COMMENT '物料ID',
  `product_id` bigint DEFAULT NULL COMMENT '产品ID（成品库存时使用）',
  `quantity` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '库存数量',
  `locked_quantity` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '锁定数量（已分配未出库）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wh_material_product` (`warehouse_id`,`material_id`,`product_id`),
  KEY `idx_warehouse_id` (`warehouse_id`),
  KEY `idx_material_id` (`material_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='库存表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inv_inventory`
--

LOCK TABLES `inv_inventory` WRITE;
/*!40000 ALTER TABLE `inv_inventory` DISABLE KEYS */;
INSERT INTO `inv_inventory` VALUES (1,1,1,NULL,200.00,0.00,'2026-06-24 03:23:57','2026-06-24 03:23:57'),(2,1,2,NULL,150.00,0.00,'2026-06-24 03:23:57','2026-06-24 03:23:57'),(3,1,3,NULL,300.00,0.00,'2026-06-24 03:23:57','2026-06-24 03:23:57'),(4,1,4,NULL,100.00,0.00,'2026-06-24 03:23:57','2026-06-24 03:23:57'),(5,1,5,NULL,80.00,0.00,'2026-06-24 03:23:57','2026-06-24 03:23:57'),(6,2,4,NULL,50.00,0.00,'2026-06-24 03:23:57','2026-06-24 03:23:57'),(7,2,5,NULL,30.00,0.00,'2026-06-24 03:23:57','2026-06-24 03:23:57'),(8,3,1,NULL,100.00,0.00,'2026-06-24 03:23:57','2026-06-24 03:23:57'),(9,3,3,NULL,120.00,0.00,'2026-06-24 03:23:57','2026-06-24 03:23:57'),(15,1,18,NULL,740.00,0.00,'2026-06-24 19:15:49','2026-06-24 19:15:49'),(16,1,19,NULL,770.00,0.00,'2026-06-24 19:15:49','2026-06-24 19:15:49'),(17,1,20,NULL,800.00,0.00,'2026-06-24 19:15:49','2026-06-24 19:15:49'),(18,1,21,NULL,830.00,0.00,'2026-06-24 19:15:49','2026-06-24 19:15:49'),(19,1,22,NULL,860.00,0.00,'2026-06-24 19:15:49','2026-06-24 19:15:49'),(20,2,23,NULL,610.00,0.00,'2026-06-24 19:15:49','2026-06-24 19:15:49'),(21,2,24,NULL,630.00,0.00,'2026-06-24 19:15:49','2026-06-24 19:15:49'),(22,2,25,NULL,650.00,0.00,'2026-06-24 19:15:49','2026-06-24 19:15:49'),(23,2,3,NULL,100.00,0.00,'2026-06-24 19:15:49','2026-06-24 19:15:49');
/*!40000 ALTER TABLE `inv_inventory` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inv_outbound`
--

DROP TABLE IF EXISTS `inv_outbound`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inv_outbound` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '出库ID',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `material_id` bigint NOT NULL COMMENT '物料ID',
  `product_id` bigint DEFAULT NULL COMMENT '产品ID',
  `quantity` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '出库数量',
  `outbound_type` varchar(50) NOT NULL COMMENT '出库类型(生产领料/销售出库/报废出库/其他)',
  `operator` varchar(50) DEFAULT NULL COMMENT '操作人',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '出库时间',
  PRIMARY KEY (`id`),
  KEY `idx_out_warehouse` (`warehouse_id`),
  KEY `idx_out_material` (`material_id`),
  KEY `idx_out_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='出库记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inv_outbound`
--

LOCK TABLES `inv_outbound` WRITE;
/*!40000 ALTER TABLE `inv_outbound` DISABLE KEYS */;
/*!40000 ALTER TABLE `inv_outbound` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inv_warehouse`
--

DROP TABLE IF EXISTS `inv_warehouse`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inv_warehouse` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '仓库ID',
  `warehouse_name` varchar(100) NOT NULL COMMENT '仓库名称',
  `warehouse_code` varchar(50) NOT NULL COMMENT '仓库编码',
  `address` varchar(255) DEFAULT NULL COMMENT '仓库地址',
  `manager` varchar(50) DEFAULT NULL COMMENT '负责人',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0禁用,1启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删,1已删)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_warehouse_code` (`warehouse_code`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='仓库表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inv_warehouse`
--

LOCK TABLES `inv_warehouse` WRITE;
/*!40000 ALTER TABLE `inv_warehouse` DISABLE KEYS */;
INSERT INTO `inv_warehouse` VALUES (1,'原料仓','WH-RAW-001','广州市白云区XX路1号A栋1层','张三','13800000002',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(2,'成品仓','WH-FIN-001','广州市白云区XX路1号B栋1层','李四','13800000003',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(3,'1','1','1','1',NULL,0,'2026-06-24 00:24:02','2026-06-24 00:24:06',1),(7,'1','WH-RAW-003','1','1',NULL,1,'2026-06-24 18:13:57','2026-06-24 18:13:57',0);
/*!40000 ALTER TABLE `inv_warehouse` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ord_order`
--

DROP TABLE IF EXISTS `ord_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ord_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单编号',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `order_date` date NOT NULL COMMENT '下单日期',
  `delivery_date` date DEFAULT NULL COMMENT '交付日期',
  `total_amount` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '订单总金额',
  `order_status` tinyint NOT NULL DEFAULT '0' COMMENT '订单状态(0待审核,1生产中,2已完成,3已取消)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删,1已删)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_order_status` (`order_status`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ord_order`
--

LOCK TABLES `ord_order` WRITE;
/*!40000 ALTER TABLE `ord_order` DISABLE KEYS */;
INSERT INTO `ord_order` VALUES (1,'ORD-20260601-001',1,'2026-06-01','2026-06-20',2479.00,2,'客户加急订单，需优先排产','2026-06-23 20:55:38','2026-06-24 09:18:20',0),(2,'ORD-20260610-002',2,'2026-06-10','2026-07-05',2390.00,0,'新客户首单，请注意品质','2026-06-23 20:55:38','2026-06-23 20:55:38',0),(4,'ORD2026062477247',1,'2026-06-20','2026-07-01',100.00,0,'测试订单','2026-06-24 19:04:37','2026-06-24 19:04:37',0),(5,'ORD2026062477715',2,'2026-06-10','2026-06-26',20.00,0,NULL,'2026-06-24 19:06:18','2026-06-24 19:06:18',0),(6,'ORD-20260615-003',1,'2026-06-15','2026-07-01',3295.00,0,'批量采购-待审核','2026-06-24 19:15:49','2026-06-24 19:15:49',0),(7,'ORD-20260618-004',2,'2026-06-18','2026-07-10',3602.00,1,'加急订单-生产中','2026-06-24 19:15:49','2026-06-24 19:15:49',0),(8,'ORD-20260528-005',1,'2026-05-28','2026-06-15',2625.00,2,'按期交付-已完成','2026-06-24 19:15:49','2026-06-24 19:15:49',0),(9,'ORD-20260605-006',2,'2026-06-05','2026-06-28',3383.00,2,'客户追加-已完成','2026-06-24 19:15:49','2026-06-24 19:15:49',0),(10,'ORD-20260620-007',1,'2026-06-20','2026-07-15',5085.00,0,'新季度首单-待审核','2026-06-24 19:15:49','2026-06-24 19:15:49',0),(11,'ORD-20260608-008',2,'2026-06-08','2026-06-25',4200.00,1,'外贸订单-生产中','2026-06-24 19:15:49','2026-06-24 19:15:49',0),(12,'ORD-20260612-009',1,'2026-06-12','2026-07-05',3482.00,1,'常规补货-生产中','2026-06-24 19:15:49','2026-06-24 19:15:49',0);
/*!40000 ALTER TABLE `ord_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ord_order_item`
--

DROP TABLE IF EXISTS `ord_order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ord_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `product_name` varchar(100) NOT NULL COMMENT '产品名称',
  `quantity` int NOT NULL DEFAULT '1' COMMENT '数量',
  `unit_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '单价',
  `total_price` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '小计金额',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  CONSTRAINT `fk_oi_order` FOREIGN KEY (`order_id`) REFERENCES `ord_order` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ord_order_item`
--

LOCK TABLES `ord_order_item` WRITE;
/*!40000 ALTER TABLE `ord_order_item` DISABLE KEYS */;
INSERT INTO `ord_order_item` VALUES (1,1,1,'轻奢旅行箱 20寸',1,399.00,399.00,NULL,'2026-06-23 20:55:38'),(2,1,2,'商务登机箱 18寸',2,499.00,998.00,'颜色: 银灰色','2026-06-23 20:55:38'),(3,1,3,'休闲双肩背包',3,199.00,597.00,'颜色: 深蓝色','2026-06-23 20:55:38'),(4,1,2,'商务登机箱 18寸',1,485.00,485.00,'加印客户Logo, 调价','2026-06-23 20:55:38'),(5,2,1,'轻奢旅行箱 20寸',5,399.00,1995.00,NULL,'2026-06-23 20:55:38'),(6,2,3,'休闲双肩背包',2,197.50,395.00,'批量采购优惠','2026-06-23 20:55:38'),(7,4,1,'轻奢旅行箱 20寸',2,50.00,100.00,NULL,'2026-06-24 19:04:37'),(8,5,1,'轻奢旅行箱 20寸',1,20.00,20.00,NULL,'2026-06-24 19:06:18'),(9,6,13,'真皮公文包',3,699.00,2097.00,NULL,'2026-06-24 19:15:49'),(10,6,3,'铝合金拉杆箱 24寸',2,599.00,1198.00,'颜色:香槟金','2026-06-24 19:15:49'),(11,7,1,'商务电脑包',5,259.00,1295.00,'批量采购','2026-06-24 19:15:49'),(12,7,2,'帆布旅行包',8,189.00,1512.00,'颜色:军绿色','2026-06-24 19:15:49'),(13,7,16,'折叠旅行袋',5,159.00,795.00,NULL,'2026-06-24 19:15:49'),(14,8,14,'多功能腰包',10,129.00,1290.00,'促销赠品','2026-06-24 19:15:49'),(15,8,15,'大容量化妆包',15,89.00,1335.00,'颜色:粉色','2026-06-24 19:15:49'),(16,9,3,'铝合金拉杆箱 24寸',4,599.00,2396.00,NULL,'2026-06-24 19:15:49'),(17,9,17,'商务双肩包',3,329.00,987.00,'定制LOGO','2026-06-24 19:15:49'),(18,10,13,'真皮公文包',5,699.00,3495.00,'年会礼品','2026-06-24 19:15:49'),(19,10,16,'折叠旅行袋',10,159.00,1590.00,NULL,'2026-06-24 19:15:49'),(20,11,1,'商务电脑包',10,250.00,2500.00,'外贸批发价','2026-06-24 19:15:49'),(21,11,15,'大容量化妆包',20,85.00,1700.00,'外贸批发价','2026-06-24 19:15:49'),(22,12,2,'帆布旅行包',6,189.00,1134.00,'门店补货','2026-06-24 19:15:49'),(23,12,14,'多功能腰包',8,129.00,1032.00,'门店补货','2026-06-24 19:15:49'),(24,12,17,'商务双肩包',4,329.00,1316.00,'门店补货','2026-06-24 19:15:49');
/*!40000 ALTER TABLE `ord_order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prd_bom`
--

DROP TABLE IF EXISTS `prd_bom`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `prd_bom` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'BOM ID',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `bom_code` varchar(50) NOT NULL COMMENT 'BOM编码',
  `version` varchar(20) NOT NULL DEFAULT '1.0' COMMENT '版本号',
  `description` varchar(255) DEFAULT NULL COMMENT 'BOM描述',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态(0草稿,1启用,2停用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删,1已删)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bom_code` (`bom_code`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='BOM主表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prd_bom`
--

LOCK TABLES `prd_bom` WRITE;
/*!40000 ALTER TABLE `prd_bom` DISABLE KEYS */;
INSERT INTO `prd_bom` VALUES (1,1,'BOM-001','1.0','轻奢旅行箱20寸标准BOM',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(2,2,'BOM-002','1.0','商务登机箱18寸标准BOM',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(3,3,'BOM-003','1.0','休闲双肩背包30L标准BOM',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(4,1,'1','1','1',1,'2026-06-24 09:26:15','2026-06-24 09:26:15',0),(5,1,'2','2','2',0,'2026-06-24 18:12:39','2026-06-24 18:12:39',0);
/*!40000 ALTER TABLE `prd_bom` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prd_bom_item`
--

DROP TABLE IF EXISTS `prd_bom_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `prd_bom_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `bom_id` bigint NOT NULL COMMENT 'BOM ID',
  `material_id` bigint NOT NULL COMMENT '物料ID',
  `material_name` varchar(100) NOT NULL COMMENT '物料名称',
  `quantity` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '用量',
  `unit` varchar(20) NOT NULL DEFAULT '个' COMMENT '单位',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_bom_id` (`bom_id`),
  KEY `idx_material_id` (`material_id`),
  CONSTRAINT `fk_bi_bom` FOREIGN KEY (`bom_id`) REFERENCES `prd_bom` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='BOM明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prd_bom_item`
--

LOCK TABLES `prd_bom_item` WRITE;
/*!40000 ALTER TABLE `prd_bom_item` DISABLE KEYS */;
INSERT INTO `prd_bom_item` VALUES (1,1,1,'箱体',1.00,'个','20寸PC箱体','2026-06-23 20:55:37','2026-06-23 20:55:37'),(2,1,2,'拉杆',1.00,'个','铝合金拉杆','2026-06-23 20:55:37','2026-06-23 20:55:37'),(3,1,3,'万向轮',4.00,'个','4个万向轮','2026-06-23 20:55:37','2026-06-23 20:55:37'),(4,1,4,'拉链',1.00,'条','箱体拉链','2026-06-23 20:55:37','2026-06-23 20:55:37'),(5,1,5,'内衬布',1.50,'米','内衬布料','2026-06-23 20:55:37','2026-06-23 20:55:37'),(6,2,1,'箱体',1.00,'个','18寸PC箱体','2026-06-23 20:55:37','2026-06-23 20:55:37'),(7,2,2,'拉杆',1.00,'个','铝合金拉杆','2026-06-23 20:55:37','2026-06-23 20:55:37'),(8,2,3,'万向轮',4.00,'个','4个万向轮','2026-06-23 20:55:37','2026-06-23 20:55:37'),(9,2,4,'拉链',1.00,'条','YKK防爆拉链','2026-06-23 20:55:37','2026-06-23 20:55:37'),(10,2,5,'内衬布',1.20,'米','内衬布料','2026-06-23 20:55:37','2026-06-23 20:55:37'),(11,3,4,'拉链',3.00,'条','背包主仓+前仓拉链','2026-06-23 20:55:37','2026-06-23 20:55:37'),(12,3,5,'内衬布',1.00,'米','防水内衬布料','2026-06-23 20:55:37','2026-06-23 20:55:37');
/*!40000 ALTER TABLE `prd_bom_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prd_category`
--

DROP TABLE IF EXISTS `prd_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `prd_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父级分类ID(0为顶级)',
  `category_name` varchar(50) NOT NULL COMMENT '分类名称',
  `category_code` varchar(50) NOT NULL COMMENT '分类编码',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0禁用,1启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删,1已删)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_code` (`category_code`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='产品分类表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prd_category`
--

LOCK TABLES `prd_category` WRITE;
/*!40000 ALTER TABLE `prd_category` DISABLE KEYS */;
INSERT INTO `prd_category` VALUES (1,0,'旅行箱','CAT_LUGGAGE',5,1,'2026-06-23 20:55:37','2026-06-24 18:11:23',0),(2,0,'商务箱','CAT_BUSINESS',2,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(3,0,'背包','CAT_BACKPACK',3,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(7,3,'电脑包','CAT_COMPUTER_BAG',1,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(8,3,'单肩包','CAT_SHOULDER_BAG',2,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(9,2,'公文包','CAT_BRIEFCASE',1,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0);
/*!40000 ALTER TABLE `prd_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prd_material`
--

DROP TABLE IF EXISTS `prd_material`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `prd_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '物料ID',
  `material_name` varchar(100) NOT NULL COMMENT '物料名称',
  `material_code` varchar(50) NOT NULL COMMENT '物料编码',
  `category` varchar(50) DEFAULT NULL COMMENT '物料类别',
  `specification` varchar(255) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) NOT NULL DEFAULT '个' COMMENT '计量单位',
  `unit_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '单价',
  `stock_quantity` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '库存数量',
  `safety_stock` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '安全库存',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0禁用,1启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删,1已删)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_material_code` (`material_code`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='物料/原材料表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prd_material`
--

LOCK TABLES `prd_material` WRITE;
/*!40000 ALTER TABLE `prd_material` DISABLE KEYS */;
INSERT INTO `prd_material` VALUES (1,'箱体','MAT-001','箱体','20寸 PC材质','个',80.00,50.00,11.00,1,'2026-06-23 20:55:37','2026-06-24 00:23:31',0),(2,'拉杆','MAT-002','拉杆','铝合金伸缩拉杆','个',25.00,80.00,15.00,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(3,'万向轮','MAT-003','轮子','静音万向轮 360度','个',15.00,200.00,30.00,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(4,'拉链','MAT-004','配件','YKK防爆拉链','条',10.00,100.00,20.00,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(5,'内衬布','MAT-005','面料','涤纶防水内衬','米',5.00,150.00,50.00,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(6,'1','1','','1','1',1.00,0.00,1.00,1,'2026-06-24 00:23:23','2026-06-24 00:23:26',1),(9,'1','MAT-20260624-590','商务箱','1','1',1.00,0.00,1.00,1,'2026-06-24 18:12:55','2026-06-24 18:12:55',0),(18,'皮革','MAT-006','面料','头层牛皮 1.2mm','平方英尺',35.00,200.00,30.00,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(19,'帆布','MAT-007','面料','16安加密帆布 150cm幅宽','米',18.00,500.00,50.00,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(20,'五金扣具','MAT-008','配件','锌合金扣具套装','套',12.00,300.00,50.00,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(21,'TSA密码锁','MAT-009','配件','TSA007海关认证','个',45.00,150.00,20.00,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(22,'海绵衬垫','MAT-010','面料','高弹EVA海绵 5mm','米',8.00,200.00,30.00,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(23,'尼龙织带','MAT-011','配件','25mm宽 黑色','米',3.50,1000.00,100.00,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(24,'TPR把手','MAT-012','配件','软胶把手 黑色','个',6.00,400.00,50.00,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(25,'金属底钉','MAT-013','配件','锌合金防磨 10mm','个',2.00,2000.00,200.00,1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0);
/*!40000 ALTER TABLE `prd_material` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prd_product`
--

DROP TABLE IF EXISTS `prd_product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `prd_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '产品ID',
  `product_name` varchar(100) NOT NULL COMMENT '产品名称',
  `product_code` varchar(50) NOT NULL COMMENT '产品编码',
  `category_id` bigint DEFAULT NULL COMMENT '所属分类ID',
  `specification` varchar(255) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) NOT NULL DEFAULT '个' COMMENT '计量单位',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '单价',
  `description` varchar(500) DEFAULT NULL COMMENT '产品描述',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0禁用,1启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删,1已删)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_code` (`product_code`),
  KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='产品表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prd_product`
--

LOCK TABLES `prd_product` WRITE;
/*!40000 ALTER TABLE `prd_product` DISABLE KEYS */;
INSERT INTO `prd_product` VALUES (1,'轻奢旅行箱 20寸','PRD-001',1,'20寸 370*240*550mm','个',399.00,'轻奢系列旅行箱，PC材质，静音万向轮',1,'2026-06-23 20:55:37','2026-06-24 09:18:35',0),(2,'商务登机箱 18寸','PRD-002',2,'18寸 340*220*500mm','个',499.00,'商务登机箱，铝合金拉杆，防爆拉链',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(3,'休闲双肩背包','PRD-003',3,'30L 300*150*450mm','个',199.00,'休闲双肩背包，防水面料，多隔层设计',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(4,'1','1',NULL,'1','个',0.00,'',1,'2026-06-24 00:21:31','2026-06-24 00:21:34',1),(13,'商务电脑包','PRD-004',4,'15.6寸 420*300*120mm','个',259.00,'防震隔层，防水面料，可装15.6寸笔记本',1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(14,'帆布旅行包','PRD-005',5,'50L 550*300*300mm','个',189.00,'大容量帆布旅行包，可折叠，男女通用',1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(15,'铝合金拉杆箱 24寸','PRD-006',1,'24寸 440*270*660mm','个',599.00,'铝合金框架，TSA密码锁，静音万向轮',1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(16,'真皮公文包','PRD-007',6,'14寸 400*300*80mm','个',699.00,'头层牛皮，手工缝制，手提/斜挎两用',1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(17,'多功能腰包','PRD-008',5,'2L 250*120*60mm','个',129.00,'防水面料，多隔层运动腰包',1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(18,'大容量化妆包','PRD-009',5,'5L 240*160*120mm','个',89.00,'防水内衬，便携收纳化妆包',1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(19,'折叠旅行袋','PRD-010',1,'35L 480*280*260mm','个',159.00,'轻便耐磨折叠旅行袋，可套拉杆箱',1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0),(20,'商务双肩包','PRD-011',4,'28L 320*160*460mm','个',329.00,'防盗拉链，USB充电接口，减负背负系统',1,'2026-06-24 19:15:49','2026-06-24 19:15:49',0);
/*!40000 ALTER TABLE `prd_product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_log`
--

DROP TABLE IF EXISTS `sys_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint DEFAULT NULL COMMENT '操作用户ID',
  `username` varchar(50) DEFAULT NULL COMMENT '操作用户名',
  `operation` varchar(100) DEFAULT NULL COMMENT '操作描述',
  `method` varchar(255) DEFAULT NULL COMMENT '请求方法',
  `params` text COMMENT '请求参数',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_log_user_id` (`user_id`),
  KEY `idx_log_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_log`
--

LOCK TABLES `sys_log` WRITE;
/*!40000 ALTER TABLE `sys_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_menu`
--

DROP TABLE IF EXISTS `sys_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父级菜单ID(0为顶级)',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `path` varchar(200) DEFAULT NULL COMMENT '路由路径',
  `component` varchar(200) DEFAULT NULL COMMENT '前端组件路径',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序',
  `menu_type` tinyint NOT NULL DEFAULT '1' COMMENT '类型(0目录,1菜单,2按钮)',
  `permission` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0禁用,1启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删,1已删)',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=52 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='菜单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_menu`
--

LOCK TABLES `sys_menu` WRITE;
/*!40000 ALTER TABLE `sys_menu` DISABLE KEYS */;
INSERT INTO `sys_menu` VALUES (1,0,'系统管理','/system',NULL,'Setting',1,0,NULL,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(2,0,'产品管理','/product',NULL,'Goods',2,0,NULL,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(3,0,'订单管理','/order',NULL,'Document',3,0,NULL,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(4,0,'库存管理','/inventory',NULL,'Box',4,0,NULL,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(5,0,'客户管理','/customer',NULL,'UserFilled',5,0,NULL,1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(11,1,'用户管理','/system/user','system/user/index','User',1,1,'system:user:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(12,1,'角色管理','/system/role','system/role/index','Avatar',2,1,'system:role:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(13,1,'菜单管理','/system/menu','system/menu/index','Menu',3,1,'system:menu:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(14,1,'操作日志','/system/log','system/log/index','Tickets',4,1,'system:log:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(21,2,'产品分类','/product/category','product/category/index','Files',1,1,'product:category:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(22,2,'产品列表','/product/list','product/list/index','Goods',2,1,'product:list:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(23,2,'BOM管理','/product/bom','product/bom/index','SetUp',3,1,'product:bom:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(24,2,'物料管理','/product/material','product/material/index','GoldMedal',4,1,'product:material:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(31,3,'订单列表','/order/list','order/list/index','Document',1,1,'order:list:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(41,4,'仓库管理','/inventory/warehouse','inventory/warehouse/index','OfficeBuilding',1,1,'inventory:warehouse:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(42,4,'库存查询','/inventory/query','inventory/query/index','Search',2,1,'inventory:query:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(43,4,'出入库记录','/inventory/record','inventory/record/index','List',3,1,'inventory:record:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(51,5,'客户列表','/customer/list','customer/list/index','UserFilled',1,1,'customer:list:list',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0);
/*!40000 ALTER TABLE `sys_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `description` varchar(255) DEFAULT NULL COMMENT '角色描述',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0禁用,1启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删,1已删)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (1,'超级管理员','ROLE_ADMIN','拥有系统所有权限',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0),(2,'普通用户','ROLE_USER','普通操作权限',1,'2026-06-23 20:55:37','2026-06-23 20:55:37',0);
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_menu`
--

DROP TABLE IF EXISTS `sys_role_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`),
  KEY `idx_rm_role` (`role_id`),
  KEY `idx_rm_menu` (`menu_id`),
  CONSTRAINT `fk_rm_menu` FOREIGN KEY (`menu_id`) REFERENCES `sys_menu` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_rm_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色菜单关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_menu`
--

LOCK TABLES `sys_role_menu` WRITE;
/*!40000 ALTER TABLE `sys_role_menu` DISABLE KEYS */;
INSERT INTO `sys_role_menu` VALUES (1,1,1),(2,1,11),(3,1,12),(4,1,13),(5,1,14),(6,1,2),(7,1,21),(8,1,22),(9,1,23),(10,1,24),(11,1,3),(12,1,31),(13,1,4),(14,1,41),(15,1,42),(16,1,43),(17,1,5),(18,1,51);
/*!40000 ALTER TABLE `sys_role_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码(加密)',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态(0禁用,1启用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删,1已删)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','$2b$10$xJaJk04shYUDqtr1P5CVgu7hslEBPz3W0bodX1WZXN/dwbQV.jXAe','系统管理员','13800000001','admin@example.com',1,'2026-06-23 20:55:37','2026-06-24 09:09:34',0),(2,'1','$2a$10$hy0hOSfgmlaD390PQ7Ve8.7pmAi0eVQg9LqbkodIGPZM8CmejnEzy','1','1','1',1,'2026-06-24 09:20:09','2026-06-24 09:20:09',0);
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user_role`
--

DROP TABLE IF EXISTS `sys_user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`),
  CONSTRAINT `fk_ur_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ur_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户角色关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_role`
--

LOCK TABLES `sys_user_role` WRITE;
/*!40000 ALTER TABLE `sys_user_role` DISABLE KEYS */;
INSERT INTO `sys_user_role` VALUES (1,1,1);
/*!40000 ALTER TABLE `sys_user_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'erp_db'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-24 19:28:47
