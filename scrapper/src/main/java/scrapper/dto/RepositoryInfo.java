package scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RepositoryInfo {
    @JsonProperty("updated_at")
    private Instant updatedAt;
}
