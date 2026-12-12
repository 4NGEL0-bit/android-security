package com.student.securenotes.utils

object InputValidator {

    fun isValidTitle(title: String?): Boolean {
        return !title.isNullOrBlank() && title.trim().isNotEmpty()
    }

    fun sanitizeTitle(title: String): String {
        return title.trim()
    }

    fun sanitizeContent(content: String?): String {
        return content?.trim() ?: ""
    }

    fun validateNote(title: String?, content: String?): ValidationResult {
        return when {
            title.isNullOrBlank() -> ValidationResult.Error("Title cannot be empty")
            title.trim().length < 1 -> ValidationResult.Error("Title is too short")
            else -> ValidationResult.Success
        }
    }

    sealed class ValidationResult {
        object Success : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }
}