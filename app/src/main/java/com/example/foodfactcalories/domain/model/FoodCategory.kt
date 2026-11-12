package com.example.foodfactcalories.domain.model

enum class FoodCategory(val apiSegment: String) {
    RECIPE("recipes"),
    INGREDIENT("food/ingredients"),
    PRODUCT("food/products"),
    MENUITEMS("food/menuItems");

    companion object {
        // Функция, которая превратит "Recipes" от сервера в FoodCategory.RECIPE
        fun fromServerString(value: String?): FoodCategory {
            return when (value?.trim()) {
                "Recipes" -> RECIPE
                "Products" -> PRODUCT
                "Menu Items" -> MENUITEMS
                else -> RECIPE // Заглушка по умолчанию, если прилетит что-то неизвестное
            }
        }
    }
}
