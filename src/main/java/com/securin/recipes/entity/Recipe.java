package com.securin.recipes.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "recipes")
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cuisine;

    @Column(length = 255)
    private String title;

    @Column
    private Float rating;

    @Column
    private Integer prep_time;

    @Column
    private Integer cook_time;

    @Column
    private Integer total_time;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Store full nutrients JSON (as string mapped to MySQL JSON column)
    @Column(columnDefinition = "JSON")
    private String nutrients;

    private String serves;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Float getRating() { return rating; }
    public void setRating(Float rating) { this.rating = rating; }

    public Integer getPrep_time() { return prep_time; }
    public void setPrep_time(Integer prep_time) { this.prep_time = prep_time; }

    public Integer getCook_time() { return cook_time; }
    public void setCook_time(Integer cook_time) { this.cook_time = cook_time; }

    public Integer getTotal_time() { return total_time; }
    public void setTotal_time(Integer total_time) { this.total_time = total_time; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNutrients() { return nutrients; }
    public void setNutrients(String nutrients) { this.nutrients = nutrients; }

    public String getServes() { return serves; }
    public void setServes(String serves) { this.serves = serves; }
}
