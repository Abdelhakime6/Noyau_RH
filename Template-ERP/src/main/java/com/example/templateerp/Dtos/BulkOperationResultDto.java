package com.example.templateerp.Dtos;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class BulkOperationResultDto {
    private List<Integer> successfulIds;
    private Map<String, String> errors;
    private Integer totalProcessed;
    private Integer successCount;
    private Integer errorCount;
}

