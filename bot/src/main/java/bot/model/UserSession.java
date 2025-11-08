package bot.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserSession {
    private State state = State.IDLE;
    private String link;
    private String tags;
    private String filters;
}
