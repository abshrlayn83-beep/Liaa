package com.leya.app
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray
import org.json.JSONObject

/** تخزين مشفّر على الجهاز فقط. */
class Store(c: Context) {
    private val sp = EncryptedSharedPreferences.create(
        c, "leya_secure", MasterKey.Builder(c).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM)

    private fun list(k: String) = JSONArray(sp.getString(k, "[]"))
    private fun push(k: String, o: JSONObject, max: Int = 200) {
        val a = list(k); val n = JSONArray().put(o)
        for (i in 0 until minOf(a.length(), max - 1)) n.put(a.get(i))
        sp.edit().putString(k, n.toString()).apply()
    }
    fun addItem(type: String, text: String) = push("items", JSONObject().put("type", type).put("text", text).put("t", System.currentTimeMillis()))
    fun items(): List<Pair<String, String>> = list("items").let { a -> (0 until a.length()).map { a.getJSONObject(it).let { o -> o.getString("type") to o.getString("text") } } }
    fun addInbox(app: String, from: String, text: String, important: Boolean) =
        push("inbox", JSONObject().put("app", app).put("from", from).put("text", text).put("imp", important))
    fun inbox(): List<JSONObject> = list("inbox").let { a -> (0 until a.length()).map { a.getJSONObject(it) } }
    fun allowed(): Set<String> = sp.getStringSet("allowed", emptySet()) ?: emptySet()
    fun setAllowed(pkg: String, on: Boolean) = sp.edit().putStringSet("allowed", allowed().toMutableSet().also { if (on) it.add(pkg) else it.remove(pkg) }).apply()
}
