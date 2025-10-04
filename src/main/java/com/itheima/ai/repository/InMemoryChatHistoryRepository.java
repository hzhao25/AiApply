package com.itheima.ai.repository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InMemoryChatHistoryRepository implements ChatHistoryRepository{

    //每个类型对应的会话id列表
    private final Map<String,List<String>> chatHistory=new HashMap<>();

    @Override
    public void save(String type, String chatId) {
        if(!chatHistory.containsKey(type)){
            chatHistory.put(type,new ArrayList<>());
        }
        List<String> chatIds = chatHistory.get(type);
        if(chatIds.contains(chatId)){
            return;
        }
        chatIds.add(chatId);
    }

    //某个类型下的所有会话Id
    @Override
    public List<String> getChatId(String type) {
        List<String> chatIds = chatHistory.get(type);
        return chatIds==null? List.of() : chatIds;
    }
}
