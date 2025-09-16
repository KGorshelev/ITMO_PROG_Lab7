package common.data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class LabWork implements Comparable<LabWork>, Serializable {
    private Long id;
    private String name;
    private Coordinates coordinates;
    private java.time.LocalDateTime creationDate;
    private Float minimalPoint;
    private String description;
    private Difficulty difficulty;
    private Discipline discipline;
    private int userId;

    public LabWork(String name, Coordinates coordinates, Float minimalPoint,
                   String description, Difficulty difficulty, Discipline discipline) {
        setName(name);
        setCoordinates(coordinates);
        setMinimalPoint(minimalPoint);
        setDescription(description);
        setDifficulty(difficulty);
        setDiscipline(discipline);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("Название не может быть пустым.");
        this.name = name;
    }
    public Coordinates getCoordinates() { return coordinates; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = Objects.requireNonNull(coordinates, "Координаты не могут быть null."); }
    public LocalDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDateTime creationDate) { this.creationDate = Objects.requireNonNull(creationDate, "Дата создания не может быть null."); }
    public Float getMinimalPoint() { return minimalPoint; }
    public void setMinimalPoint(Float minimalPoint) {
        if (minimalPoint == null || minimalPoint <= 0) throw new IllegalArgumentException("Минимальный балл должен быть больше 0.");
        this.minimalPoint = minimalPoint;
    }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = Objects.requireNonNull(description, "Описание не может быть null."); }
    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }
    public Discipline getDiscipline() { return discipline; }
    public void setDiscipline(Discipline discipline) { this.discipline = Objects.requireNonNull(discipline, "Дисциплина не может быть null."); }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    @Override
    public int compareTo(LabWork other) {
        return this.name.compareTo(other.name);
    }

    @Override
    public String toString() {
        return String.format(
                "LabWork[id=%d, name='%s', coordinates=%s, creationDate=%s, " +
                        "minimalPoint=%.1f, description='%s', difficulty=%s, discipline=%s, ownerId=%d]",
                id, name, coordinates, creationDate, minimalPoint, description, difficulty, discipline, userId
        );
    }
}