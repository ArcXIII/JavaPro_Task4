package org.arcsoft.dao;

import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import org.arcsoft.domain.User;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserDaoImpl implements UserDao {

    private final HikariDataSource dataSource;

    @Override
    public User create(User user) {
        var sql = "INSERT INTO users (username) VALUES (?)";

        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            var affected = stmt.executeUpdate();

            if (affected == 0)
                throw new SQLException("Creating user failed, no rows affected.");

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    var id = keys.getLong(1);
                    return new User(id, user.getUsername());
                } else {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error inserting user", e);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        var sql = "SELECT id, username FROM users WHERE id = ?";

        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            try (var rs = stmt.executeQuery()) {
                if (rs.next())
                    return Optional.of(mapRow(rs));
                else
                    return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching user by id", e);
        }
    }

    @Override
    public List<User> findAll() {
        var sql = "SELECT id, username FROM users";

        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(sql);
             var rs = stmt.executeQuery()) {

            var users = new ArrayList<User>();
            while (rs.next()) {
                users.add(mapRow(rs));
            }
            return users;

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all users", e);
        }
    }

    @Override
    public boolean update(User user) {
        var sql = "UPDATE users SET username = ? WHERE id = ?";
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setLong(2, user.getId());

            var count = stmt.executeUpdate();
            return count > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating user", e);
        }
    }

    @Override
    public boolean delete(Long id) {
        var sql = "DELETE FROM users WHERE id = ?";
        try (var conn = dataSource.getConnection();
             var stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            var rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting user", e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        var id = rs.getLong("id");
        var username = rs.getString("username");
        return new User(id, username);
    }
}
