package com.example.laporkampus.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readBytes
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVAuthorizationStatusRestricted
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private class DelegatPemilihFoto(
    private val onSelesai: (ByteArray?) -> Unit,
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>,
    ) {
        val gambar = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        val bytes = gambar?.let { UIImageJPEGRepresentation(it, 0.85) }?.keByteArray()
        picker.dismissViewControllerAnimated(true) {
            onSelesai(bytes)
        }
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true) {
            onSelesai(null)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.keByteArray(): ByteArray? {
    val panjang = length.toInt()
    if (panjang <= 0) return null
    val pointer = bytes ?: return null
    return pointer.readBytes(panjang)
}

private fun cariViewControllerAktif(): UIViewController? {
    val window = UIApplication.sharedApplication.connectedScenes
        .filterIsInstance<UIWindowScene>()
        .flatMap { it.windows.filterIsInstance<UIWindow>() }
        .firstOrNull { it.isKeyWindow() }
        ?: UIApplication.sharedApplication.keyWindow
    var aktif = window?.rootViewController
    while (aktif?.presentedViewController != null) {
        aktif = aktif.presentedViewController
    }
    return aktif
}

@Composable
actual fun rememberAmbilFoto(
    onHasil: (ByteArray?) -> Unit,
    onIzinDitolak: () -> Unit,
): () -> Unit {
    val onHasilTerkini by rememberUpdatedState(onHasil)
    val onIzinDitolakTerkini by rememberUpdatedState(onIzinDitolak)
    val pemegangDelegat = remember { arrayOfNulls<DelegatPemilihFoto>(1) }

    val bukaPicker = remember {
        { sourceType: UIImagePickerControllerSourceType ->
            val presenter = cariViewControllerAktif()
            if (presenter == null) {
                onHasilTerkini(null)
            } else {
                val delegat = DelegatPemilihFoto { bytes ->
                    pemegangDelegat[0] = null
                    onHasilTerkini(bytes)
                }
                pemegangDelegat[0] = delegat
                val picker = UIImagePickerController().apply {
                    this.sourceType = sourceType
                    delegate = delegat
                }
                presenter.presentViewController(picker, animated = true, completion = null)
            }
        }
    }

    return remember {
        {
            val kameraTersedia = UIImagePickerController.isSourceTypeAvailable(
                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera,
            )
            if (kameraTersedia) {
                when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
                    AVAuthorizationStatusAuthorized -> {
                        bukaPicker(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)
                    }

                    AVAuthorizationStatusNotDetermined -> {
                        AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { diizinkan ->
                            dispatch_async(dispatch_get_main_queue()) {
                                if (diizinkan) {
                                    bukaPicker(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)
                                } else {
                                    onIzinDitolakTerkini()
                                }
                            }
                        }
                    }

                    AVAuthorizationStatusDenied,
                    AVAuthorizationStatusRestricted,
                    -> onIzinDitolakTerkini()

                    else -> onIzinDitolakTerkini()
                }
            } else if (
                UIImagePickerController.isSourceTypeAvailable(
                    UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary,
                )
            ) {
                // Simulator tanpa perangkat keras kamera memakai galeri foto agar alur tetap bisa dicoba.
                bukaPicker(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary)
            } else {
                onHasilTerkini(null)
            }
        }
    }
}

@Composable
actual fun rememberBukaPengaturan(): (() -> Unit)? = remember {
    {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
        if (url != null) {
            UIApplication.sharedApplication.openURL(
                url = url,
                options = emptyMap<Any?, Any?>(),
                completionHandler = null,
            )
        }
    }
}
