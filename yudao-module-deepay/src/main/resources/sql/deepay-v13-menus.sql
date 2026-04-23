-- ============================================================
-- Deepay v13 — 后台菜单初始化
-- 在 system_menu 和 system_role_menu 中插入 Deepay 模块的菜单
-- ID 范围：6000 ~ 6059
-- ============================================================

-- ------------------------------------------------------------
-- 一级目录：Deepay（父目录，parent_id = 0）
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6000, 'Deepay', '', 1, 100, 0, '/deepay', 'ep:magic-stick', NULL, NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ------------------------------------------------------------
-- 二级菜单 1：监控面板
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6001, '监控面板', '', 2, 1, 6000, 'monitor', 'ep:data-analysis', 'deepay/monitor/index', 'DeepayMonitor', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6002, '面板查询', 'deepay:monitor:query', 3, 1, 6001, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6003, '热图查询', 'deepay:monitor:top-images', 3, 2, 6001, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ------------------------------------------------------------
-- 二级菜单 2：AI 设计管理
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6010, 'AI 设计', '', 2, 2, 6000, 'design', 'ep:picture', 'deepay/design/index', 'DeepayDesign', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6011, '设计生成', 'deepay:design:generate', 3, 1, 6010, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6012, '设计查询', 'deepay:design:query', 3, 2, 6010, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6013, '灵感图库', 'deepay:design:inspiration', 3, 3, 6010, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6014, '推荐设计', 'deepay:design:recommend', 3, 4, 6010, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6015, '保存设计', 'deepay:design:save', 3, 5, 6010, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ------------------------------------------------------------
-- 二级菜单 3：库存管理
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6020, '库存管理', '', 2, 3, 6000, 'inventory', 'ep:box', 'deepay/inventory/index', 'DeepayInventory', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6021, '库存查询', 'deepay:inventory:query', 3, 1, 6020, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6022, '库存入库', 'deepay:inventory:add-stock', 3, 2, 6020, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6023, '下单', 'deepay:inventory:order', 3, 3, 6020, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6024, '支付订单', 'deepay:inventory:pay', 3, 4, 6020, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ------------------------------------------------------------
-- 二级菜单 4：支付管理
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6030, '支付管理', '', 2, 4, 6000, 'pay', 'ep:wallet', 'deepay/pay/index', 'DeepayPay', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6031, '创建支付', 'deepay:pay:create', 3, 1, 6030, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6032, '支付查询', 'deepay:pay:query', 3, 2, 6030, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ------------------------------------------------------------
-- 二级菜单 5：用户配额
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6040, '用户配额', '', 2, 5, 6000, 'quota', 'ep:ticket', 'deepay/quota/index', 'DeepayQuota', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6041, '配额查询', 'deepay:quota:query', 3, 1, 6040, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6042, '套餐查询', 'deepay:quota:plans', 3, 2, 6040, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ------------------------------------------------------------
-- 二级菜单 6：产品管理
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6050, '产品管理', '', 2, 6, 6000, 'product', 'ep:goods', 'deepay/product/index', 'DeepayProduct', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6051, '运行产品', 'deepay:product:run', 3, 1, 6050, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6052, '趋势分析', 'deepay:product:trend', 3, 2, 6050, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6053, '创建产品', 'deepay:product:create', 3, 3, 6050, '', '', '', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ------------------------------------------------------------
-- 为超级管理员角色（role_id=1）授予所有 Deepay 菜单权限
-- ------------------------------------------------------------
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
  (1, 6000, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6001, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6002, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6003, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6010, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6011, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6012, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6013, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6014, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6015, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6020, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6021, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6022, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6023, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6024, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6030, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6031, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6032, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6040, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6041, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6042, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6050, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6051, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6052, '1', NOW(), '1', NOW(), b'0', 1),
  (1, 6053, '1', NOW(), '1', NOW(), b'0', 1);
