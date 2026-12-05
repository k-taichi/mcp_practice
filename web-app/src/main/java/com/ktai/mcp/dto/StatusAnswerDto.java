package com.ktai.mcp.dto;

import java.util.List;

public record StatusAnswerDto(String answer, List<McpCallDto> mcpCalls) {

    public record McpCallDto(String toolName, String input, String result) {
    }
}
