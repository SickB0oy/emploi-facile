package com.emploifacile.app.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONObject
import java.io.File

/** Les informations de la personne, saisies une seule fois. Restent sur le téléphone. */
data class Profile(
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val city: String = "",
    /** Petit message personnel ajouté aux candidatures (facultatif). */
    val pitch: String = "",
    /** Nom d'origine du CV choisi (vide = pas de CV). */
    val cvName: String = "",
) {
    val fullName: String get() = "$firstName $lastName".trim()
    val hasCv: Boolean get() = cvName.isNotBlank()

    /** Le minimum pour postuler en un toucher. */
    val isComplete: Boolean get() = firstName.isNotBlank() && lastName.isNotBlank() && phone.isNotBlank()

    fun toJson(): JSONObject = JSONObject()
        .put("firstName", firstName).put("lastName", lastName).put("phone", phone)
        .put("email", email).put("city", city).put("pitch", pitch).put("cvName", cvName)

    companion object {
        fun fromJson(o: JSONObject) = Profile(
            firstName = o.optString("firstName"),
            lastName = o.optString("lastName"),
            phone = o.optString("phone"),
            email = o.optString("email"),
            city = o.optString("city"),
            pitch = o.optString("pitch"),
            cvName = o.optString("cvName"),
        )
    }
}

class ProfileStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("profil", Context.MODE_PRIVATE)

    fun load(): Profile = prefs.getString("profile", null)
        ?.let { runCatching { Profile.fromJson(JSONObject(it)) }.getOrNull() }
        ?: Profile()

    fun save(p: Profile) {
        prefs.edit().putString("profile", p.toJson().toString()).apply()
    }

    /** Le CV est copié dans l'espace privé de l'appli (il reste même si l'original est supprimé). */
    val cvFile: File get() = File(File(context.filesDir, "cv").apply { mkdirs() }, "CV.pdf")

    /** Copie le PDF choisi et renvoie son nom d'origine. */
    fun importCv(uri: Uri): String {
        context.contentResolver.openInputStream(uri)!!.use { input ->
            cvFile.outputStream().use { input.copyTo(it) }
        }
        var name = "CV.pdf"
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0)?.let { name = it }
        }
        return name
    }

    fun deleteCv() {
        cvFile.delete()
    }
}
