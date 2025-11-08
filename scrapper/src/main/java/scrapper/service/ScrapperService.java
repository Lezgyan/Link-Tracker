package scrapper.service;

import scrapper.db.Storage;
import scrapper.dto.AddLinkRequest;
import scrapper.dto.LinkInfo;
import scrapper.dto.LinkResponse;
import scrapper.dto.ListLinksResponse;
import scrapper.dto.RemoveLinkRequest;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ScrapperService {
    private final Storage storage;

    public ScrapperService(Storage storage) {
        this.storage = storage;
    }

    public void registerChat(Long chatId) {
        storage.registerChat(chatId);
    }

    public void deleteChat(Long chatId) {
        storage.deleteChat(chatId);
    }

    public ListLinksResponse getLinks(Long chatId) {

        Set<LinkInfo> links = storage.getLinks(chatId);

        if (links == null || links.isEmpty()) {
            log.error("Нет отслеживаемых ссылок для чата: " + chatId);
            return new ListLinksResponse(List.of(), 0);
        }

        List<LinkResponse> responses = links.stream()
            .map(link -> new LinkResponse(link.id(), link.url(), link.tags(), link.filters()))
            .collect(Collectors.toList());

        return new ListLinksResponse(responses, responses.size());

    }

    public LinkResponse addLink(Long chatId, AddLinkRequest req) {
        LinkInfo link = storage.addLink(chatId, req.link(), req.tags(), req.filters());
        return new LinkResponse(link.id(), link.url(), link.tags(), link.filters());
    }

    public LinkResponse removeLink(Long chatId, RemoveLinkRequest req) {
        LinkInfo link = storage.removeLink(chatId, req.link());
        if (link == null) return null;
        return new LinkResponse(link.id(), link.url(), link.tags(), link.filters());
    }
}
