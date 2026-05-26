package com.stu.demo.service.impl;

import com.stu.demo.model.dto.ChatRequestDTO;
import com.stu.demo.model.vo.ChatResponseVO;
import com.stu.demo.service.ChatService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatServiceImpl implements ChatService {

    private final ChatClient chatClient;
    private final StringRedisTemplate redisTemplate;

    // 这里我们去掉 DashScopeChatOptions，用默认配置，先保证项目能跑
    public ChatServiceImpl(ChatClient.Builder builder, StringRedisTemplate redisTemplate) {
        this.chatClient = builder
                .defaultSystem("你是一名专业、友好、简洁的中文智能助手，回答尽量简短准确。")
                .build();
        this.redisTemplate = redisTemplate;
    }

    @Override
    public ChatResponseVO chat(ChatRequestDTO dto) {
        String sessionId = dto.getSessionId();
        String message = dto.getMessage();

        if (sessionId == null || sessionId.isBlank()) {
            throw new RuntimeException("sessionId 不能为空");
        }

        String redisKey = "chat:session:" + sessionId;
        List<String> historyList = redisTemplate.opsForList().range(redisKey, 0, -1);

        // 处理 history 为 null 的情况
        String history = historyList != null ? String.join("\n", historyList) : "";

        // 拼接上下文
        String finalPrompt = """
                以下是历史对话：
                %s
                当前用户问题：
                %s
                """.formatted(history, message);

        // 调用 AI
        String answer = chatClient.prompt(finalPrompt).call().content();

        // 保存对话记录
        String record = "用户：" + message + "\n助手：" + answer;
        redisTemplate.opsForList().rightPush(redisKey, record);

        // 只保留最近 3 轮对话（6条记录）
        Long size = redisTemplate.opsForList().size(redisKey);
        if (size != null && size > 3) {
            redisTemplate.opsForList().trim(redisKey, size - 3, size - 1);
        }

        return new ChatResponseVO(message, answer);
    }
}