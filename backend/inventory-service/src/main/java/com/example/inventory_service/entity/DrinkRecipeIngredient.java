package com.example.inventory_service.entity;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "drink_recipe_ingredients")
public class DrinkRecipeIngredient {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "recipe_id", nullable = false)
	@JsonIgnore
	private DrinkRecipe recipe;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "ingredient_id", nullable = false)
	private Ingredient ingredient;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal quantity;

	@Column(nullable = false, length = 30)
	private String unit;

	@Column(nullable = false, length = 25)
	private String role = "BASE"; // BASE, TEA, SWEETENER, FLAVOR, TOPPING, CUP

	@Column(name = "sugar_sensitive", nullable = false)
	private Boolean sugarSensitive = false;

	public DrinkRecipeIngredient() {
	}

	public DrinkRecipeIngredient(
		Ingredient ingredient,
		BigDecimal quantity,
		String unit,
		String role,
		Boolean sugarSensitive
	) {
		this.ingredient = ingredient;
		this.quantity = quantity;
		this.unit = unit;
		this.role = role;
		this.sugarSensitive = Boolean.TRUE.equals(sugarSensitive);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public DrinkRecipe getRecipe() {
		return recipe;
	}

	public void setRecipe(DrinkRecipe recipe) {
		this.recipe = recipe;
	}

	public Ingredient getIngredient() {
		return ingredient;
	}

	public void setIngredient(Ingredient ingredient) {
		this.ingredient = ingredient;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public Boolean getSugarSensitive() {
		return sugarSensitive;
	}

	public void setSugarSensitive(Boolean sugarSensitive) {
		this.sugarSensitive = sugarSensitive;
	}
}
