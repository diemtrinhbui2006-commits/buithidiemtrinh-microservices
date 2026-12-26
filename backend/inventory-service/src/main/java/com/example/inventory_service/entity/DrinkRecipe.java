package com.example.inventory_service.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(
	name = "drink_recipes",
	uniqueConstraints = @UniqueConstraint(columnNames = {"drink_name", "size"})
)
public class DrinkRecipe {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "menu_item_id")
	private Long menuItemId;

	@Column(name = "drink_name", nullable = false, length = 160)
	private String drinkName;

	@Column(name = "category_group", nullable = false, length = 100)
	private String categoryGroup;

	@Column(nullable = false, length = 15)
	private String size = "L"; // L, XL, 2XL, ALL

	@Column(name = "cup_volume_ml")
	private Integer cupVolumeMl = 700;

	@Column(name = "sugar_rule_type", nullable = false, length = 30)
	private String sugarRuleType = "NONE"; // TEA_TOP_UP, SYRUP_REDUCTION, TARO_MILK, NONE

	@Column(name = "default_sugar_level", length = 10)
	private String defaultSugarLevel = "100%";

	@Column(length = 400)
	private String note;

	@Column(nullable = false)
	private Boolean active = true;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt = LocalDateTime.now();

	@OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("id ASC")
	private List<DrinkRecipeIngredient> ingredients = new ArrayList<>();

	public DrinkRecipe() {
	}

	public void addIngredient(DrinkRecipeIngredient line) {
		line.setRecipe(this);
		this.ingredients.add(line);
	}

	public void clearIngredients() {
		for (DrinkRecipeIngredient line : this.ingredients) {
			line.setRecipe(null);
		}
		this.ingredients.clear();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getMenuItemId() {
		return menuItemId;
	}

	public void setMenuItemId(Long menuItemId) {
		this.menuItemId = menuItemId;
	}

	public String getDrinkName() {
		return drinkName;
	}

	public void setDrinkName(String drinkName) {
		this.drinkName = drinkName;
	}

	public String getCategoryGroup() {
		return categoryGroup;
	}

	public void setCategoryGroup(String categoryGroup) {
		this.categoryGroup = categoryGroup;
	}

	public String getSize() {
		return size;
	}

	public void setSize(String size) {
		this.size = size;
	}

	public Integer getCupVolumeMl() {
		return cupVolumeMl;
	}

	public void setCupVolumeMl(Integer cupVolumeMl) {
		this.cupVolumeMl = cupVolumeMl;
	}

	public String getSugarRuleType() {
		return sugarRuleType;
	}

	public void setSugarRuleType(String sugarRuleType) {
		this.sugarRuleType = sugarRuleType;
	}

	public String getDefaultSugarLevel() {
		return defaultSugarLevel;
	}

	public void setDefaultSugarLevel(String defaultSugarLevel) {
		this.defaultSugarLevel = defaultSugarLevel;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public List<DrinkRecipeIngredient> getIngredients() {
		return ingredients;
	}

	public void setIngredients(List<DrinkRecipeIngredient> ingredients) {
		this.ingredients = ingredients;
	}
}
