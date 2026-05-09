package com.example.demo.controller;
import com.example.demo.service.AiService;
import com.example.demo.common.Result;
import com.example.demo.dto.ChatRequest;
import jakarta.validation.Valid;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/ai")

public class AiController {
@Autowired
private AiService aiService;

 @PostMapping("/chat")
    public Result<String> chat(@Valid @RequestBody ChatRequest request){
        String reply = aiService.chat(request.getMessage());
        return Result.success(reply);
 }
}
