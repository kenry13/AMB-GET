package com.ambget.app.data.repository

import com.ambget.app.data.local.dao.ProductDao
import com.ambget.app.data.local.entity.CategoryEntity
import com.ambget.app.data.local.entity.CompatibilityEntity
import com.ambget.app.data.local.entity.ProductEntity
import com.ambget.app.data.local.model.ProductWithDetails
import com.ambget.app.data.local.model.ProductWithPrimaryImage
import kotlinx.coroutines.flow.Flow

class ProductRepository(private val productDao: ProductDao) {
    fun getProductById(productId: Long): Flow<ProductEntity?> = productDao.getProductById(productId)

    fun getProductWithDetailsById(productId: Long): Flow<ProductWithDetails?> =
        productDao.getProductWithDetailsById(productId)

    suspend fun findProductWithDetailsById(productId: Long): ProductWithDetails? =
        productDao.findProductWithDetailsById(productId)

    fun getRecommendedProducts(): Flow<List<ProductEntity>> = productDao.getRecommendedProducts()

    fun getRecommendedProductsWithImage(): Flow<List<ProductWithPrimaryImage>> =
        productDao.getRecommendedProductsWithImage()

    fun getLatestProducts(limit: Int = 10): Flow<List<ProductEntity>> = productDao.getLatestProducts(limit)

    fun getLatestProductsWithImage(limit: Int = 10): Flow<List<ProductWithPrimaryImage>> =
        productDao.getLatestProductsWithImage(limit)

    fun getAllCategories(): Flow<List<CategoryEntity>> = productDao.getAllCategories()

    fun getCategoryById(categoryId: Long): Flow<CategoryEntity?> = productDao.getCategoryById(categoryId)

    fun getAllCompatibilities(): Flow<List<CompatibilityEntity>> = productDao.getAllCompatibilities()

    fun getProductsFiltered(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null,
        sortBy: String? = null
    ): Flow<List<ProductEntity>> {
        return when (sortBy) {
            "PRICE_ASC" -> productDao.getProductsFilteredSortPriceAsc(categoryId, query, minPrice, maxPrice, compatibilityId)
            "PRICE_DESC" -> productDao.getProductsFilteredSortPriceDesc(categoryId, query, minPrice, maxPrice, compatibilityId)
            "NAME_ASC" -> productDao.getProductsFilteredSortNameAsc(categoryId, query, minPrice, maxPrice, compatibilityId)
            "NEWEST" -> productDao.getProductsFilteredSortNewest(categoryId, query, minPrice, maxPrice, compatibilityId)
            else -> productDao.getProductsFiltered(categoryId, query, minPrice, maxPrice, compatibilityId)
        }
    }

    fun getProductsFilteredWithImage(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null,
        sortBy: String? = null
    ): Flow<List<ProductWithPrimaryImage>> {
        return when (sortBy) {
            "PRICE_ASC" -> productDao.getProductsFilteredWithImageSortPriceAsc(categoryId, query, minPrice, maxPrice, compatibilityId)
            "PRICE_DESC" -> productDao.getProductsFilteredWithImageSortPriceDesc(categoryId, query, minPrice, maxPrice, compatibilityId)
            "NAME_ASC" -> productDao.getProductsFilteredWithImageSortNameAsc(categoryId, query, minPrice, maxPrice, compatibilityId)
            "NEWEST" -> productDao.getProductsFilteredWithImageSortNewest(categoryId, query, minPrice, maxPrice, compatibilityId)
            else -> productDao.getProductsFilteredWithImage(categoryId, query, minPrice, maxPrice, compatibilityId)
        }
    }

    suspend fun updateProductStock(productId: Long, newStock: Int) =
        productDao.updateProductStock(productId, newStock)

    suspend fun getPrimaryImageForProduct(productId: Long): String? =
        productDao.getPrimaryImageForProduct(productId)
}
