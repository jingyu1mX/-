-- 商户入驻地址字段扩展：支持全国任意省市区三级 + 详细地址
ALTER TABLE merchant_apply
  ADD COLUMN province   VARCHAR(32)  NULL COMMENT '省份',
  ADD COLUMN city      VARCHAR(32)  NULL COMMENT '城市',
  ADD COLUMN district  VARCHAR(32)  NULL COMMENT '区县',
  ADD COLUMN address   VARCHAR(200) NULL COMMENT '详细地址',
  ADD COLUMN region_name VARCHAR(32) NULL COMMENT '省份名（与 camp.region 字段风格保持一致）';

-- 迁移历史数据：用老的 region_id 把省份名回填进去
UPDATE merchant_apply ma
  JOIN region r ON ma.region_id = r.id
SET ma.province   = r.name,
    ma.region_name = r.name
WHERE ma.province IS NULL AND ma.region_id IS NOT NULL;
