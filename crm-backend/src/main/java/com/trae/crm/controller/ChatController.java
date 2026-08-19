package com.trae.crm.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

  private final CrmClient crmClient = new CrmClient(); // 建议注入 Bean

  
@GetMapping(value = "/ask/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<String> askStream(@RequestParam String question) {
    // 直接返回，不要再 .map(chunk -> "data: " + chunk)
    return crmClient.askStream(question);
}
}
