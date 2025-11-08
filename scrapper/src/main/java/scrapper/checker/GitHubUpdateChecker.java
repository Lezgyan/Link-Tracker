package scrapper.checker;

import scrapper.BotUpdateSender;
import scrapper.db.Storage;
import scrapper.dto.RepositoryInfo;
import scrapper.dto.LinkInfo;
import scrapper.dto.LinkUpdate;
import scrapper.service.GitHubService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GitHubUpdateChecker {

    private final Storage storage;
    private final GitHubService gitHubService;
    private final BotUpdateSender botUpdateSender;

    public GitHubUpdateChecker(Storage storage,
                               GitHubService gitHubService,
                               BotUpdateSender botUpdateSender) {
        this.storage = storage;
        this.gitHubService = gitHubService;
        this.botUpdateSender = botUpdateSender;
    }

    @Scheduled(fixedRate = 10000, initialDelay = 10000)
    public void checkForUpdates() {

        for (var i : storage.getAllLinksForCheck()) {
            LinkInfo linkInfo = i.getValue();
            String link = linkInfo.url();
            if (link.contains("github.com")) {
                RepositoryInfo repoInfo = checkRepoForUpdates(link);

                if (repoInfo != null) {
                    if (!repoInfo.updatedAt().equals(linkInfo.lastChecked())) {
                        log.debug("Репозиторий обновлён! Новая дата: " + repoInfo.updatedAt());
                        linkInfo.lastChecked(repoInfo.updatedAt());
                        List<Long> ids = storage.getChatsTrackingUrl(link);
                        botUpdateSender.sendUpdate(new LinkUpdate(
                            linkInfo.id(),
                            link,
                            "\n" + "Last update: " + linkInfo.lastChecked().toString() + "\n" + "Author: " + "\n" + "Description: " + "\n",
                            ids));

                        log.debug("Обновлений нет. Последнее обновление: " + repoInfo.updatedAt());
                    }
                } else {
                    log.debug("Ошибка: не удалось получить информацию о репозитории.");
                }
            }
        }
    }

    public RepositoryInfo checkRepoForUpdates(String repoUrl) {
        String[] parts = repoUrl.replace("https://github.com/", "").split("/");
        if (parts.length < 2) {
            log.error("Invalid GitHub URL: " + repoUrl);
            return null;
        }
        String owner = parts[0];
        String repo = parts[1];
        String apiUrl = String.format("https://api.github.com/repos/%s/%s", owner, repo);

        RepositoryInfo commits = gitHubService.fetchRepositoryInfo(apiUrl);

        return commits;
    }
}
