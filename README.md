# Generator Sensitivitas FF PRO

An offline Android sensitivity calculator built with Kotlin, Jetpack Compose, and Material 3. It suggests six Free Fire sensitivity values based on screen size, play style, and the slider range selected by the user. Users can fine-tune the values, copy them, or save named profiles on their device. Settings are applied manually in the game.

| | |
|---|---|
| Android package | com.deploydulupulangnanti.sensiffpro |
| Android support | Android 7.0+ (API 24), targeting Android 16 (API 36) |
| Developer | PT Deploy Dulu Pulang Nanti |
| Support | seandyadryan2@gmail.com |

## Build and verify

Open the repository in Android Studio with JDK 17 or later and Android SDK 36 installed. To build and check from the command line, run the following from the repository root. On Windows, replace ./gradlew with .\gradlew.bat.

    ./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug

The **Android verification** workflow runs these checks and builds an unsigned AAB on GitHub’s Ubuntu runner. It runs only from **Actions → Android verification → Run workflow**.

### Sign a local release on Windows

Supply the upload key through environment variables. The following example uses the workstation's keystore and prompts for its password.

    $env:SENSI_UPLOAD_STORE = 'D:/KEYSTORE/sensiffpro.jks'
    $env:SENSI_UPLOAD_KEY_ALIAS = 'sensiffpro'
    $password = Read-Host 'Keystore password' -AsSecureString
    $env:SENSI_UPLOAD_STORE_PASSWORD = [System.Net.NetworkCredential]::new('', $password).Password
    $env:SENSI_UPLOAD_KEY_PASSWORD = $env:SENSI_UPLOAD_STORE_PASSWORD
    try {
        .\gradlew.bat :app:bundleRelease
    } finally {
        Remove-Item Env:SENSI_UPLOAD_STORE,Env:SENSI_UPLOAD_KEY_ALIAS,Env:SENSI_UPLOAD_STORE_PASSWORD,Env:SENSI_UPLOAD_KEY_PASSWORD
        $password.Dispose()
    }

The release bundle is written to app/build/outputs/bundle/release/app-release.aab. Keep the upload keystore and credentials outside version control. Google Play App Signing uses this certificate to verify uploads.

## Google Play

The [English listing and assets](play-store/en-US) include the descriptions, store icon, feature graphic, phone, foldable, desktop and tablet images, and the MP4 preview. Set the app's price and distribution in Play Console.

The [privacy policy](docs/index.html) is served by GitHub Pages at the [public policy URL](https://seandyadryan.github.io/Generator-Sensitivitas-FF-PRO/). The app links to it from Guide. The profile storage, calculator, and tuning guide work offline. Use the current app binary and policy to complete the Play Console Data safety form.

The Android app is independent of Garena. The app and promotional assets use original graphics without Free Fire branding or game footage.
