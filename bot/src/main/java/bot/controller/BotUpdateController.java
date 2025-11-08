package bot.controller;

import bot.dto.ApiErrorResponse;
import bot.dto.LinkUpdate;
import bot.service.BotUpdateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/updates")
public class BotUpdateController {
    private final BotUpdateService botUpdateService;

    public BotUpdateController(BotUpdateService botUpdateService) {
        this.botUpdateService = botUpdateService;
    }

    @PostMapping
    public ResponseEntity<?> receiveUpdate(@RequestBody LinkUpdate linkUpdate) {
        try {
            botUpdateService.processUpdate(linkUpdate);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            ApiErrorResponse errorResponse = new ApiErrorResponse();
            errorResponse.setDescription("Ошибка обработки запроса");
            errorResponse.setCode("400");
            errorResponse.setExceptionName(e.getClass().getSimpleName());
            errorResponse.setExceptionMessage(e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
