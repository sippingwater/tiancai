package com.trae.crm.controller;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.Map;

public class CrmClient {

    private final WebClient webClient = WebClient.create("http://192.168.79.100:8000");

    public Flux<String> askStream(String question) {
    return webClient.post()
            .uri("/ask/stream")
            .bodyValue(Map.of("question", question))
            .retrieve()
            .bodyToFlux(String.class)
            .doOnNext(line -> System.out.println("Raw: " + line))
            .flatMap(line -> {
                if (line == null) return Flux.empty();
                String trimmed = line.trim();
                // 去除可能存在的 "data: " 前缀（大小写不敏感）
                if (trimmed.toLowerCase().startsWith("data:")) {
                    // 处理 "data: " 或 "data:" 后面可能跟空格
                    trimmed = trimmed.substring(4).trim();
                    if (trimmed.startsWith(" ")) trimmed = trimmed.substring(1).trim();
                }
                // 跳过开始和结束标记
                if ("[START]".equals(trimmed) || "[END]".equals(trimmed)) {
                    return Flux.empty();
                }
                return Flux.just(trimmed);
            });
}
}
