package com.example.demo.service;

import com.example.demo.common.BusinessException;
import com.example.demo.common.ResultCode;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AiService {
    private final ChatClient chatClient;
    @Autowired
    public AiService(ChatClient.Builder chatclientBuilder){
        this.chatClient = chatclientBuilder.build();
    }

    public String chat(String userMessage){
       try{
           return chatClient.prompt().user(userMessage).call().content();
       }catch (Exception e){
           throw new BusinessException(ResultCode.INTERNAL_ERROR,"AI服务调用失败:"+e.getMessage());
       }
    }
}
