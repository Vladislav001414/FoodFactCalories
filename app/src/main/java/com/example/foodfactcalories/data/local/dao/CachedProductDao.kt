package com.example.foodfactcalories.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.example.foodfactcalories.data.local.database.Relation.ProductWithNutrients
import com.example.foodfactcalories.data.local.entities.CachedProductEntity
import com.example.foodfactcalories.data.local.entities.CachedProductNutrientsEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface CachedProductDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProducts(products: List<CachedProductEntity>)

    @Query("SELECT * FROM cached_products")
    fun getCachedProducts(): Flow<List<CachedProductEntity>>

    @Query("SELECT COUNT(*) FROM cached_products")
    suspend fun getProductsCount(): Int

    @Transaction
    @Query("SELECT * FROM cached_products WHERE id = :id")
    suspend fun getProductWithNutrients(id: Int): ProductWithNutrients?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNutrients(nutrients: CachedProductNutrientsEntity)



}