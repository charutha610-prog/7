# VCam 1.1 - Camera Intent Handler
Upload all files and folders to the root of your GitHub repository, including `.github`. Commit to `main`, then Actions -> Build VCam APK -> Run workflow. Download artifact `VCam-intent-apk`.

This build registers VCam for Android's standard IMAGE_CAPTURE and VIDEO_CAPTURE intents. Apps that explicitly launch these standard intents may offer VCam as a handler. Apps with embedded camera previews or direct Camera1/Camera2 access are not intercepted. This is not a system-wide virtual camera and does not guarantee compatibility with WhatsApp, Chrome, or every app.
