package scrapper.db;

import scrapper.dto.LinkInfo;
import jakarta.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface Storage {

    void registerChat(Long chatId);

    void deleteChat(Long chatId);

    Set<LinkInfo> getLinks(Long chatId);

    LinkInfo addLink(Long chatId, String url, List<String> tags, List<String> filters);

    @Nullable
    LinkInfo removeLink(Long chatId, String url);

    List<Map.Entry<Long, LinkInfo>> getAllLinksForCheck();

    List<Long> getChatsTrackingUrl(String url);
}
