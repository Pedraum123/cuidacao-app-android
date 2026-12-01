package br.com.cuidacao.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ViaCepResult(
    val cep: String,
    val logradouro: String,
    val bairro: String,
    val localidade: String,
    val uf: String
)

object ViaCepService {
    suspend fun lookupCep(rawCep: String): ViaCepResult? = withContext(Dispatchers.IO) {
        val digits = rawCep.filter { it.isDigit() }
        if (digits.length != 8) return@withContext null
        try {
            val url = URL("https://viacep.com.br/ws/$digits/json/")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode != 200) return@withContext null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            if (json.optBoolean("erro", false)) return@withContext null
            ViaCepResult(
                cep = json.optString("cep", digits),
                logradouro = json.optString("logradouro", ""),
                bairro = json.optString("bairro", ""),
                localidade = json.optString("localidade", ""),
                uf = json.optString("uf", "")
            )
        } catch (_: Exception) {
            null
        }
    }
}
