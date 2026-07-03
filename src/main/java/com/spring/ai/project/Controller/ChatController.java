package com.spring.ai.project.Controller;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public ChatResponse chat(
            @RequestParam(value = "q") String q,
            @RequestParam(value = "chatId") String chatId
    ){
        return chatClient.prompt()
                .system("""
                    You are a helpful AI assistant. Your task is to analyze the user's query and provide a structured response.
                    The response must be in the following JSON format:
                    {
                        "topic": "The main subject of the query",
                        "briefSummary": "A concise, one-sentence summary of the answer",
                        "keypoints": ["A list of key takeaways or bullet points"]
                    }
                    Always adhere strictly to this JSON structure. Do not add any extra text or explanations outside of the JSON object.
                    """)
                .user(q)
                .advisors(ad -> ad.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .entity(ChatResponse.class);
    }
}
