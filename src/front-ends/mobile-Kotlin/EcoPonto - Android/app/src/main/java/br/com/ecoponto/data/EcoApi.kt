package br.com.ecoponto.data

// Cliente HTTP da API EcoPonto (Spring Boot). Usa apenas HttpURLConnection e org.json,
// que já fazem parte do Android, então não exige novas dependências no Gradle.

import android.content.Context
import br.com.ecoponto.models.DemoReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object ApiConfig {
    // 10.0.2.2 é o "localhost" do computador visto de dentro do emulador Android.
    // Em um celular físico, troque pelo IP do computador na rede (ex.: http://192.168.0.10:8080)
    // ou pela URL de produção (preferencialmente https).
    const val BASE_URL = "http://10.0.2.2:8080"
}

// Erro devolvido pela API (ou falha de conexão, com status 0).
class ApiException(message: String, val status: Int) : Exception(message)

data class ApiUser(val id: Long, val nome: String, val email: String, val perfil: String)

// Guarda o token JWT no armazenamento privado do app para manter a sessão aberta.
class SessionStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("ecoponto_sessao", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString("token", null)
        set(value) {
            prefs.edit().apply {
                if (value == null) remove("token") else putString("token", value)
            }.apply()
        }
}

class EcoApi(private val session: SessionStore) {

    suspend fun login(email: String, senha: String): ApiUser {
        val corpo = JSONObject().put("email", email).put("senha", senha)
        val resposta = request("POST", "/api/auth/login", corpo)
        session.token = resposta.getString("token")
        return try {
            usuarioAtual()
        } catch (e: ApiException) {
            session.token = null
            throw e
        }
    }

    suspend fun cadastrar(nome: String, email: String, senha: String) {
        val corpo = JSONObject().put("nome", nome).put("email", email).put("senha", senha)
        request("POST", "/api/auth/cadastro", corpo)
    }

    suspend fun usuarioAtual(): ApiUser {
        val json = request("GET", "/api/usuarios/me")
        return ApiUser(
            id = json.getLong("id"),
            nome = json.getString("nome"),
            email = json.getString("email"),
            perfil = json.getString("perfil")
        )
    }

    fun sair() {
        session.token = null
    }

    suspend fun minhasDenuncias(): List<DemoReport> {
        val lista = requestArray("/api/denuncias/minhas")
        return (0 until lista.length()).map { toReport(lista.getJSONObject(it)) }
    }

    suspend fun criarDenuncia(
        title: String,
        description: String,
        category: String,
        address: String
    ): DemoReport {
        // A API não tem campo de título: ele viaja como primeira linha da descrição
        // e é separado novamente em toReport().
        val corpo = JSONObject()
            .put("descricao", "$title$TITLE_SEPARATOR$description")
            .put("endereco", address)
            .put("categoria", category)
        return toReport(request("POST", "/api/denuncias", corpo))
    }

    // ---------- conversão API -> modelo usado pelas telas ----------

    private fun toReport(json: JSONObject): DemoReport {
        val categoria = json.optStringOrNull("categoria")
        val descricao = json.getString("descricao")
        val partes = descricao.split(TITLE_SEPARATOR, limit = 2)
        val titulo = if (partes.size == 2) partes[0] else (categoria ?: "Denúncia")
        val texto = if (partes.size == 2) partes[1] else descricao

        return DemoReport(
            id = json.getLong("id").toInt(),
            title = titulo,
            description = texto,
            category = categoria ?: "Não informada",
            address = json.getString("endereco"),
            status = when (json.getString("status")) {
                "PENDENTE" -> "Pendente"
                "EM_ANALISE" -> "Em andamento"
                "RESOLVIDA" -> "Resolvida"
                else -> json.getString("status")
            },
            date = formatarData(json.getString("dataCriacao"))
        )
    }

    private fun formatarData(iso: String): String = try {
        LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm"))
    } catch (e: Exception) {
        iso
    }

    private fun JSONObject.optStringOrNull(chave: String): String? =
        if (isNull(chave) || !has(chave)) null else getString(chave)

    // ---------- HTTP ----------

    private suspend fun request(
        metodo: String,
        caminho: String,
        corpo: JSONObject? = null
    ): JSONObject = JSONObject(execute(metodo, caminho, corpo?.toString()).ifBlank { "{}" })

    private suspend fun requestArray(caminho: String): JSONArray =
        JSONArray(execute("GET", caminho, null).ifBlank { "[]" })

    private suspend fun execute(metodo: String, caminho: String, corpo: String?): String =
        withContext(Dispatchers.IO) {
            val conexao = URL(ApiConfig.BASE_URL + caminho).openConnection() as HttpURLConnection
            try {
                conexao.requestMethod = metodo
                conexao.connectTimeout = 10_000
                conexao.readTimeout = 15_000
                conexao.setRequestProperty("Accept", "application/json")
                session.token?.let { conexao.setRequestProperty("Authorization", "Bearer $it") }

                if (corpo != null) {
                    conexao.doOutput = true
                    conexao.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    conexao.outputStream.use { it.write(corpo.toByteArray(Charsets.UTF_8)) }
                }

                val status = conexao.responseCode
                val stream = if (status in 200..299) conexao.inputStream else conexao.errorStream
                val texto = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""

                if (status !in 200..299) throw ApiException(mensagemDeErro(texto, status), status)
                texto
            } catch (e: IOException) {
                throw ApiException(
                    "Não foi possível conectar ao servidor. Verifique sua conexão.",
                    0
                )
            } finally {
                conexao.disconnect()
            }
        }

    private fun mensagemDeErro(corpo: String, status: Int): String {
        try {
            val json = JSONObject(corpo)
            json.optJSONObject("erros")?.let { erros ->
                return erros.keys().asSequence().map { erros.getString(it) }.joinToString(" ")
            }
            if (json.has("erro")) return json.getString("erro")
        } catch (e: Exception) {
            // corpo não é JSON: usa a mensagem padrão abaixo
        }
        return when (status) {
            401 -> "Sessão expirada. Entre novamente."
            403 -> "Você não tem permissão para esta ação."
            else -> "Não foi possível concluir a operação."
        }
    }

    private companion object {
        const val TITLE_SEPARATOR = "\n\n"
    }
}
