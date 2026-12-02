package com.rodrixlf3.zlibandroid.data.remote

data class Session(
    val userId: String,
    val userKey: String,
)

data class Book(
    val id: String,
    val hash: String,
    val name: String,
    val authors: List<String>,
    val publisher: String,
    val year: String,
    val language: String,
    val extension: String,
    val size: String,
    val cover: String,
    val isbn: String,
    val description: String,
    val downloadUrl: String,
)

data class SearchResult(
    val books: List<Book>,
    val page: Int,
    val totalPages: Int,
)

data class DomainProbe(
    val domain: String,
    val reachable: Boolean,
    val statusCode: Int,
    val latencyMs: Long,
    val error: String = "",
)
