package scrapper.checker;

import scrapper.BotUpdateSender;
import scrapper.db.Storage;
import scrapper.dto.Question;
import scrapper.dto.StackOverflowResponse;
import scrapper.dto.LinkInfo;
import scrapper.dto.LinkUpdate;
import scrapper.service.StackOverflowService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StackOverflowUpdateChecker {

    private final Storage storage;
    private final StackOverflowService stackOverflowService;
    private final BotUpdateSender botUpdateSender;

    public StackOverflowUpdateChecker(Storage storage,
                                      StackOverflowService stackOverflowService,
                                      BotUpdateSender botUpdateSender) {
        this.storage = storage;
        this.stackOverflowService = stackOverflowService;
        this.botUpdateSender = botUpdateSender;
    }

    @Scheduled(fixedRate = 100000, initialDelay = 100)
    public void checkForUpdates() {
        for (var entry : storage.getAllLinksForCheck()) {
            LinkInfo linkInfo = entry.getValue();
            String link = linkInfo.url();

            if (link.contains("stackoverflow.com/questions/")) {
                Question question = checkQuestionForUpdates(link);

                if (question != null) {
                    if (question.lastActivityDate() > linkInfo.lastChecked().getEpochSecond()) {
                        log.debug("Вопрос на StackOverflow обновлён! Новая дата: {}", question.lastActivityDate());

                        linkInfo.lastChecked(java.time.Instant.ofEpochSecond(question.lastActivityDate()));

                        List<Long> chatIds = storage.getChatsTrackingUrl(link);

                        botUpdateSender.sendUpdate(new LinkUpdate(
                            linkInfo.id(),
                            link,
                            linkInfo.lastChecked().toString(),
                            chatIds
                        ));
                    } else {
                        log.debug("Обновлений нет для вопроса: {}", link);
                    }
                } else {
                    log.error("Ошибка: не удалось получить информацию о вопросе StackOverflow.");
                }
            }
        }
    }

    public Question checkQuestionForUpdates(String questionUrl) {
        try {
            String[] parts = questionUrl.replace("https://stackoverflow.com/questions/", "").split("/");
            if (parts.length < 1) {
                log.warn("Неверный StackOverflow URL: {}", questionUrl);
                return null;
            }

            String questionId = parts[0];
            StackOverflowResponse response = stackOverflowService.fetchQuestion(questionId);

            if (response != null && response.items() != null && !response.items().isEmpty()) {
                return response.items().get(0);
            }

        } catch (Exception e) {
            log.error("Ошибка при проверке вопроса {}: {}", questionUrl, e.getMessage());
        }
        return null;
    }
}
