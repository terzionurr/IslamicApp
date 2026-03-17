package com.trzonur.islamicapp.data.repository

import android.content.Context
import com.trzonur.islamicapp.data.remote.dto.DuaDto
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DuaRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore
) {
    suspend fun fetchDualar(): Result<List<DuaDto>> {
        val firestoreResult = runCatching { fetchFromFirestore() }
        return if (firestoreResult.isSuccess && firestoreResult.getOrNull()?.isNotEmpty() == true) {
            firestoreResult
        } else {
            runCatching { fetchFromLocalAssets() }
        }
    }

    suspend fun fetchDualarByKategori(kategori: String): Result<List<DuaDto>> {
        val firestoreResult = runCatching { fetchFromFirestoreByKategori(kategori) }
        return if (firestoreResult.isSuccess && firestoreResult.getOrNull()?.isNotEmpty() == true) {
            firestoreResult
        } else {
            runCatching { fetchFromLocalAssets().filter { it.kategori == kategori } }
        }
    }

    suspend fun seedFirestore(): Result<Unit> = runCatching {
        val localDuas = fetchFromLocalAssets()
        val batch = firestore.batch()
        val collectionRef = firestore.collection("dualar")

        localDuas.forEach { dua ->
            val docRef = collectionRef.document(dua.id.toString())
            batch.set(docRef, dua)
        }
        batch.commit().await()
    }

    private suspend fun fetchFromFirestore(): List<DuaDto> {
        val snapshot = firestore.collection("dualar").get().await()
        return snapshot.documents.mapNotNull { parseDuaFromFirestore(it) }
    }

    private suspend fun fetchFromFirestoreByKategori(kategori: String): List<DuaDto> {
        val snapshot = firestore.collection("dualar")
            .whereEqualTo("kategori", kategori)
            .get()
            .await()
        return snapshot.documents.mapNotNull { parseDuaFromFirestore(it) }
    }

    private fun parseDuaFromFirestore(
        document: com.google.firebase.firestore.DocumentSnapshot
    ): DuaDto? {
        return try {
            DuaDto(
                id = (document.getLong("id") ?: 0L).toInt(),
                kategori = document.getString("kategori") ?: "",
                baslik = document.getString("baslik") ?: "",
                arapca = document.getString("arapca") ?: "",
                okunus = document.getString("okunus") ?: "",
                meal = document.getString("meal") ?: "",
                gorsel = document.getString("gorsel") ?: "",
                favori_mi = document.getBoolean("favori_mi") ?: false
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun fetchFromLocalAssets(): List<DuaDto> {
        val json = context.assets.open("dualar.json").bufferedReader().use { it.readText() }
        val array = JSONArray(json)
        return (0 until array.length()).map { index ->
            val obj = array.getJSONObject(index)
            DuaDto(
                id = obj.optInt("id", index),
                kategori = obj.optString("kategori", ""),
                baslik = obj.optString("baslik", ""),
                arapca = obj.optString("arapca", ""),
                okunus = obj.optString("okunus", ""),
                meal = obj.optString("meal", ""),
                gorsel = obj.optString("gorsel", ""),
                favori_mi = obj.optBoolean("favori_mi", false)
            )
        }
    }
}
