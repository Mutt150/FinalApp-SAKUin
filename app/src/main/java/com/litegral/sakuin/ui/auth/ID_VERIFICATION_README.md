# ID Card Verification Screens

## Overview
Three new screens have been added for ID card (KTP) verification flow after user sign-up:

1. **IdVerificationInfoScreen.kt** - Introduction screen explaining the verification process
2. **IdVerificationCameraScreen.kt** - Camera interface for capturing selfie with ID card
3. **IdVerificationSuccessScreen.kt** - Success confirmation screen

## Integration Guide

### 1. Add Navigation Routes
Add these routes to your navigation graph (typically in your `NavGraph.kt` or similar file):

```kotlin
// In your sealed class or object for routes
object Routes {
    const val ID_VERIFICATION_INFO = "id_verification_info"
    const val ID_VERIFICATION_CAMERA = "id_verification_camera"
    const val ID_VERIFICATION_SUCCESS = "id_verification_success"
}
```

### 2. Add Composables to Navigation Graph
Add these composables to your `NavHost`:

```kotlin
composable(Routes.ID_VERIFICATION_INFO) {
    IdVerificationInfoScreen(
        uiState = authViewModel.uiState.collectAsState().value,
        onEvent = { event ->
            when (event) {
                is AuthUiEvent.NavigateBack -> navController.popBackStack()
                is AuthUiEvent.NavigateToIdCamera -> 
                    navController.navigate(Routes.ID_VERIFICATION_CAMERA)
                else -> authViewModel.onEvent(event)
            }
        }
    )
}

composable(Routes.ID_VERIFICATION_CAMERA) {
    IdVerificationCameraScreen(
        uiState = authViewModel.uiState.collectAsState().value,
        onEvent = { event ->
            when (event) {
                is AuthUiEvent.NavigateBack -> navController.popBackStack()
                is AuthUiEvent.CompleteIdVerification -> {
                    authViewModel.onEvent(event)
                    navController.navigate(Routes.ID_VERIFICATION_SUCCESS) {
                        popUpTo(Routes.ID_VERIFICATION_INFO) { inclusive = true }
                    }
                }
                else -> authViewModel.onEvent(event)
            }
        }
    )
}

composable(Routes.ID_VERIFICATION_SUCCESS) {
    IdVerificationSuccessScreen(
        uiState = authViewModel.uiState.collectAsState().value,
        onEvent = { event ->
            when (event) {
                is AuthUiEvent.NavigateToSignIn -> {
                    navController.navigate(Routes.SIGN_IN) {
                        popUpTo(Routes.AUTH_LANDING) { inclusive = false }
                    }
                }
                else -> authViewModel.onEvent(event)
            }
        }
    )
}
```

### 3. Update SignUp Navigation
The `SignUpScreen` has been modified to navigate to ID verification after successful sign-up. Update your SignUp composable navigation:

```kotlin
composable(Routes.SIGN_UP) {
    SignUpScreen(
        uiState = authViewModel.uiState.collectAsState().value,
        onEvent = { event ->
            when (event) {
                is AuthUiEvent.NavigateBack -> navController.popBackStack()
                is AuthUiEvent.NavigateToIdVerification -> {
                    navController.navigate(Routes.ID_VERIFICATION_INFO)
                }
                is AuthUiEvent.NavigateToSignIn -> 
                    navController.navigate(Routes.SIGN_IN)
                else -> authViewModel.onEvent(event)
            }
        }
    )
}
```

## State Management

### AuthUiState
New fields added:
- `idVerificationCompleted: Boolean` - Tracks if ID verification is complete
- `idImageUri: String?` - Stores the captured image URI
- `isProcessingIdVerification: Boolean` - Loading state during verification

### AuthUiEvent
New events added:
- `NavigateToIdVerification` - Navigate to ID verification info screen
- `NavigateToIdCamera` - Navigate to camera screen
- `SubmitIdVerification(imageUri: String)` - Submit captured image
- `CompleteIdVerification` - Mark verification as complete

## Camera Permission

The app requires camera permission for ID verification. Make sure you have the following in your `AndroidManifest.xml`:

```xml
<uses-feature
    android:name="android.hardware.camera"
    android:required="false" />
<uses-permission android:name="android.permission.CAMERA" />
```

## Future Enhancements

1. **Actual Camera Integration**: Currently uses a simulated capture. Integrate with CameraX library for real camera functionality:
   ```kotlin
   // Add to libs.versions.toml
   [versions]
   camerax = "1.3.0"
   
   [libraries]
   androidx-camera-core = { group = "androidx.camera", name = "camera-core", version.ref = "camerax" }
   androidx-camera-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "camerax" }
   androidx-camera-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "camerax" }
   androidx-camera-view = { group = "androidx.camera", name = "camera-view", version.ref = "camerax" }
   ```

2. **Image Upload**: Implement Firebase Storage upload in `handleIdVerificationSubmit()` method in AuthViewModel

3. **OCR/ML Verification**: Integrate ML Kit or similar for actual ID card verification

4. **Image Quality Check**: Add checks for image clarity, lighting, and proper framing

5. **Retry Mechanism**: Allow users to retake photos if verification fails

## Design Notes

The screens follow the app's design system:
- **Colors**: SakuinBlue, SakuinWhite, SakuinGreen, SakuinDarkText, SakuinLightGray
- **Typography**: SF Pro Display (bold) and SF Pro Rounded (regular)
- **Border Radius**: 8-12dp for consistency
- **Spacing**: 16dp, 22dp, 32dp following the grid system

The designs are based on Figma specifications and adapted to match the existing app theme.
