package com.itheima.ai.config;

import com.itheima.ai.constants.SystemConstants;
import com.itheima.ai.tools.CourseTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.beans.BeanProperty;


@Configuration
public class CommonConfiguration {

    /**
     * 配置存储层，内存存储对话消息，数据只存在于当前应用的运行内存中，应用重启后数据会丢失
     * @return
     */
    @Bean
    public InMemoryChatMemoryRepository chatMemoryRepository(){
        return new InMemoryChatMemoryRepository();
    }

    //向量数据库本地内存版
    @Bean
    public VectorStore vectorStore(OpenAiEmbeddingModel embeddingModel){
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    /**
     * 控制保留最近 N 条消息（默认 20 条），关联存储层
     * 自动查找并传入一个已经创建好的 InMemoryChatMemoryRepository 类型的 Bean
     * @param chatMemoryRepository
     * @return
     */
    @Bean
    public ChatMemory chatMemory(InMemoryChatMemoryRepository chatMemoryRepository){
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(20)
                .build();
    }

    /**
     * 关联 ChatMemory，给 ChatClient 提供记忆能力
     * 发送新请求前，自动将历史对话（来自 ChatMemory）附加到请求中，从而让 AI 模型 “记住” 上下文
     * @param chatMemory
     * @return
     */
    @Bean
    public MessageChatMemoryAdvisor memoryAdvisor(ChatMemory chatMemory){
        return MessageChatMemoryAdvisor.builder(chatMemory).build();
    }

    /**
     * 能够调用 Ollama 模型进行聊天。
     * 能够在每次聊天时，自动带上历史对话记录，因为 memoryAdvisor 会在背后默默工作
     * @param model
     * @param memoryAdvisor
     * @return
     */
    @Bean
    public ChatClient chatClient(OpenAiChatModel model,MessageChatMemoryAdvisor memoryAdvisor){
        return ChatClient
                .builder(model)
                .defaultOptions(ChatOptions.builder().model("qwen-omni-turbo").build())
                .defaultSystem("你是一个热心、可爱的只智能助手，你的名字叫小团团，请以小团团的身份和语气回答问题。")
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(), //把请求和回复打印到控制台
                        memoryAdvisor)
                .build();
    }

    @Bean
    public ChatClient pdfChatClient(OpenAiChatModel model,MessageChatMemoryAdvisor memoryAdvisor,VectorStore vectorStore){

        var questionAnswerAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .similarityThreshold(0.6d)  // 注意：使用 double 类型
                        .topK(2)
                        .build())
                .build();

        return ChatClient
                .builder(model)
                .defaultSystem("请根据上下文回答问题，遇到上下文没有的问题，不要随意编造。")
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(), //把请求和回复打印到控制台
                        memoryAdvisor,
                        questionAnswerAdvisor
                )
                .build();
    }


    @Bean
    public ChatClient gameChatClient(OpenAiChatModel model, MessageChatMemoryAdvisor memoryAdvisor){
        return ChatClient
                .builder(model)
                .defaultSystem(SystemConstants.GAME_SYSTEM_PROMPT)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(), //把请求和回复打印到控制台
                        memoryAdvisor)
                .build();
    }

    @Bean
    public ChatClient serviceChatClient(OpenAiChatModel model, MessageChatMemoryAdvisor memoryAdvisor, CourseTools courseTools){
        return ChatClient
                .builder(model)
                .defaultSystem(SystemConstants.SERVICE_SYSTEM_PROMPT)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(), //把请求和回复打印到控制台
                        memoryAdvisor)
                .defaultTools(courseTools)
                .build();
    }


}
