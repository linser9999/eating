package com.linser.repository;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class InMemoryChatHistoryRepository implements ChatHistoryRepository{

    Map<String, List<String>> chatIds = new HashMap<>();

    @Override
    public void saveChatId(String type, String ChatId) {
        // 根据 type 获取对应列表
        List<String> strings = chatIds.get(type);

        // 空判断
        if (strings == null) {
            strings = new ArrayList<>();
            chatIds.put(type, strings);
        }

        // 列表中已存在 ChatId ，则返回
        if (strings.contains(ChatId)) {
            return;
        }

        // 添加ChatId
        strings.add(ChatId);
    }

    @Override
    public List<String> getChatIds(String type) {

        // 根据 type 获取会话列表
        List<String> strings = chatIds.get(type);

        // 没会话 id ，则返回空列表
        if (strings == null) {
            return List.of();
        }

        return strings;
    }

}
