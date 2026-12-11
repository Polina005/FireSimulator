
package com.fire.firesimulator.repository;

import com.fire.firesimulator.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepo {

    private final JdbcTemplate jdbcTemplate;

    public UserRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> userMapper = (rs, rowNum) -> {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setEmail(rs.getString("email"));
        user.setGuest(rs.getBoolean("guest"));
        return user;
    };

    public Optional<User> findByUsername(String username) {
        return jdbcTemplate.query(
                "SELECT * FROM users WHERE username = ?",
                userMapper,
                username
        ).stream().findFirst();
    }

    public User save(User user) {
        Long id = jdbcTemplate.queryForObject(
                """
                INSERT INTO users (username, password_hash, email, guest)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                user.getUsername(),
                user.getPasswordHash(),
                user.getEmail(),
                user.isGuest()
        );

        user.setId(id);
        return user;
    }
}
