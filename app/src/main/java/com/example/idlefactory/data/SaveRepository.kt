package com.example.idlefactory.data

import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

data class SaveData(
    val username: String,
    val money: Long,
    val totalEarned: Long,
    val owned: Map<String, Int>,
    val blueprints: Long,
    val rebirths: Int,
    val lastSaved: Long
)

// Field names used by the first version of the game.
private val LEGACY_FIELDS = mapOf(
    "machines" to "MACHINE",
    "robots" to "ROBOT",
    "clickLevel" to "BETTER_TOOLS",
    "turboLevel" to "TURBO"
)

class SaveRepository {
    private val saves = Firebase.firestore.collection("saves")

    fun save(uid: String, data: SaveData) {
        saves.document(uid).set(
            mapOf(
                "username" to data.username,
                "money" to data.money,
                "totalEarned" to data.totalEarned,
                "owned" to data.owned,
                "blueprints" to data.blueprints,
                "rebirths" to data.rebirths,
                "lastSaved" to data.lastSaved
            )
        )
    }

    /** onSuccess receives null for a new player. */
    fun load(uid: String, onSuccess: (SaveData?) -> Unit, onError: () -> Unit) {
        saves.document(uid).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    onSuccess(null)
                } else {
                    fun long(key: String) = doc.getLong(key) ?: 0L
                    val saved = doc.get("owned") as? Map<*, *>
                    val owned = if (saved != null) {
                        saved.entries.associate {
                            it.key.toString() to ((it.value as? Number)?.toInt() ?: 0)
                        }
                    } else {
                        LEGACY_FIELDS.entries.associate { (old, new) -> new to long(old).toInt() }
                    }
                    onSuccess(
                        SaveData(
                            username = doc.getString("username") ?: doc.getString("pseudo") ?: "",
                            money = long("money"),
                            totalEarned = long("totalEarned"),
                            owned = owned,
                            blueprints = long("blueprints"),
                            rebirths = long("rebirths").toInt(),
                            lastSaved = long("lastSaved")
                        )
                    )
                }
            }
            .addOnFailureListener { onError() }
    }
}
