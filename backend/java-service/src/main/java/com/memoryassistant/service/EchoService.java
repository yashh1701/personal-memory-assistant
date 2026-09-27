package com.memoryassistant.service;

import com.memoryassistant.dto.MessageRequest;
import org.springframework.stereotype.Service;

@Service
public class EchoService {

    public MessageRequest echo(MessageRequest request) {
        return request;
    }
}
