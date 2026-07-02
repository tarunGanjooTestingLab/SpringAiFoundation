package com.spring.ai.project.Controller;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/app")
public class ChatController {

    private final ChatClient chatClient;

    @Autowired
    ChatController(ChatClient.Builder builder){
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();

        chatClient = builder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    @GetMapping(value = "/chat")
    public Flux<String> chat(
            @RequestParam(value = "q", required = true) String q,
            @RequestParam(value = "chatId", required = true) String ChatId
    ){
        return chatClient.prompt(q)
                .advisors(ad -> ad.param(ChatMemory.CONVERSATION_ID, ChatId))
                .stream()
                .content();
    }
}