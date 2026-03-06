package com.catering.asparagus.di

/**
 * Clears the cached Bearer token in the HTTP client so the next request
 * loads a fresh token (e.g. after login or logout).
 */
interface BearerTokenClearer {
    fun clearBearerToken()
}
