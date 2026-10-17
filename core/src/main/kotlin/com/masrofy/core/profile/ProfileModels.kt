package com.masrofy.core.profile

import com.masrofy.core.model.AppSettings
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import java.time.Instant

/**
 * Multi-Profile Entity Model (Rule 2 & Rule 4).
 * Tracks profile identity, active status, and data origin provenance fields directly on the entity.
 */
data class Profile(
    /** Self-describing composite stable ID (PRF-v1-...) */
    val id: String,
    val name: String,
    val isActive: Boolean,
    val isImported: Boolean = false,
    val importedFrom: String? = null,
    val importedAt: Instant? = null,
    val originalProfileName: String? = null,
    val colorHex: String? = null,
)

/**
 * Complete self-contained data bundle for a profile (Rule 5 & Rule 7).
 */
data class ProfileDataBundle(
    val profile: Profile,
    val state: MasrofyState,
)

/**
 * Type of operation triggering an automated or manual backup (Rule 10 & Rule 16).
 */
enum class BackupOperationType {
    MANUAL,
    AUTO_BEFORE_MERGE,
    AUTO_BEFORE_RESTORE,
    AUTO_BEFORE_IMPORT,
}
