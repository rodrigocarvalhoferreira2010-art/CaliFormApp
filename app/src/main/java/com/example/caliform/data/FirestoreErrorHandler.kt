package com.example.caliform.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

fun handleFirestoreError(error: Exception, operationType: OperationType, path: String?) {
    val auth = runCatching { Firebase.auth }.getOrNull()
    val user = auth?.currentUser
    val errInfo = JSONObject().apply {
        put("error", error.message ?: error.toString())
        put("operationType", operationType.name.lowercase())
        put("path", path ?: JSONObject.NULL)
        put("authInfo", JSONObject().apply {
            put("userId", user?.uid ?: JSONObject.NULL)
            put("email", user?.email ?: JSONObject.NULL)
            put("emailVerified", user?.isEmailVerified ?: false)
            put("isAnonymous", user?.isAnonymous ?: false)
            put("providerInfo", JSONArray().apply {
                user?.providerData?.forEach { p ->
                    put(JSONObject().apply {
                        put("providerId", p.providerId)
                        put("displayName", p.displayName ?: JSONObject.NULL)
                        put("email", p.email ?: JSONObject.NULL)
                    })
                }
            })
        })
    }
    Log.e("FirestoreError", "Firestore Permission/Operation Error: $errInfo", error)
}
