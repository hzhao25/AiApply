package com.itheima.ai.repository;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Properties;


@Component
@Slf4j
@RequiredArgsConstructor
public class LocalPdfFileRepository implements FileRepository{

    private final VectorStore vectorStore;

    //会话id与文件名的对应关系，方便查询会话历史时重新加载文件，类似map
    private final Properties chatFiles =new Properties();

    @Override
    public boolean save(String chatId, Resource resource) {
        //2、保存到本地磁盘
        String filename=resource.getFilename();
        File target=new File(Objects.requireNonNull(filename));
        if(!target.exists()){
            try {
                Files.copy(resource.getInputStream(),target.toPath());
            }catch (IOException e){
                log.error("Failed to save PDF resource.",e);
                return false;
            }
        }
        //2、保存映射关系
        chatFiles.put(chatId,filename);
        return true;
    }

    @Override
    public Resource getFile(String chatId) {
        return new FileSystemResource(chatFiles.getProperty(chatId));
    }

    @PostConstruct
    private void init(){
        //加载之前的chatId -> filename 的映射关系
        FileSystemResource pdfResource = new FileSystemResource("chat-pdf.properties");
        if(pdfResource.exists()){
            try {
                chatFiles.load(new BufferedReader(new InputStreamReader(pdfResource.getInputStream())));
            }catch (IOException e){
                throw new RuntimeException(e);
            }
        }
        // 加载之前解析的向量数据，无需重新解析和生成向量
        FileSystemResource vectorResource =new FileSystemResource("chat-pdf.json");
        if(vectorResource.exists()){
            SimpleVectorStore simpleVectorStore=(SimpleVectorStore) vectorStore;
            simpleVectorStore.load(vectorResource);
        }
    }

    @PreDestroy
    private void persistent(){
        // 保存 chatId -> filename 的映射关系
        try {
            //将内存中 chatFiles Properties 对象的所有内容写入到 chat-pdf.properties 文件中
            chatFiles.store(new FileWriter("chat-pdf.properties"), String.valueOf(LocalDateTime.now()));
            // 保存向量数据
            SimpleVectorStore simpleVectorStore=(SimpleVectorStore) vectorStore;
            simpleVectorStore.save(new File("chat-pdf.json"));
        }catch (IOException e){
            throw new RuntimeException(e);
        }
    }
}
