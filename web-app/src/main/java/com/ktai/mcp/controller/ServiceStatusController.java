package com.ktai.mcp.controller;

import com.ktai.mcp.dto.StatusQuestionDto;
import com.ktai.mcp.dto.StatusAnswerDto;
import com.ktai.mcp.service.StatusChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ServiceStatusController {

    private final StatusChatService statusChatService;

    ServiceStatusController(StatusChatService statusChatService) {
        this.statusChatService = statusChatService;
    }

    @PostMapping(value = "/send", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public StatusAnswerDto send(@RequestBody StatusQuestionDto statusQuestionDto) {
        String question = statusQuestionDto.question();
        if (question == null || question.isBlank() || question.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "質問は1〜500文字で入力してください。");
        }
        return statusChatService.answer(question.strip());
    }
}
