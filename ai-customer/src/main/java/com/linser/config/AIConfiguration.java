package com.linser.config;

import com.linser.tools.DishTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.linser.constant.SystemConstants.CUSTOMER_SERVICE_SYSTEM;

@Configuration
public class AIConfiguration {

    @Bean
    public ChatMemoryRepository chatMemoryRepository() {
        // TODO 后期改为 Redis 实现
        // 存储聊天记录
        return new InMemoryChatMemoryRepository();
    }

    @Bean
    public ChatMemory chatMemory(ChatMemoryRepository chatMemoryRepository) {
        return MessageWindowChatMemory
                .builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(1000)  // 保存最近1000条消息
                .build();
    }


    /**
     * 创建 ChatClient, 用于 校⽣活订餐系统 客服聊天
     * @param chatModel
     * @param chatMemory
     * @return
     */
    @Bean
    public ChatClient chatClient(OllamaChatModel chatModel, ChatMemory chatMemory, DishTools dishTools) {
        return ChatClient
                .builder(chatModel)
                .defaultSystem(CUSTOMER_SERVICE_SYSTEM)
                .defaultTools(dishTools)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),   // 日志
                        MessageChatMemoryAdvisor.builder(chatMemory).build()    // 保存聊天记录
                )
                .build();
    }
}
