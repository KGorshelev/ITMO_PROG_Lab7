package common.data;

import java.io.Serializable;
import java.util.Objects;

public class Coordinates implements Serializable {
    private float x;
    private Integer y;

    public Coordinates(float x, Integer y) {
        this.x = x;
        setY(y);
    }

    public float getX() {
        return x;
    }

    public Integer getY() {
        return y;
    }

    public void setY(Integer y) {
        this.y = Objects.requireNonNull(y, "Координата Y не может быть null");
    }

    @Override
    public String toString() {
        return String.format("(x=%.2f, y=%d)", x, y);
    }
}