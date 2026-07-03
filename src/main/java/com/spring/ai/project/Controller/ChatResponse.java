package com.spring.ai.project.Controller;

import java.util.List;

public record ChatResponse(
        String topic,
        String briefSummary,
        List<String> keypoints
) {
}
