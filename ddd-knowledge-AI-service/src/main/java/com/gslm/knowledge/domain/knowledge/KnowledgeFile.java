package com.gslm.knowledge.domain.knowledge;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeFile {
    private String fileId;
    private String fileName;
    private String fileUrl;
}
