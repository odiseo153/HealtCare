package com.healthcare.appointment.http.validations;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;


@Component
public class EntityActiveValidator implements ConstraintValidator<EntityIsActive, Long> {

    private final JdbcTemplate jdbc;

    private String table;

    public EntityActiveValidator(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void initialize(EntityIsActive annotation) {
        this.table = annotation.table();
    }

    @Override
    public boolean isValid(Long id, ConstraintValidatorContext context) {
        if (id == null) {
            return true;  // deja que @NotNull maneje el null
        }

        try {
            String sql = "SELECT COUNT(*) FROM " + table + " WHERE id = ? AND deleted_at IS NULL";
            Integer count = jdbc.queryForObject(sql, Integer.class, id);
            return count != null && count > 0;
        } catch (Exception e) {
            // Si hay error en el query, lo muestra en consola
            e.printStackTrace();
            return false;
        }
    }
}