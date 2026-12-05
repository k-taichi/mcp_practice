package com.ktai.mcp.tool;

import com.ktai.mcp.common.ServiceStatusToolContract;
import com.ktai.mcp.service.ServiceStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ServiceStatusTool {

    private final ServiceStatusService serviceStatusService;

    ServiceStatusTool(ServiceStatusService serviceStatusService) {
        this.serviceStatusService = serviceStatusService;
    }

    @McpTool(name = ServiceStatusToolContract.NAME, description = "架空の社内ITサービスの稼働状況を1行のテキストで返す")
    public String getServiceStatus(
            @McpToolParam(description = "サービス名。VPN、会議室予約、経費精算のいずれか", required = true)
            String serviceName) {
        log.info("MCP tool invoked: {}", ServiceStatusToolContract.NAME);
        return serviceStatusService.getServiceStatus(serviceName);
    }
}
