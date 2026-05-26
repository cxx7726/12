package com.stu.demo.controller;

import com.stu.demo.common.Result;
import com.stu.demo.model.dto.ChatRequestDTO;
import com.stu.demo.model.vo.ChatResponseVO;
import com.stu.demo.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public Result<ChatResponseVO> chat(@RequestBody ChatRequestDTO dto) {
        return Result.success(chatService.chat(dto));
    }
}