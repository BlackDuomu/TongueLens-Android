// filepath: e:\AndroidStudioProjects\tonguediagnosisfrontend\app\src\main\java\com\example\tonguediagnosisfrontend\net\LocalImageStore.kt
package com.example.tonguediagnosisfrontend.net

import android.content.Context

/**
 * Simple key-value storage to map backend tongue image IDs to local file paths.
 * This lets History display photos from local storage while other metadata
 * remains on the backend.
 */
class LocalImageStore(context: Context) {
    private val sp = context.getSharedPreferences("image_local_store", Context.MODE_PRIVATE)

    fun savePath(imageId: Long, absolutePath: String) {
        sp.edit().putString(imageId.toString(), absolutePath).apply()
    }

    fun getPath(imageId: Long): String? = sp.getString(imageId.toString(), null)

    fun remove(imageId: Long) {
        sp.edit().remove(imageId.toString()).apply()
    }
}

