package bot;

import bot.model.UserSession;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class AllSessions {
    private final Map<Long, UserSession> userSessions;

    public AllSessions() {
        this.userSessions = new HashMap<>();
    }

    public UserSession getSession(Long chatId){
        userSessions.putIfAbsent(chatId, new UserSession());
        return userSessions.get(chatId);
    }
}
