package com.securin.recipes.service;

import com.securin.recipes.entity.Recipe;
import com.securin.recipes.repository.RecipeRepository;
import com.securin.recipes.util.OperatorValue;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public Page<Recipe> getAllRecipes(int page, int limit) {
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "rating"));
        return recipeRepository.findAll(pageable);
    }

    /**
     * Search using dynamic native SQL to support calories filter inside JSON.
     * Supported filters:
     *  - title (LIKE, case-insensitive, partial)
     *  - cuisine (equals)
     *  - total_time (<=, >=, =)
     *  - rating (<=, >=, =)
     *  - calories from nutrients JSON (<=, >=, =); expects value in kcal number
     */
    @SuppressWarnings("unchecked")
    public List<Recipe> search(String title, String cuisine, String totalTimeOp, String ratingOp, String caloriesOp) {
        StringBuilder sql = new StringBuilder("SELECT * FROM recipes WHERE 1=1 ");
        Map<String, Object> params = new HashMap<>();

        if (title != null && !title.isBlank()) {
            sql.append(" AND LOWER(title) LIKE :title ");
            params.put("title", "%" + title.toLowerCase() + "%");
        }
        if (cuisine != null && !cuisine.isBlank()) {
            sql.append(" AND cuisine = :cuisine ");
            params.put("cuisine", cuisine);
        }
        // rating
        OperatorValue rating = OperatorValue.parse(ratingOp);
        if (rating != null) {
            sql.append(" AND rating ");
            switch (rating.getOp()) {
                case LT -> sql.append("< :ratingParam ");
                case LTE -> sql.append("<= :ratingParam ");
                case GT -> sql.append("> :ratingParam ");
                case GTE -> sql.append(">= :ratingParam ");
                case EQ -> sql.append("= :ratingParam ");
            }
            params.put("ratingParam", rating.getValue());
        }
        // total_time
        OperatorValue tt = OperatorValue.parse(totalTimeOp);
        if (tt != null) {
            sql.append(" AND total_time ");
            switch (tt.getOp()) {
                case LT -> sql.append("< :ttParam ");
                case LTE -> sql.append("<= :ttParam ");
                case GT -> sql.append("> :ttParam ");
                case GTE -> sql.append(">= :ttParam ");
                case EQ -> sql.append("= :ttParam ");
            }
            params.put("ttParam", tt.getValue().intValue());
        }
        // calories from nutrients JSON: path $.calories like "389 kcal"
        OperatorValue cal = OperatorValue.parse(caloriesOp);
        if (cal != null) {
            sql.append(""" AND CAST(REPLACE(JSON_UNQUOTE(JSON_EXTRACT(nutrients, '$.calories')), ' kcal', '') AS UNSIGNED) """);
            switch (cal.getOp()) {
                case LT -> sql.append("< :calParam ");
                case LTE -> sql.append("<= :calParam ");
                case GT -> sql.append("> :calParam ");
                case GTE -> sql.append(">= :calParam ");
                case EQ -> sql.append("= :calParam ");
            }
            params.put("calParam", cal.getValue().intValue());
        }

        // order by rating desc for consistency
        sql.append(" ORDER BY rating DESC NULLS LAST ");

        Query q = entityManager.createNativeQuery(sql.toString(), Recipe.class);
        params.forEach(q::setParameter);
        return q.getResultList();
    }
}
