package com.ambget.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.ambget.app.data.local.entity.CategoryEntity
import com.ambget.app.data.local.entity.CompatibilityEntity
import com.ambget.app.data.local.entity.ProductCompatibilityEntity
import com.ambget.app.data.local.entity.ProductEntity
import com.ambget.app.data.local.entity.ProductImageEntity
import com.ambget.app.data.local.entity.ProductSpecEntity
import com.ambget.app.data.local.model.ProductWithDetails
import com.ambget.app.data.local.model.ProductWithPrimaryImage
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE id = :productId")
    fun getProductById(productId: Long): Flow<ProductEntity?>

    @Transaction
    @Query("SELECT * FROM products WHERE id = :productId")
    fun getProductWithDetailsById(productId: Long): Flow<ProductWithDetails?>

    @Transaction
    @Query("SELECT * FROM products WHERE id = :productId")
    suspend fun findProductWithDetailsById(productId: Long): ProductWithDetails?

    @Query("""
        SELECT assetName FROM product_images 
        WHERE productId = :productId 
        ORDER BY sortOrder ASC 
        LIMIT 1
    """)
    suspend fun getPrimaryImageForProduct(productId: Long): String?

    @Query("SELECT * FROM products WHERE isRecommended = 1 ORDER BY createdAt DESC")
    fun getRecommendedProducts(): Flow<List<ProductEntity>>

    @Query("""
        SELECT p.*, (
            SELECT pi.assetName FROM product_images pi 
            WHERE pi.productId = p.id 
            ORDER BY pi.sortOrder ASC 
            LIMIT 1
        ) AS assetName
        FROM products p
        WHERE p.isRecommended = 1 
        ORDER BY p.createdAt DESC
    """)
    fun getRecommendedProductsWithImage(): Flow<List<ProductWithPrimaryImage>>

    @Query("SELECT * FROM products ORDER BY createdAt DESC LIMIT :limit")
    fun getLatestProducts(limit: Int): Flow<List<ProductEntity>>

    @Query("""
        SELECT p.*, (
            SELECT pi.assetName FROM product_images pi 
            WHERE pi.productId = p.id 
            ORDER BY pi.sortOrder ASC 
            LIMIT 1
        ) AS assetName
        FROM products p
        ORDER BY p.createdAt DESC 
        LIMIT :limit
    """)
    fun getLatestProductsWithImage(limit: Int): Flow<List<ProductWithPrimaryImage>>

    @Query("SELECT * FROM categories ORDER BY id ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :categoryId")
    fun getCategoryById(categoryId: Long): Flow<CategoryEntity?>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int

    @Query("SELECT * FROM compatibilities ORDER BY name ASC")
    fun getAllCompatibilities(): Flow<List<CompatibilityEntity>>

    @Query("""
        SELECT p.* FROM products p
        WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:compatibilityId IS NULL OR EXISTS (
              SELECT 1 FROM product_compatibilities pc 
              WHERE pc.productId = p.id AND pc.compatibilityId = :compatibilityId
          ))
          AND (:query IS NULL OR :query = '' OR (
              p.name LIKE '%' || :query || '%' OR
              p.brand LIKE '%' || :query || '%' OR
              EXISTS (
                  SELECT 1 FROM product_compatibilities pc_q 
                  JOIN compatibilities c_q ON pc_q.compatibilityId = c_q.id 
                  WHERE pc_q.productId = p.id AND c_q.name LIKE '%' || :query || '%'
              )
          ))
        ORDER BY p.id ASC
    """)
    fun getProductsFiltered(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null
    ): Flow<List<ProductEntity>>

    @Query("""
        SELECT p.* FROM products p
        WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:compatibilityId IS NULL OR EXISTS (
              SELECT 1 FROM product_compatibilities pc 
              WHERE pc.productId = p.id AND pc.compatibilityId = :compatibilityId
          ))
          AND (:query IS NULL OR :query = '' OR (
              p.name LIKE '%' || :query || '%' OR
              p.brand LIKE '%' || :query || '%' OR
              EXISTS (
                  SELECT 1 FROM product_compatibilities pc_q 
                  JOIN compatibilities c_q ON pc_q.compatibilityId = c_q.id 
                  WHERE pc_q.productId = p.id AND c_q.name LIKE '%' || :query || '%'
              )
          ))
        ORDER BY p.price ASC
    """)
    fun getProductsFilteredSortPriceAsc(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null
    ): Flow<List<ProductEntity>>

    @Query("""
        SELECT p.* FROM products p
        WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:compatibilityId IS NULL OR EXISTS (
              SELECT 1 FROM product_compatibilities pc 
              WHERE pc.productId = p.id AND pc.compatibilityId = :compatibilityId
          ))
          AND (:query IS NULL OR :query = '' OR (
              p.name LIKE '%' || :query || '%' OR
              p.brand LIKE '%' || :query || '%' OR
              EXISTS (
                  SELECT 1 FROM product_compatibilities pc_q 
                  JOIN compatibilities c_q ON pc_q.compatibilityId = c_q.id 
                  WHERE pc_q.productId = p.id AND c_q.name LIKE '%' || :query || '%'
              )
          ))
        ORDER BY p.price DESC
    """)
    fun getProductsFilteredSortPriceDesc(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null
    ): Flow<List<ProductEntity>>

    @Query("""
        SELECT p.* FROM products p
        WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:compatibilityId IS NULL OR EXISTS (
              SELECT 1 FROM product_compatibilities pc 
              WHERE pc.productId = p.id AND pc.compatibilityId = :compatibilityId
          ))
          AND (:query IS NULL OR :query = '' OR (
              p.name LIKE '%' || :query || '%' OR
              p.brand LIKE '%' || :query || '%' OR
              EXISTS (
                  SELECT 1 FROM product_compatibilities pc_q 
                  JOIN compatibilities c_q ON pc_q.compatibilityId = c_q.id 
                  WHERE pc_q.productId = p.id AND c_q.name LIKE '%' || :query || '%'
              )
          ))
        ORDER BY p.name ASC
    """)
    fun getProductsFilteredSortNameAsc(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null
    ): Flow<List<ProductEntity>>

    @Query("""
        SELECT p.* FROM products p
        WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:compatibilityId IS NULL OR EXISTS (
              SELECT 1 FROM product_compatibilities pc 
              WHERE pc.productId = p.id AND pc.compatibilityId = :compatibilityId
          ))
          AND (:query IS NULL OR :query = '' OR (
              p.name LIKE '%' || :query || '%' OR
              p.brand LIKE '%' || :query || '%' OR
              EXISTS (
                  SELECT 1 FROM product_compatibilities pc_q 
                  JOIN compatibilities c_q ON pc_q.compatibilityId = c_q.id 
                  WHERE pc_q.productId = p.id AND c_q.name LIKE '%' || :query || '%'
              )
          ))
        ORDER BY p.createdAt DESC
    """)
    fun getProductsFilteredSortNewest(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null
    ): Flow<List<ProductEntity>>

    @Query("""
        SELECT p.*, (
            SELECT pi.assetName FROM product_images pi 
            WHERE pi.productId = p.id 
            ORDER BY pi.sortOrder ASC 
            LIMIT 1
        ) AS assetName 
        FROM products p
        WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:compatibilityId IS NULL OR EXISTS (
              SELECT 1 FROM product_compatibilities pc 
              WHERE pc.productId = p.id AND pc.compatibilityId = :compatibilityId
          ))
          AND (:query IS NULL OR :query = '' OR (
              p.name LIKE '%' || :query || '%' OR
              p.brand LIKE '%' || :query || '%' OR
              EXISTS (
                  SELECT 1 FROM product_compatibilities pc_q 
                  JOIN compatibilities c_q ON pc_q.compatibilityId = c_q.id 
                  WHERE pc_q.productId = p.id AND c_q.name LIKE '%' || :query || '%'
              )
          ))
        ORDER BY p.id ASC
    """)
    fun getProductsFilteredWithImage(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null
    ): Flow<List<ProductWithPrimaryImage>>

    @Query("""
        SELECT p.*, (
            SELECT pi.assetName FROM product_images pi 
            WHERE pi.productId = p.id 
            ORDER BY pi.sortOrder ASC 
            LIMIT 1
        ) AS assetName 
        FROM products p
        WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:compatibilityId IS NULL OR EXISTS (
              SELECT 1 FROM product_compatibilities pc 
              WHERE pc.productId = p.id AND pc.compatibilityId = :compatibilityId
          ))
          AND (:query IS NULL OR :query = '' OR (
              p.name LIKE '%' || :query || '%' OR
              p.brand LIKE '%' || :query || '%' OR
              EXISTS (
                  SELECT 1 FROM product_compatibilities pc_q 
                  JOIN compatibilities c_q ON pc_q.compatibilityId = c_q.id 
                  WHERE pc_q.productId = p.id AND c_q.name LIKE '%' || :query || '%'
              )
          ))
        ORDER BY p.price ASC
    """)
    fun getProductsFilteredWithImageSortPriceAsc(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null
    ): Flow<List<ProductWithPrimaryImage>>

    @Query("""
        SELECT p.*, (
            SELECT pi.assetName FROM product_images pi 
            WHERE pi.productId = p.id 
            ORDER BY pi.sortOrder ASC 
            LIMIT 1
        ) AS assetName 
        FROM products p
        WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:compatibilityId IS NULL OR EXISTS (
              SELECT 1 FROM product_compatibilities pc 
              WHERE pc.productId = p.id AND pc.compatibilityId = :compatibilityId
          ))
          AND (:query IS NULL OR :query = '' OR (
              p.name LIKE '%' || :query || '%' OR
              p.brand LIKE '%' || :query || '%' OR
              EXISTS (
                  SELECT 1 FROM product_compatibilities pc_q 
                  JOIN compatibilities c_q ON pc_q.compatibilityId = c_q.id 
                  WHERE pc_q.productId = p.id AND c_q.name LIKE '%' || :query || '%'
              )
          ))
        ORDER BY p.price DESC
    """)
    fun getProductsFilteredWithImageSortPriceDesc(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null
    ): Flow<List<ProductWithPrimaryImage>>

    @Query("""
        SELECT p.*, (
            SELECT pi.assetName FROM product_images pi 
            WHERE pi.productId = p.id 
            ORDER BY pi.sortOrder ASC 
            LIMIT 1
        ) AS assetName 
        FROM products p
        WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:compatibilityId IS NULL OR EXISTS (
              SELECT 1 FROM product_compatibilities pc 
              WHERE pc.productId = p.id AND pc.compatibilityId = :compatibilityId
          ))
          AND (:query IS NULL OR :query = '' OR (
              p.name LIKE '%' || :query || '%' OR
              p.brand LIKE '%' || :query || '%' OR
              EXISTS (
                  SELECT 1 FROM product_compatibilities pc_q 
                  JOIN compatibilities c_q ON pc_q.compatibilityId = c_q.id 
                  WHERE pc_q.productId = p.id AND c_q.name LIKE '%' || :query || '%'
              )
          ))
        ORDER BY p.name ASC
    """)
    fun getProductsFilteredWithImageSortNameAsc(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null
    ): Flow<List<ProductWithPrimaryImage>>

    @Query("""
        SELECT p.*, (
            SELECT pi.assetName FROM product_images pi 
            WHERE pi.productId = p.id 
            ORDER BY pi.sortOrder ASC 
            LIMIT 1
        ) AS assetName 
        FROM products p
        WHERE (:categoryId IS NULL OR p.categoryId = :categoryId)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:compatibilityId IS NULL OR EXISTS (
              SELECT 1 FROM product_compatibilities pc 
              WHERE pc.productId = p.id AND pc.compatibilityId = :compatibilityId
          ))
          AND (:query IS NULL OR :query = '' OR (
              p.name LIKE '%' || :query || '%' OR
              p.brand LIKE '%' || :query || '%' OR
              EXISTS (
                  SELECT 1 FROM product_compatibilities pc_q 
                  JOIN compatibilities c_q ON pc_q.compatibilityId = c_q.id 
                  WHERE pc_q.productId = p.id AND c_q.name LIKE '%' || :query || '%'
              )
          ))
        ORDER BY p.createdAt DESC
    """)
    fun getProductsFilteredWithImageSortNewest(
        categoryId: Long? = null,
        query: String? = null,
        minPrice: Long? = null,
        maxPrice: Long? = null,
        compatibilityId: Long? = null
    ): Flow<List<ProductWithPrimaryImage>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProductImages(images: List<ProductImageEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProductSpecs(specs: List<ProductSpecEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCompatibility(compatibility: CompatibilityEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCompatibilities(compatibilities: List<CompatibilityEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProductCompatibilities(productCompatibilities: List<ProductCompatibilityEntity>)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("UPDATE products SET stock = :newStock WHERE id = :productId")
    suspend fun updateProductStock(productId: Long, newStock: Int)
}
