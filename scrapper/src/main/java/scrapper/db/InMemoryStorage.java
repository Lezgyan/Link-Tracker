package scrapper.db;

import scrapper.dto.LinkInfo;
import jakarta.annotation.Nullable;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.access-type", havingValue = "InMemory")
public class InMemoryStorage implements Storage {
    private final Map<Long, Set<LinkInfo>> chatLinksMap = new HashMap<>();
    private final AtomicLong linkIdGenerator = new AtomicLong(1);


    public void registerChat(Long chatId) {
        chatLinksMap.putIfAbsent(chatId, new HashSet<>());
    }


    public void deleteChat(Long chatId) {
        chatLinksMap.remove(chatId);
    }

    public Set<LinkInfo> getLinks(Long chatId) {
        return new HashSet<>(chatLinksMap.getOrDefault(chatId, Collections.emptySet()));
    }

    public LinkInfo addLink(Long chatId, String url, List<String> tags, List<String> filters) {
        Set<LinkInfo> links = chatLinksMap.computeIfAbsent(chatId, k -> new HashSet<>());
        LinkInfo link = new LinkInfo(linkIdGenerator.getAndIncrement(), url, tags, filters);
        links.add(link);
        return link;
    }

    @Nullable
    public LinkInfo removeLink(Long chatId, String url) {
        Set<LinkInfo> links = chatLinksMap.get(chatId);
        if (links == null) return null;

        Iterator<LinkInfo> iterator = links.iterator();
        while (iterator.hasNext()) {
            LinkInfo link = iterator.next();
            if (link.url().equals(url)) {
                iterator.remove();
                return link;
            }
        }
        return null;
    }

    public List<Map.Entry<Long, LinkInfo>> getAllLinksForCheck() {
        List<Map.Entry<Long, LinkInfo>> result = new ArrayList<>();
        for (Map.Entry<Long, Set<LinkInfo>> entry : chatLinksMap.entrySet()) {
            for (LinkInfo link : entry.getValue()) {
                result.add(new AbstractMap.SimpleEntry<>(entry.getKey(), link));
            }
        }
        return result;
    }

    public List<Long> getChatsTrackingUrl(String url) {
        return chatLinksMap.entrySet().stream()
            .filter(entry -> entry.getValue().stream().anyMatch(link -> link.url().equals(url)))
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
}
