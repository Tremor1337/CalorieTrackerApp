package com.example.calorietrackerapp

import android.util.Log
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

object USDAFoodAPI {
    private val API_KEY = BuildConfig.USDA_API_KEY
    private const val BASE_URL = "https://api.nal.usda.gov/fdc/v1"

    // Step 1: Fetch food ID (fdcId) from USDA
    fun fetchFoodId(foodQuery: String, callback: (Int?, String) -> Unit) {
        val url = "$BASE_URL/foods/search?query=${foodQuery.replace(" ", "%20")}&dataType=Branded&api_key=$API_KEY"

        val client = OkHttpClient()
        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(null, "Error fetching food ID")
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBodyString = response.body?.string()
                if (responseBodyString != null) {
                    Log.d("USDAFoodAPI", "🔍 Full Response: $responseBodyString")
                    val jsonObject = JSONObject(responseBodyString)
                    val foods = jsonObject.optJSONArray("foods")

                    if (foods != null && foods.length() > 0) {
                        val firstFood = foods.getJSONObject(0)
                        val fdcId = firstFood.optInt("fdcId", -1)
                        val foodName = firstFood.optString("description", "Unknown Food")

                        if (fdcId != -1) {
                            Log.d("USDAFoodAPI", "✅ Extracted Food: $foodName, FDC ID: $fdcId")
                            callback(fdcId, foodName)
                        } else {
                            callback(null, "Food ID not found")
                        }
                    } else {
                        callback(null, "No valid foods found")
                    }
                } else {
                    callback(null, "Invalid USDA response")
                }
            }
        })
    }

    // Step 2: Fetch Calories and Serving Size using fdcId
    fun fetchCalories(fdcId: Int, callback: (String, String) -> Unit) {
        val url = "$BASE_URL/food/$fdcId?api_key=$API_KEY"

        val client = OkHttpClient()
        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback("Error fetching calorie data", "")
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                if (responseBody != null) {
                    Log.d("USDAFoodAPI", "🔍 Calories Response: $responseBody")
                    val jsonObject = JSONObject(responseBody)

                    val foodName = jsonObject.optString("description", "Unknown Food")
                    val nutrients = jsonObject.optJSONArray("foodNutrients")
                    val servingSize = jsonObject.optDouble("servingSize", -1.0)
                    val servingUnit = jsonObject.optString("servingSizeUnit", "g")

                    var calories: Double? = null
                    val nutritionDetails = StringBuilder() // Stores all extracted nutrients

                    if (nutrients != null) {
                        for (i in 0 until nutrients.length()) {
                            val nutrient = nutrients.getJSONObject(i)
                            val nutrientId = nutrient.optInt("nutrientId", -1)
                            val nutrientName = nutrient.optJSONObject("nutrient")?.optString("name", "")
                            val amount = nutrient.optDouble("amount", 0.0)
                            val unit = nutrient.optJSONObject("nutrient")?.optString("unitName", "")

                            if (nutrientId == 1008 || nutrientName == "Energy") { // 1008 = Energy (kcal)
                                calories = amount
                            } else if (!nutrientName.isNullOrEmpty() && amount > 0) {
                                nutritionDetails.append("$nutrientName: $amount $unit\n")
                            }
                        }
                    }

                    if (calories != null && servingSize > 0) {
                        Log.d("USDAFoodAPI", "✅ Final Extracted Calories: $calories kcal per $servingSize $servingUnit")
                        Log.d("USDAFoodAPI", "🟢 Extra Nutrition Details: $nutritionDetails")

                        callback("$foodName - $calories kcal per $servingSize $servingUnit", nutritionDetails.toString().trim())
                    } else {
                        Log.e("USDAFoodAPI", "⚠️ Calories or Serving Size not found in response")
                        callback("$foodName - N/A kcal", "")
                    }
                } else {
                    callback("Error processing calorie data", "")
                }
            }
        })
    }

}
