package com.ktai.mcp.service;

import com.ktai.mcp.dto.StatusAnswerDto;

public interface StatusChatService {
    StatusAnswerDto answer(String question);
}
