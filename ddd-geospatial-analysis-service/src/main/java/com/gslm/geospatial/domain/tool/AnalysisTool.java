package com.gslm.geospatial.domain.tool;

import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * Aggregate Root for Analysis Tool
 */
@Getter
@Document(collection = "analysis_tools")
public class AnalysisTool {

    @Id
    private String id;

    private String name;
    private String category;
    private String author;
    private String description;
    
    // Command template to execute this tool
    private List<String> invokeCmd;
    
    private List<String> references;
    private Boolean isEnabled;

    // Parameters
    private List<ToolParameter> inputParams;
    private List<ToolParameter> outputParams;
    private List<ToolParameter> optionParams;

    public AnalysisTool(String id, String name, String category, String author, String description, 
                        List<String> invokeCmd, List<String> references, Boolean isEnabled,
                        List<ToolParameter> inputParams, List<ToolParameter> outputParams, List<ToolParameter> optionParams) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.author = author;
        this.description = description;
        this.invokeCmd = invokeCmd;
        this.references = references;
        this.isEnabled = isEnabled;
        this.inputParams = inputParams;
        this.outputParams = outputParams;
        this.optionParams = optionParams;
    }

    public AnalysisTool() {} // For persistence

    public void enable() {
        this.isEnabled = true;
    }

    public void disable() {
        this.isEnabled = false;
    }
}
