package com.elleined.socialmediaapi;

import com.elleined.socialmediaapi.populator.EmojiPopulator;
import com.elleined.socialmediaapi.populator.UserPopulator;
import com.elleined.socialmediaapi.repository.react.EmojiRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class AfterStartUp {

    private final EmojiPopulator emojiPopulator;
    private final UserPopulator userPopulator;
    private final EmojiRepository emojiRepository;

    @PostConstruct
    void init() {
        if (emojiRepository.existsById(1)) {
            return;
        }
        log.info("Populating emoji and user tables...");
        emojiPopulator.populate();
        userPopulator.populate();
        log.info("Populating emoji and user tables succeeded.");
    }
}
