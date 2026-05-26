package com.stu.demo.service;

import com.stu.demo.model.dto.ChatRequestDTO;
import com.stu.demo.model.vo.ChatResponseVO;

public interface ChatService {
    ChatResponseVO chat(ChatRequestDTO dto);
}