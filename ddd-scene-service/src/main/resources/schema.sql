-- 场景注册表
CREATE TABLE IF NOT EXISTS dsc_scene (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(32) NOT NULL,
    thumbnail VARCHAR(1024),
    created_user VARCHAR(64),
    edit_count BIGINT DEFAULT 0,
    created_time VARCHAR(32),
    updated_time VARCHAR(32),
    is_locked BOOLEAN DEFAULT FALSE,
    permission_range INTEGER DEFAULT 0
);

-- 可视化场景表
CREATE TABLE IF NOT EXISTS visualization_scene (
    id VARCHAR(64) PRIMARY KEY,
    sources JSON,
    layers JSON,
    pos JSON,
    map_params JSON
);

-- 数据分析场景表
CREATE TABLE IF NOT EXISTS analysis_scene (
    id VARCHAR(64) PRIMARY KEY,
    root_catalog_id VARCHAR(64),
    logs JSON,
    chat_logs JSON,
    sources JSON,
    layers JSON,
    pos JSON,
    map_params JSON
);
