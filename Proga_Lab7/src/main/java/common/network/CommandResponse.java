package common.network;

import java.io.Serializable;

public class CommandResponse implements Serializable {
    private final String message;
    private final Object data;

    public CommandResponse(String message, Object data) {
        this.message = message;
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public Object getData() {
        return data;
    }
}