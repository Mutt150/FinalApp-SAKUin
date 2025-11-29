package com.litegral.sakuin.ui.auth

/**
 * Example Navigation Integration for ID Verification Screens
 * 
 * This file shows how to integrate the three ID verification screens
 * into your existing navigation setup.
 */

/*
// 1. Define routes (add to your Routes object/sealed class)

object AuthRoutes {
    const val AUTH_LANDING = "auth_landing"
    const val SIGN_UP = "sign_up"
    const val SIGN_IN = "sign_in"
    const val ID_VERIFICATION_INFO = "id_verification_info"
    const val ID_VERIFICATION_CAMERA = "id_verification_camera"
    const val ID_VERIFICATION_SUCCESS = "id_verification_success"
}

// 2. Add to your NavHost (typically in NavGraph.kt or MainActivity.kt)

@Composable
fun AuthNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    NavHost(
        navController = navController,
        startDestination = AuthRoutes.AUTH_LANDING
    ) {
        // Existing routes...
        
        composable(AuthRoutes.SIGN_UP) {
            val uiState by authViewModel.uiState.collectAsState()
            
            SignUpScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is AuthUiEvent.NavigateBack -> {
                            navController.popBackStack()
                        }
                        is AuthUiEvent.NavigateToIdVerification -> {
                            navController.navigate(AuthRoutes.ID_VERIFICATION_INFO)
                        }
                        is AuthUiEvent.NavigateToSignIn -> {
                            navController.navigate(AuthRoutes.SIGN_IN) {
                                popUpTo(AuthRoutes.AUTH_LANDING) { inclusive = false }
                            }
                        }
                        else -> authViewModel.onEvent(event)
                    }
                }
            )
        }
        
        // NEW: ID Verification Info Screen
        composable(AuthRoutes.ID_VERIFICATION_INFO) {
            val uiState by authViewModel.uiState.collectAsState()
            
            IdVerificationInfoScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is AuthUiEvent.NavigateBack -> {
                            navController.popBackStack()
                        }
                        is AuthUiEvent.NavigateToIdCamera -> {
                            navController.navigate(AuthRoutes.ID_VERIFICATION_CAMERA)
                        }
                        else -> authViewModel.onEvent(event)
                    }
                }
            )
        }
        
        // NEW: ID Verification Camera Screen
        composable(AuthRoutes.ID_VERIFICATION_CAMERA) {
            val uiState by authViewModel.uiState.collectAsState()
            
            IdVerificationCameraScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is AuthUiEvent.NavigateBack -> {
                            navController.popBackStack()
                        }
                        is AuthUiEvent.CompleteIdVerification -> {
                            authViewModel.onEvent(event)
                            navController.navigate(AuthRoutes.ID_VERIFICATION_SUCCESS) {
                                popUpTo(AuthRoutes.ID_VERIFICATION_INFO) { inclusive = true }
                            }
                        }
                        is AuthUiEvent.SubmitIdVerification -> {
                            authViewModel.onEvent(event)
                            navController.navigate(AuthRoutes.ID_VERIFICATION_SUCCESS) {
                                popUpTo(AuthRoutes.ID_VERIFICATION_INFO) { inclusive = true }
                            }
                        }
                        else -> authViewModel.onEvent(event)
                    }
                }
            )
        }
        
        // NEW: ID Verification Success Screen
        composable(AuthRoutes.ID_VERIFICATION_SUCCESS) {
            val uiState by authViewModel.uiState.collectAsState()
            
            IdVerificationSuccessScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is AuthUiEvent.NavigateToSignIn -> {
                            navController.navigate(AuthRoutes.SIGN_IN) {
                                popUpTo(AuthRoutes.AUTH_LANDING) { inclusive = false }
                            }
                        }
                        else -> authViewModel.onEvent(event)
                    }
                }
            )
        }
        
        // Other routes...
    }
}

// 3. Example usage in your App composable or MainActivity

@Composable
fun SakuinApp(
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    
    SakuinTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            AuthNavGraph(
                navController = navController,
                authViewModel = authViewModel
            )
        }
    }
}

// 4. If using Hilt/DI, make sure AuthViewModel is properly provided:

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val spenseRepository: SpenseRepository
) : ViewModel() {
    // ... existing code
}

// 5. Example of handling navigation in a Composable screen directly:

@Composable
fun MyAuthScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val uiState by authViewModel.uiState.collectAsState()
    
    // Listen to state changes for navigation
    LaunchedEffect(uiState.isSignUpSuccessful) {
        if (uiState.isSignUpSuccessful) {
            navController.navigate(AuthRoutes.ID_VERIFICATION_INFO)
            authViewModel.resetSignUpState()
        }
    }
    
    // Your screen content...
}

*/
