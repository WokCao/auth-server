package com.example.message.config;

import com.example.message.model.MessageModel;
import com.example.message.enumeration.MessageStatus;
import com.example.message.enumeration.MessageType;
import com.example.message.repository.MessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoadDatabase {
    private static final Logger log = LoggerFactory.getLogger(LoadDatabase.class);

    @Bean
    CommandLineRunner initDatabase(MessageRepository repository) {

        return args -> {
//            log.info("Preloading " + repository.save(new MessageModel("WokCao", "Bob Smith", System.currentTimeMillis(), "I don't have time", false, System.currentTimeMillis(), MessageStatus.Sent, MessageType.Text, "I don't have time")));
//            log.info("Preloading " + repository.save(new MessageModel("Alice Johnson", "WokCao", System.currentTimeMillis(), "Just a little bit. It won't take so long", false, System.currentTimeMillis(), MessageStatus.Sent, MessageType.Text, "Just a little bit. It won't take so long")));
//            log.info("Preloading " + repository.save(new MessageModel("WokCao", "Alice Johnson", System.currentTimeMillis(), "I don't have time", false, System.currentTimeMillis(), MessageStatus.Sent, MessageType.Text, "I don't have time")));
        };
    }
}
