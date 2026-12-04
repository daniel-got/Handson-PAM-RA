package com.example.laporkampus.ai

import com.example.laporkampus.model.GEDUNG
import com.example.laporkampus.model.KATEGORI
import com.example.laporkampus.model.URGENSI
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

val SKEMA_SARAN: JsonObject = buildJsonObject {
    put("type", "OBJECT")
    putJsonObject("properties") {
        putJsonObject("kategori") {
            put("type", "STRING")
            putJsonArray("enum") { KATEGORI.forEach { add(it) } }
        }
        putJsonObject("gedung") {
            put("type", "STRING")
            putJsonArray("enum") { GEDUNG.forEach { add(it) } }
        }
        putJsonObject("urgensi") {
            put("type", "STRING")
            putJsonArray("enum") { URGENSI.forEach { add(it) } }
        }
        putJsonObject("alasan") {
            put("type", "STRING")
        }
    }
    putJsonArray("required") {
        add("kategori")
        add("gedung")
        add("urgensi")
    }
}
