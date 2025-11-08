package bot.config;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record BotConfig(
    @NotEmpty String telegramToken,
    ScrapperConfig scrapper
) {
    public record ScrapperConfig(
        @NotEmpty String baseUrl
    ) {
    }
}
