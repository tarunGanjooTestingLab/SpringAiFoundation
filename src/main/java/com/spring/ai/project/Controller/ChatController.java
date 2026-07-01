package com.spring.ai.project.Controller;
import org.springframework.ai.chat.client.ChatClient;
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

    private ChatClient chatClient;

    @Autowired
    ChatController(ChatClient.Builder builder){
        chatClient = builder.build();
    }

    @GetMapping(value = "/chat")
    public Flux<String> chat(
            @RequestParam(value = "q", required = true) String q
    ){
        return chatClient.prompt(q)
                        .stream()
                        .content();
    }
}