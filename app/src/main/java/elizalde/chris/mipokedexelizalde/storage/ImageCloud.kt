package elizalde.chris.mypokedex.storage

import android.content.Context
import android.net.Uri
import android.util.Log
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback

class ImageCloud {
    private val CLOUD_NAME = "dktegu0lq"
    private val UPLOAD_PRESET = "pokemon-upload-2"

    fun initCloudinary(context: Context) {
        try {
            val config: MutableMap<String, String> = HashMap()
            config["cloud_name"] = CLOUD_NAME
            MediaManager.init(context, config)
        } catch (e: IllegalStateException) {
            Log.w("Cloudinary", "MediaManager ya estaba inicializado")
        }
    }

    fun uploadImage(
        imageUri: Uri,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ): String {
        val requestId = MediaManager.get().upload(imageUri).unsigned(UPLOAD_PRESET)
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {
                    Log.i("OnStart", "onStart")
                }

                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                    Log.i("onProgress", "Progress: $bytes/$totalBytes")
                }

                override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                    val imageUrl = resultData?.get("url") as? String
                    if (imageUrl != null) {
                        Log.i("onSuccess", imageUrl)
                        onSuccess(imageUrl)
                    } else {
                        onError("No se pudo obtener la URL de la imagen")
                    }
                }

                override fun onError(requestId: String?, error: ErrorInfo?) {
                    val errorMessage = error?.description ?: "Error desconocido"
                    Log.e("onError", errorMessage)
                    onError("No se pudo subir la imagen: $errorMessage")
                }

                override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                    Log.i("PHOTO", "RESCHEDULE")
                }
            }).dispatch()

        return requestId
    }
}