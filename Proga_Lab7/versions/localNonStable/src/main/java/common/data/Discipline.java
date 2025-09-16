package common.data;

import java.io.Serializable;
import java.util.Objects;

public class Discipline implements Serializable {
    private String name;
    private Integer practiceHours;
    private int selfStudyHours;

    public Discipline(String name, Integer practiceHours, int selfStudyHours) {
        setName(name);
        setPracticeHours(practiceHours);
        this.selfStudyHours = selfStudyHours;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название дисциплины не может быть пустым или null");
        }
        this.name = name;
    }

    public Integer getPracticeHours() {
        return practiceHours;
    }

    public void setPracticeHours(Integer practiceHours) {
        this.practiceHours = Objects.requireNonNull(practiceHours, "practiceHours не могут быть null");
    }

    public int getSelfStudyHours() {
        return selfStudyHours;
    }

    @Override
    public String toString() {
        return String.format("Discipline[name='%s', practicHours=%d, selfStudyHours=%d]",
                name, practiceHours, selfStudyHours);
    }
}