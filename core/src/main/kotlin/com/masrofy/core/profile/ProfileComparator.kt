package com.masrofy.core.profile

import com.masrofy.core.id.IdGenerator

/**
 * 4-Tier Match Result for Profile Comparison (Rule 3 & Rule 9).
 */
enum class ProfileMatchConfidence {
    /** 1. Exact stable ID match (strongest evidence) */
    SAME_STABLE_ID,
    /** 2. Same name and color property */
    SAME_NAME_AND_COLOR,
    /** 3. Same name (case-insensitive) */
    SAME_NAME,
    /** 4. Semantic hash match from composite ID (same creation content fingerprint) */
    SEMANTIC_HASH_MATCH,
    /** No match */
    DIFFERENT,
}

object ProfileComparator {
    /**
     * Compares two profiles following strict priority ordering (Rule 3).
     * Stops at the first definitive match.
     */
    fun compare(source: Profile, target: Profile): ProfileMatchConfidence {
        if (source.id == target.id) {
            return ProfileMatchConfidence.SAME_STABLE_ID
        }

        val nameMatches = source.name.trim().equals(target.name.trim(), ignoreCase = true)
        val colorMatches = source.colorHex != null && target.colorHex != null &&
            source.colorHex.trim().equals(target.colorHex.trim(), ignoreCase = true)

        if (nameMatches && colorMatches) {
            return ProfileMatchConfidence.SAME_NAME_AND_COLOR
        }

        if (nameMatches) {
            return ProfileMatchConfidence.SAME_NAME
        }

        val sourceHash = IdGenerator.extractSemanticHash(source.id)
        val targetHash = IdGenerator.extractSemanticHash(target.id)
        if (sourceHash != null && targetHash != null && sourceHash == targetHash) {
            return ProfileMatchConfidence.SEMANTIC_HASH_MATCH
        }

        return ProfileMatchConfidence.DIFFERENT
    }
}
