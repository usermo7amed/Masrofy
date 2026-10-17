package com.masrofy.core.data

import com.masrofy.core.model.MasrofyState
import com.masrofy.core.profile.MergeDecision
import com.masrofy.core.profile.Profile
import com.masrofy.core.profile.ProfileDataBundle
import kotlinx.coroutines.flow.Flow

/** Domain-facing contract for data persistence and multi-profile operations. */
interface MasrofyRepository {
    fun observeState(): Flow<MasrofyState>
    suspend fun getState(): MasrofyState
    suspend fun initializeIfNeeded()
    suspend fun replaceState(state: MasrofyState)
    suspend fun updateState(transform: (MasrofyState) -> MasrofyState)

    // Multi-Profile APIs (Rule 1 & Rule 6)
    fun observeProfiles(): Flow<List<Profile>>
    fun observeActiveProfile(): Flow<Profile?>
    suspend fun getActiveProfile(): Profile
    suspend fun getAllProfiles(): List<Profile>
    suspend fun switchProfile(profileId: String)
    suspend fun createProfile(name: String, colorHex: String? = null, activate: Boolean = false): Profile
    suspend fun updateProfile(profileId: String, name: String, colorHex: String? = null): Profile
    suspend fun deleteProfile(profileId: String)
    suspend fun importAsNewProfile(bundle: ProfileDataBundle, autoActivate: Boolean = false): Profile
    suspend fun mergeIntoActiveProfile(bundle: ProfileDataBundle, categoryDecisions: Map<String, MergeDecision> = emptyMap())
    suspend fun getProfileState(profileId: String): MasrofyState
    suspend fun exportProfile(profileId: String): ProfileDataBundle
}
