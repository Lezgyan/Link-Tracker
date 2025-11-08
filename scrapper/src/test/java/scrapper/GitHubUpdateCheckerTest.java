package scrapper;

import scrapper.checker.GitHubUpdateChecker;
import scrapper.db.Storage;
import scrapper.dto.LinkInfo;
import scrapper.dto.LinkUpdate;
import scrapper.dto.RepositoryInfo;
import scrapper.service.GitHubService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GitHubUpdateCheckerTest {

    private Storage storage;
    private GitHubService gitHubService;
    private BotUpdateSender botUpdateSender;
    private GitHubUpdateChecker updateChecker;

    @BeforeEach
    void setUp() {
        storage = mock(Storage.class);
        gitHubService = mock(GitHubService.class);
        botUpdateSender = mock(BotUpdateSender.class);
        updateChecker = new GitHubUpdateChecker(storage, gitHubService, botUpdateSender);
    }

    @Test
    void checkForUpdates_updateAvailable_sendUpdateCalled() {
        String link = "https://github.com/octocat/Hello-World";
        Instant oldTimestamp = Instant.parse("2024-01-01T00:00:00Z");
        Instant newTimestamp = Instant.parse("2024-02-01T00:00:00Z");

        LinkInfo linkInfo = new LinkInfo(1L, link, List.of(), List.of());
        linkInfo.lastChecked(oldTimestamp);

        RepositoryInfo repoInfo = new RepositoryInfo();
        repoInfo.updatedAt(newTimestamp);

        when(storage.getAllLinksForCheck()).thenReturn(List.of(Map.entry(1L, linkInfo)));
        when(gitHubService.fetchRepositoryInfo(anyString())).thenReturn(repoInfo);
        when(storage.getChatsTrackingUrl(link)).thenReturn(List.of(123L));

        updateChecker.checkForUpdates();

        verify(gitHubService).fetchRepositoryInfo(anyString());
        verify(botUpdateSender).sendUpdate(any(LinkUpdate.class));

        assertEquals(newTimestamp, linkInfo.lastChecked());
    }

    @Test
    void checkForUpdates_noUpdate_sendUpdateNotCalled() {
        String link = "https://github.com/octocat/Hello-World";
        Instant timestamp = Instant.parse("2024-01-01T00:00:00Z");

        LinkInfo linkInfo = new LinkInfo(1L, link, List.of(), List.of());
        linkInfo.lastChecked(timestamp);

        RepositoryInfo repoInfo = new RepositoryInfo();
        repoInfo.updatedAt(timestamp);

        when(storage.getAllLinksForCheck()).thenReturn(List.of(Map.entry(1L, linkInfo)));
        when(gitHubService.fetchRepositoryInfo(anyString())).thenReturn(repoInfo);

        updateChecker.checkForUpdates();

        verify(botUpdateSender, never()).sendUpdate(any());
    }

    @Test
    void checkForUpdates_invalidGitHubUrl_noRequestMade() {
        String invalidLink = "https://github.com/octocat"; // нет /repo
        LinkInfo linkInfo = new LinkInfo(1L, invalidLink, List.of(), List.of());

        when(storage.getAllLinksForCheck()).thenReturn(List.of(Map.entry(1L, linkInfo)));

        updateChecker.checkForUpdates();

        verify(gitHubService, never()).fetchRepositoryInfo(anyString());
        verify(botUpdateSender, never()).sendUpdate(any());
    }

    @Test
    void checkForUpdates_nullRepositoryInfo_noUpdateSent() {
        String link = "https://github.com/octocat/Hello-World";
        LinkInfo linkInfo = new LinkInfo(1L, link, List.of(), List.of());

        when(storage.getAllLinksForCheck()).thenReturn(List.of(Map.entry(1L, linkInfo)));
        when(gitHubService.fetchRepositoryInfo(anyString())).thenReturn(null);

        updateChecker.checkForUpdates();

        verify(botUpdateSender, never()).sendUpdate(any());
    }

    @Test
    void checkRepoForUpdates_validUrl_callsGitHubService() {
        String url = "https://github.com/octocat/Hello-World";
        updateChecker.checkRepoForUpdates(url);

        verify(gitHubService).fetchRepositoryInfo("https://api.github.com/repos/octocat/Hello-World");
    }

    @Test
    void checkRepoForUpdates_invalidUrl_returnsNull() {
        String url = "https://github.com/octocat";
        RepositoryInfo info = updateChecker.checkRepoForUpdates(url);

        assertNull(info);
        verify(gitHubService, never()).fetchRepositoryInfo(anyString());
    }
}
