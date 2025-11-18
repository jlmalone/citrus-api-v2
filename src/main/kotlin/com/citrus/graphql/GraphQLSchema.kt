package com.citrus.graphql

import com.citrus.models.*
import com.citrus.storage.ProductStorage
import com.expediagroup.graphql.server.operations.Query
import com.expediagroup.graphql.server.operations.Mutation

class ProductQuery : Query {
    fun products(): List<Product> = ProductStorage.getAll()

    fun product(id: String): Product? = ProductStorage.getById(id)

    fun productsByCategory(category: String): List<Product> =
        ProductStorage.getAll().filter { it.category == category }
}

class ProductMutation : Mutation {
    fun createProduct(input: CreateProductInput): Product {
        return ProductStorage.create(
            CreateProductRequest(
                name = input.name,
                description = input.description,
                price = input.price,
                category = input.category,
                inStock = input.inStock
            )
        )
    }

    fun updateProduct(id: String, input: UpdateProductInput): Product? {
        return ProductStorage.update(
            id,
            UpdateProductRequest(
                name = input.name,
                description = input.description,
                price = input.price,
                category = input.category,
                inStock = input.inStock
            )
        )
    }

    fun deleteProduct(id: String): Boolean = ProductStorage.delete(id)
}

data class CreateProductInput(
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val inStock: Boolean = true
)

data class UpdateProductInput(
    val name: String? = null,
    val description: String? = null,
    val price: Double? = null,
    val category: String? = null,
    val inStock: Boolean? = null
)
