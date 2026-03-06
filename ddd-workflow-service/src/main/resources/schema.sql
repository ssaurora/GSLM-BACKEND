CREATE TABLE IF NOT EXISTS dsc_scene_registry (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    owner_id VARCHAR(64),
    entry_ref VARCHAR(64),
    create_time TIMESTAMP,
    update_time TIMESTAMP
);

CREATE TABLE IF NOT EXISTS dsc_processing_scene (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(255),
    description TEXT,
    pipeline_json TEXT,
    inputs_json TEXT,
    outputs_json TEXT,
    options_json TEXT,
    create_time TIMESTAMP,
    update_time TIMESTAMP
);
