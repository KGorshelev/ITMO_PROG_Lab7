package common.network;

import common.data.User;
import java.io.Serializable;

public class CommandRequest implements Serializable {
    private final String command;
    private final Object[] args;
    private final User user;

    public CommandRequest(String command, User user, Object... args) {
        this.command = command;
        this.user = user;
        this.args = args;
    }

    public String getCommand() {
        return command;
    }

    public Object[] getArgs() {
        return args;
    }

    public User getUser() {
        return user;
    }
}