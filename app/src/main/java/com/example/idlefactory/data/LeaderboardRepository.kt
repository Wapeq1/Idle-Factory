package com.example.idlefactory.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore

class LeaderboardRepository {
    private val scores = Firebase.firestore.collection("leaderboard")

    fun sendScore(pseudo: String, score: Long) {
        val uid = Firebase.auth.currentUser?.uid ?: return
        scores.document(uid).set(mapOf("pseudo" to pseudo, "score" to score))
    }

    fun loadTop10(onResult: (List<Pair<String, Long>>) -> Unit) {
        scores.orderBy("score", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { result ->
                onResult(result.map {
                    (it.getString("pseudo") ?: "?") to (it.getLong("score") ?: 0L)
                })
            }
    }
}
