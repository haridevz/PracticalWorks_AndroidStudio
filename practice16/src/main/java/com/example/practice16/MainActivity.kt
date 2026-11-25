package com.example.practice16

import android.app.Activity
import android.os.Bundle
import android.util.Log
import com.example.practice16.api.RetrofitClient
import com.example.practice16.model.Recipe
import com.example.practice16.model.UpdateRecipeRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : Activity() {

    private var recipeId = RECIPE_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadRecipeBeforeUpdate()
    }

    private fun loadRecipeBeforeUpdate() {
        Log.d(TAG, "Запрос рецепта с ID $recipeId")
        RetrofitClient.recipesApi.getRecipe(recipeId).enqueue(object : Callback<Recipe> {

            override fun onResponse(call: Call<Recipe>, response: Response<Recipe>) {
                val recipe = response.body()
                if (response.code() == 404 && recipeId != FALLBACK_RECIPE_ID) {
                    Log.w(TAG, "Рецепт с ID $recipeId не найден (в API всего 50 рецептов), используется ID $FALLBACK_RECIPE_ID")
                    recipeId = FALLBACK_RECIPE_ID
                    loadRecipeBeforeUpdate()
                    return
                }
                if (!response.isSuccessful || recipe == null) {
                    Log.e(TAG, "Ошибка: HTTP ${response.code()}")
                    return
                }
                printRecipe("Рецепт ДО редактирования", recipe)
                updateRecipe()
            }

            override fun onFailure(call: Call<Recipe>, t: Throwable) {
                Log.e(TAG, "Ошибка сети: ${t.message}", t)
            }
        })
    }

    private fun updateRecipe() {
        val request = UpdateRecipeRequest(
            name = "Традиционная паэлья с морепродуктами",
            instructions = INSTRUCTIONS.split(Regex("(?<=\\.)\\s+")),
            tags = listOf("Обед", "Ужин", "Морепродукты", "ИспанскаяКухня", "ПраздничноеБлюдо"),
            rating = 4.9
        )
        Log.d(TAG, "Отправка изменений рецепта с ID $recipeId")
        RetrofitClient.recipesApi.updateRecipe(recipeId, request).enqueue(object : Callback<Recipe> {

            override fun onResponse(call: Call<Recipe>, response: Response<Recipe>) {
                val recipe = response.body()
                if (!response.isSuccessful || recipe == null) {
                    Log.e(TAG, "Ошибка: HTTP ${response.code()}")
                    return
                }
                printRecipe("Рецепт ПОСЛЕ редактирования", recipe)
            }

            override fun onFailure(call: Call<Recipe>, t: Throwable) {
                Log.e(TAG, "Ошибка сети: ${t.message}", t)
            }
        })
    }

    private fun printRecipe(title: String, recipe: Recipe) {
        Log.d(TAG, "--- $title ---")
        Log.d(TAG, "ID: ${recipe.id}")
        Log.d(TAG, "Название: ${recipe.name}")
        Log.d(TAG, "Инструкция по приготовлению:")
        recipe.instructions?.forEachIndexed { index, step ->
            Log.d(TAG, "  ${index + 1}) $step")
        }
        Log.d(TAG, "Тэги: ${recipe.tags?.joinToString(", ")}")
        Log.d(TAG, "Рейтинг: ${recipe.rating}")
    }

    companion object {
        private const val TAG = "Practice16"
        private const val RECIPE_ID = 61
        private const val FALLBACK_RECIPE_ID = 11

        private const val INSTRUCTIONS =
            "Очистите креветки и кальмары. Мелко нарежьте лук, чеснок и болгарский перец. " +
                "Томаты натрите на терке, удалив кожуру. Разогрейте оливковое масло на большой сковороде. " +
                "Обжарьте морепродукты по 1–2 минуты с каждой стороны, затем переложите их на тарелку. " +
                "В той же сковороде обжарьте лук и чеснок до мягкости. " +
                "Добавьте перец, а через 3 минуты — натертые томаты и паприку. Тушите 5 минут. " +
                "Всыпьте рис круглозерный (лучше сорта Бомба) и обжаривайте 2 минуты, чтобы он впитал ароматы. " +
                "Залейте горячим бульоном со щепоткой шафрана. " +
                "Варите на среднем огне 15 минут, не перемешивая, чтобы на дне образовалась аппетитная корочка."
    }
}
