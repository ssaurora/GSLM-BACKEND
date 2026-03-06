package com.gslm.knowledge.domain.knowledge;

import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregate Root for User Knowledge Info
 * Represents a user's knowledge base configurations and files.
 */
@Getter
@Document(collection = "user_knowledge_info")
public class UserKnowledgeInfo {

    @Id
    private String id;
    private String userId;
    
    // Knowledge base name/description
    private String name;
    
    // Files or resources associated with this knowledge base
    private List<KnowledgeFile> files;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UserKnowledgeInfo(String id, String userId, String name) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.files = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public UserKnowledgeInfo() {}

    public void addFile(String fileId, String fileName, String fileUrl) {
        this.files.add(new KnowledgeFile(fileId, fileName, fileUrl));
        this.updatedAt = LocalDateTime.now();
    }
    
    public void removeFile(String fileId) {
        this.files.removeIf(f -> f.getFileId().equals(fileId));
        this.updatedAt = LocalDateTime.now();
    }
}
