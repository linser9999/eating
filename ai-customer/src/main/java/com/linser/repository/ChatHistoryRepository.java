package com.linser.repository;


import java.util.List;

public interface ChatHistoryRepository {

    /**
     * 保存用户会话id
     * @param type 会话类型
     * @param ChatId 用户会话id
     */
    void saveChatId(String type, String ChatId);

    /**
     * 根据会话类型获取用户会话id列表
     * @param type 会话类型
     * @return 用户会话id列表
     */
    List<String> getChatIds(String type);

}
