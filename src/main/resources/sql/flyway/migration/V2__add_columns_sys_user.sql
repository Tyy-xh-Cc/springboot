ALTER TABLE sys_user
    ADD COLUMN create_by VARCHAR(64) NULL COMMENT '创建者',
    ADD COLUMN update_by VARCHAR(64) NULL COMMENT '更新者',
    ADD COLUMN is_enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
    ADD COLUMN is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    ADD COLUMN remark VARCHAR(500) NULL COMMENT '备注';

SELECT * FROM flyway_schema_history;
DESC sys_user;
