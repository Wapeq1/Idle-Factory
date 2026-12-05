package com.example.idlefactory.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore

data class Score(val uid: String, val username: String, val score: Double)

class LeaderboardRepository {
    private val scores = Firebase.firestore.collection("leaderboard")

    fun sendScore(username: String, score: Double) {
        val uid = Firebase.auth.currentUser?.uid ?: return
        scores.document(uid).set(mapOf("username" to username, "score" to score))
    }

    fun loadTop10(onSuccess: (List<Score>) -> Unit, onError: () -> Unit) {
        scores.orderBy("score", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { result ->
                onSuccess(result.documents.map {
                    Score(it.id, it.getString("username") ?: it.getString("pseudo") ?: "?", it.getDouble("score") ?: 0.0)
                })
            }
            .addOnFailureListener { onError() }
    }
}
