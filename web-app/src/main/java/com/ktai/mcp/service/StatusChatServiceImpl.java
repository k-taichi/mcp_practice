package com.ktai.mcp.service;

import com.ktai.mcp.common.ServiceStatusToolContract;
import com.ktai.mcp.dto.StatusAnswerDto;
import com.ktai.mcp.dto.StatusAnswerDto.McpCallDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class StatusChatServiceImpl implements StatusChatService {

    private final ChatClient chatClient;
    private final ToolCallbackProvider mcpTools;

    StatusChatServiceImpl(ChatClient.Builder chatClientBuilder, ToolCallbackProvider mcpTools) {
        this.chatClient = chatClientBuilder.defaultSystem("""
                あなたは架空の社内ITサービスの稼働状況を案内します。
                VPN・会議室予約・経費精算の状況を聞かれたら、必ずMCPツール（%s）で対象を確認してください。
                ツールの結果に基づいて、日本語のプレーンテキストで簡潔に回答してください。
                確認できない情報は推測せず、案内できるサービス名を伝えてください。
                """.formatted(ServiceStatusToolContract.NAME)).build();
        this.mcpTools = mcpTools;
    }

    @Override
    public StatusAnswerDto answer(String question) {
        // 画面の右側に、この質問で実際に呼ばれたMCPツールの引数と戻り値を表示する。
        List<McpCallDto> calls = Collections.synchronizedList(new ArrayList<>());

        // 元のMCPツールを、実行結果を今回の calls に記録するラッパーで包む。
        ToolCallback[] callbacks = Arrays.stream(mcpTools.getToolCallbacks())
                .map(tool -> new RecordingToolCallback(tool, calls))
                .toArray(ToolCallback[]::new);

        // getToolCallbacks() が呼ばれたときに、用意した配列を返すラムダ。
        // MCPツールの実行は、下のチャット処理でモデルが呼び出しを要求したときに行われる。
        ToolCallbackProvider tools = () -> callbacks;

        String answer = chatClient.prompt()
                .user(question)
                .tools(tools)
                .call()
                .content();

        log.info("Chat request completed (MCP tool calls: {})", calls.size());
        return new StatusAnswerDto(answer, List.copyOf(calls));
    }

    private record RecordingToolCallback(ToolCallback delegate, List<McpCallDto> calls) implements ToolCallback {

        @Override
        public ToolDefinition getToolDefinition() {
            return delegate.getToolDefinition();
        }

        @Override
        public String call(String input) {
            String toolName = getToolDefinition().name();
            long startedAt = System.nanoTime();
            log.info("MCP tool started: tool={}", toolName);
            log.debug("MCP tool input: tool={}, input={}", toolName, input);

            try {
                // 元のツールを実行し、その戻り値を画面用に記録してからSpring AIにも返す。
                String result = delegate.call(input);
                calls.add(new McpCallDto(toolName, input, result));
                log.debug("MCP tool result: tool={}, result={}", toolName, result);
                log.info("MCP tool completed: tool={}, elapsedMs={}",
                        toolName, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
                return result;
            } catch (RuntimeException exception) {
                log.warn("MCP tool failed: tool={}, elapsedMs={}, error={}", toolName,
                        TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt),
                        exception.getClass().getSimpleName());
                throw exception;
            }
        }
    }
}
