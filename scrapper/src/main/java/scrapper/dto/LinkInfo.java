package scrapper.dto;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LinkInfo {
    private Long id;
    private String url;
    private List<String> tags;
    private List<String> filters;
    private Instant lastChecked;

    public LinkInfo(Long id, String url, List<String> tags, List<String> filters) {
        this.id = id;
        this.url = url;
        this.tags = tags;
        this.filters = filters;
        this.lastChecked = Instant.now();
    }


    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof LinkInfo linkInfo)) return false;

        return Objects.equals(url, linkInfo.url);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(url);
    }
}
