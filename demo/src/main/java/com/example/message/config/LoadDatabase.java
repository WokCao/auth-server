package com.example.message.config;

import com.example.message.model.ConversationModel;
import com.example.message.model.MessageModel;
import com.example.message.enumeration.MessageStatus;
import com.example.message.enumeration.MessageType;
import com.example.message.repository.ConversationRepository;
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
    CommandLineRunner initDatabase(MessageRepository repository, ConversationRepository conversationRepository) {

        return args -> {
                conversationRepository.save(new ConversationModel("Alice Johnson", "I'm tired now", System.currentTimeMillis(), "https://www.screengeek.net/wp-content/uploads/2017/09/indominus-rex-jurassic-world.jpg", false, true, 0));
            conversationRepository.save(new ConversationModel("Bob Smith", "Then use git commit -m \"<Message>\" to commit files", System.currentTimeMillis(), "https://www.screengeek.net/wp-content/uploads/2017/09/indominus-rex-jurassic-world.jpg", true, false, 0));
            conversationRepository.save(new ConversationModel("Cao Huu Luan", "When you make modifications run git status which gives you the list of files modified, add them using git add * for everything or you can specify each file individually, then git commit -m <message> and finally, git push -u origin master", System.currentTimeMillis(), "https://www.screengeek.net/wp-content/uploads/2017/09/indominus-rex-jurassic-world.jpg", false, true, 0));
//            log.info("Preloading " + repository.save(new MessageModel("WokCao", "Bob Smith", System.currentTimeMillis(), "I don't have time", false, System.currentTimeMillis(), MessageStatus.Sent, MessageType.Text, "I don't have time")));
//            log.info("Preloading " + repository.save(new MessageModel("Alice Johnson", "WokCao", System.currentTimeMillis(), "Just a little bit. It won't take so long", false, System.currentTimeMillis(), MessageStatus.Sent, MessageType.Text, "Just a little bit. It won't take so long")));
//            log.info("Preloading " + repository.save(new MessageModel("WokCao", "Alice Johnson", System.currentTimeMillis(), "I don't have time", false, System.currentTimeMillis(), MessageStatus.Sent, MessageType.Text, "I don't have time")));
        };
    }
}
