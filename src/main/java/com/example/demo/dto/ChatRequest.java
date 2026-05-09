package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class ChatRequest {
    @NotBlank(message = "消息内容不能为空")
    private String message;
}