package server.database;

import common.data.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.HashMap;

public class LabWorkDAO {
    private final Connection connection;

    public LabWorkDAO(Connection connection) {
        this.connection = connection;
    }

    private static final String INSERT_SQL = "INSERT INTO lab_works (name, coordinates_x, coordinates_y, creation_date, minimal_point, description, difficulty, discipline_name, discipline_practice_hours, discipline_self_study_hours, user_id, key) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT_ALL_SQL = "SELECT * FROM lab_works";
    private static final String CHECK_OWNERSHIP_SQL = "SELECT user_id FROM lab_works WHERE id = ?";
    private static final String UPDATE_BY_ID_SQL = "UPDATE lab_works SET name = ?, coordinates_x = ?, coordinates_y = ?, minimal_point = ?, description = ?, difficulty = ?, discipline_name = ?, discipline_practice_hours = ?, discipline_self_study_hours = ? WHERE id = ?";
    private static final String DELETE_BY_KEY_SQL = "DELETE FROM lab_works WHERE key = ?";
    private static final String DELETE_BY_USER_ID_SQL = "DELETE FROM lab_works WHERE user_id = ?";


    public long add(LabWork labWork, int userId, String key) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, labWork.getName());
            statement.setFloat(2, labWork.getCoordinates().getX());
            statement.setInt(3, labWork.getCoordinates().getY());
            statement.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            statement.setFloat(5, labWork.getMinimalPoint());
            statement.setString(6, labWork.getDescription());
            statement.setObject(7, labWork.getDifficulty() != null ? labWork.getDifficulty().name() : null, Types.OTHER);
            statement.setString(8, labWork.getDiscipline().getName());
            statement.setInt(9, labWork.getDiscipline().getPracticeHours());
            statement.setInt(10, labWork.getDiscipline().getSelfStudyHours());
            statement.setInt(11, userId);
            statement.setString(12, key);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                } else {
                    throw new SQLException("ID не был получен после вставки.");
                }
            }
        }
    }

    public boolean update(LabWork labWork) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_BY_ID_SQL)) {
            statement.setString(1, labWork.getName());
            statement.setFloat(2, labWork.getCoordinates().getX());
            statement.setInt(3, labWork.getCoordinates().getY());
            statement.setFloat(4, labWork.getMinimalPoint());
            statement.setString(5, labWork.getDescription());
            statement.setObject(6, labWork.getDifficulty() != null ? labWork.getDifficulty().name() : null, Types.OTHER);
            statement.setString(7, labWork.getDiscipline().getName());
            statement.setInt(8, labWork.getDiscipline().getPracticeHours());
            statement.setInt(9, labWork.getDiscipline().getSelfStudyHours());
            statement.setLong(10, labWork.getId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(String key) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_BY_KEY_SQL)) {
            statement.setString(1, key);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean clear(int userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_BY_USER_ID_SQL)) {
            statement.setInt(1, userId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean checkOwnership(long labWorkId, int userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(CHECK_OWNERSHIP_SQL)) {
            statement.setLong(1, labWorkId);
            ResultSet rs = statement.executeQuery();
            return rs.next() && rs.getInt("user_id") == userId;
        }
    }

    public HashMap<String, LabWork> getAll() throws SQLException {
        HashMap<String, LabWork> labWorks = new HashMap<>();
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(SELECT_ALL_SQL)) {
            while (rs.next()) {
                LabWork labWork = mapRowToLabWork(rs);
                String key = rs.getString("key");
                if (labWork != null && key != null) {
                    labWorks.put(key, labWork);
                }
            }
        }
        return labWorks;
    }

    private LabWork mapRowToLabWork(ResultSet rs) throws SQLException {
        Coordinates coords = new Coordinates(rs.getFloat("coordinates_x"), rs.getInt("coordinates_y"));
        Discipline discipline = new Discipline(rs.getString("discipline_name"), rs.getInt("discipline_practice_hours"), rs.getInt("discipline_self_study_hours"));
        String difficultyStr = rs.getString("difficulty");
        Difficulty difficulty = (difficultyStr != null) ? Difficulty.valueOf(difficultyStr) : null;

        LabWork labWork = new LabWork(rs.getString("name"), coords, rs.getFloat("minimal_point"), rs.getString("description"), difficulty, discipline);
        labWork.setId(rs.getLong("id"));
        labWork.setCreationDate(rs.getTimestamp("creation_date").toLocalDateTime());
        labWork.setUserId(rs.getInt("user_id"));
        return labWork;
    }
}