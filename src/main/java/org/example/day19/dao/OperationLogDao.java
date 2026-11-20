package org.example.day19.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OperationLogDao {

    private final JdbcTemplate jdbcTemplate;

    public OperationLogDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int saveLog(String operation) {
        String sql = "INSERT INTO dbo.OperationLog(operation) VALUES(?)";
        return jdbcTemplate.update(sql, operation);
    }
}