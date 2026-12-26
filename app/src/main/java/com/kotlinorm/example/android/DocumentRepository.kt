package com.kotlinorm.example.android

import com.kotlinorm.orm.insert.insert
import com.kotlinorm.orm.select.where
import com.kotlinorm.orm.select.select

class DocumentRepository {
    fun all(): List<MarkdownDocument> = MarkdownDocument()
        .select()
        .orderByDesc { it.updatedAt }
        .toList()

    fun find(id: Long): MarkdownDocument? = MarkdownDocument()
        .select()
        .where { it.id == id }
        .firstOrNull()

    fun create(title: String, content: String, favorite: Boolean): MarkdownDocument {
        val now = System.currentTimeMillis()
        val document = MarkdownDocument(
            title = title.trim(),
            content = content,
            favorite = favorite,
            createdAt = now,
            updatedAt = now
        )
        val id = document.insert().withId().execute().lastInsertId
            ?: error("SQLite did not return the generated document id")
        return find(id) ?: error("The saved document could not be loaded")
    }

    fun update(document: MarkdownDocument): MarkdownDocument {
        val id = requireNotNull(document.id) { "Document id is required" }
        val title = document.title.orEmpty().trim()
        val content = document.content.orEmpty()
        val favorite = document.favorite == true
        val updatedAt = System.currentTimeMillis()

        MarkdownDocument()
            .where { it.id == id }
            .update {
                it.title = title
                it.content = content
                it.favorite = favorite
                it.updatedAt = updatedAt
            }
            .execute()

        return find(id) ?: error("The updated document could not be loaded")
    }

    fun setFavorite(document: MarkdownDocument, favorite: Boolean) {
        val id = requireNotNull(document.id) { "Document id is required" }
        MarkdownDocument()
            .where { it.id == id }
            .update {
                it.favorite = favorite
                it.updatedAt = System.currentTimeMillis()
            }
            .execute()
    }

    fun delete(id: Long) {
        MarkdownDocument()
            .where { it.id == id }
            .delete()
            .execute()
    }
}
