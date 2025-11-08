package scrapper.config;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app", ignoreUnknownFields = true)
public record ScrapperConfig(@NotEmpty String githubToken, StackOverflowCredentials stackOverflow,
                             @NotEmpty String botUrl) {
    public record StackOverflowCredentials(@NotEmpty String key, @NotEmpty String accessToken) {
    }
}
