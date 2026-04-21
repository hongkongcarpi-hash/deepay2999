-- ============================================================
-- Deepay Phase 7 — 工厂大脑：内部设计决策层
-- 文件：deepay-v7-design-task.sql
--
-- 用途：NOT 客户选款 / NOT 电商商品，而是
--   👉 设计团队内部用来决定"下一批要做什么款"的设计任务表。
--
-- 生命周期：
--   PENDING   → DesignTaskAgent 生成，等待设计师 / AI 介入
--   DESIGNING → DesignAgent 正在出图
--   DONE      → 至少一张设计图已生成，可流入 ProductAgent
-- ============================================================

CREATE TABLE IF NOT EXISTS deepay_design_task (
    id                  BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '主键',
    category            VARCHAR(64)     NOT NULL                 COMMENT '品类（外套/内裤/连衣裙等）',
    style               VARCHAR(64)     NULL                     COMMENT '主风格标签（MINIMAL/SEXY/CASUAL等）',
    market              VARCHAR(32)     NULL                     COMMENT '目标市场（CN/EU/US/ME）',
    gender              VARCHAR(16)     NULL                     COMMENT '目标性别（MALE/FEMALE/UNISEX）',

    -- 参考图（JSON 数组，存储内部热销款 CDN 图片地址，最多 10 张）
    reference_images    TEXT            NULL                     COMMENT '参考图 JSON 数组（内部热销款，最多10张）',

    -- 设计 Prompt（直接发给 FluxService / 设计师）
    prompt              TEXT            NOT NULL                 COMMENT '设计 Prompt（给 AI 或设计师的完整指令）',

    -- 过滤来源统计（调试用）
    trend_count         INT             NOT NULL DEFAULT 0       COMMENT '初始趋势条目数（过滤前）',
    filtered_count      INT             NOT NULL DEFAULT 0       COMMENT '过滤后剩余数（品类+品牌等级）',

    -- 状态
    status              VARCHAR(32)     NOT NULL DEFAULT 'PENDING'
                                                                 COMMENT '状态：PENDING/DESIGNING/DONE',

    created_at          DATETIME        NOT NULL                 COMMENT '任务创建时间',
    updated_at          DATETIME        NULL                     COMMENT '最后更新时间',

    PRIMARY KEY (id),
    INDEX idx_category  (category),
    INDEX idx_status    (status),
    INDEX idx_market    (market),
    INDEX idx_created   (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  COMMENT='内部设计任务表（工厂大脑）——决定下一批要做什么款，非客户系统，非电商商品';
