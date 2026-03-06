package com.datascenecontainer.catalog.domain.vo;

public enum NodeType {
    FOLDER,
    MODEL,
    FILE,
    OTHER;

    public static NodeType fromLegacyType(String legacy) {
        if (legacy == null) {
            return OTHER;
        }
        String v = legacy.trim().toLowerCase();
        if ("folder".equals(v)) {
            return FOLDER;
        }
        if ("model".equals(v)) {
            return MODEL;
        }
        if ("file".equals(v)) {
            return FILE;
        }
        return OTHER;
    }

    public String toLegacyType() {
        switch (this) {
            case FOLDER:
                return "folder";
            case MODEL:
                return "model";
            case FILE:
                return "file";
            default:
                return "other";
        }
    }
}
