package com.litegral.sakuin.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.litegral.sakuin.presentation.onboarding.OnboardingViewModel
import com.litegral.sakuin.presentation.onboarding.OnboardingUiEvent
import com.litegral.sakuin.presentation.auth.AuthViewModel
import com.litegral.sakuin.presentation.auth.AuthUiEvent
import com.litegral.sakuin.presentation.pin.PinCreationViewModel
import com.litegral.sakuin.presentation.pin.PinUiEvent
import com.litegral.sakuin.ui.onboarding.OnboardingScreen
import com.litegral.sakuin.ui.auth.AuthLandingScreen
import com.litegral.sakuin.ui.auth.SignUpScreen
import com.litegral.sakuin.ui.auth.SignInScreen
import com.litegral.sakuin.ui.auth.IdVerificationInfoScreen
import com.litegral.sakuin.ui.auth.IdVerificationCameraScreen
import com.litegral.sakuin.ui.auth.IdVerificationSuccessScreen
import com.litegral.sakuin.ui.pin.PinCreationScreen
import com.litegral.sakuin.ui.pin.PinConfirmationScreen
import com.litegral.sakuin.ui.main.MainScreen
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import com.litegral.sakuin.ui.theme.SakuinWhite
import com.litegral.sakuin.ui.theme.SakuinBlue

@Composable
fun SakuinNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "auth_check"
    ) {
        // Initial authentication check screen
        composable("auth_check") {
            val viewModel: AuthViewModel = viewModel(factory = ViewModelFactory.createAuthViewModel())
            
            LaunchedEffect(Unit) {
                // Check if user is signed in and email is verified
                if (viewModel.isUserAuthenticated()) {
                    // User is authenticated, now check if they have a PIN set up
                    if (viewModel.hasUserPin()) {
                        // User has PIN, go to main app
                        navController.navigate("main") {
                            popUpTo("auth_check") { inclusive = true }
                        }
                    } else {
                        // User doesn't have PIN, go to PIN creation
                        navController.navigate("pin_creation") {
                            popUpTo("auth_check") { inclusive = true }
                        }
                    }
                } else {
                    // User not authenticated, go to onboarding
                    navController.navigate("onboarding") {
                        popUpTo("auth_check") { inclusive = true }
                    }
                }
            }
            
            // Show loading screen while checking auth
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SakuinWhite),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = SakuinBlue,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
        composable("onboarding") {
            val viewModel: OnboardingViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()
            
            // Handle navigation to auth landing page
            LaunchedEffect(Unit) {
                // Listen for navigation events
            }
            
            OnboardingScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is OnboardingUiEvent.NavigateToAuth -> {
                            navController.navigate("auth_landing") {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        }
                        else -> viewModel.onEvent(event)
                    }
                }
            )
        }
        
        composable("auth_landing") {
            val viewModel: AuthViewModel = viewModel(factory = ViewModelFactory.createAuthViewModel())
            val uiState by viewModel.uiState.collectAsState()
            
            AuthLandingScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is AuthUiEvent.NavigateToSignUp -> {
                            navController.navigate("sign_up")
                        }
                        is AuthUiEvent.NavigateToSignIn -> {
                            navController.navigate("sign_in")
                        }
                        else -> viewModel.onEvent(event)
                    }
                }
            )
        }
        
        composable("sign_up") {
            val viewModel: AuthViewModel = viewModel(factory = ViewModelFactory.createAuthViewModel())
            val uiState by viewModel.uiState.collectAsState()
            
            SignUpScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is AuthUiEvent.NavigateBack -> {
                            navController.popBackStack()
                        }
                        is AuthUiEvent.NavigateToIdVerification -> {
                            navController.navigate("id_verification_info")
                        }
                        is AuthUiEvent.NavigateToSignIn -> {
                            navController.navigate("sign_in") {
                                popUpTo("auth_landing") { inclusive = false }
                            }
                            viewModel.resetSignUpState()
                        }
                        else -> viewModel.onEvent(event)
                    }
                }
            )
        }
        
        composable("sign_in") {
            val viewModel: AuthViewModel = viewModel(factory = ViewModelFactory.createAuthViewModel())
            val uiState by viewModel.uiState.collectAsState()
            
            // Navigate based on PIN status when sign in is successful (email verified)
            LaunchedEffect(uiState.isSignInSuccessful) {
                if (uiState.isSignInSuccessful) {
                    // Check if user has a PIN set up
                    if (viewModel.hasUserPin()) {
                        // User has PIN, go to main app
                        navController.navigate("main") {
                            popUpTo("sign_in") { inclusive = true }
                        }
                    } else {
                        // User doesn't have PIN, go to PIN creation
                        navController.navigate("pin_creation") {
                            popUpTo("sign_in") { inclusive = true }
                        }
                    }
                }
            }
            
            SignInScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is AuthUiEvent.NavigateBack -> {
                            navController.popBackStack()
                        }
                        is AuthUiEvent.NavigateToSignUp -> {
                            navController.navigate("sign_up") {
                                popUpTo("auth_landing") { inclusive = false }
                            }
                        }
                        else -> viewModel.onEvent(event)
                    }
                }
            )
        }
        
        composable("id_verification_info") {
            val viewModel: AuthViewModel = viewModel(factory = ViewModelFactory.createAuthViewModel())
            val uiState by viewModel.uiState.collectAsState()
            
            IdVerificationInfoScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is AuthUiEvent.NavigateBack -> {
                            navController.popBackStack()
                        }
                        is AuthUiEvent.NavigateToIdCamera -> {
                            navController.navigate("id_verification_camera")
                        }
                        else -> viewModel.onEvent(event)
                    }
                }
            )
        }
        
        composable("id_verification_camera") {
            val viewModel: AuthViewModel = viewModel(factory = ViewModelFactory.createAuthViewModel())
            val uiState by viewModel.uiState.collectAsState()
            
            IdVerificationCameraScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is AuthUiEvent.NavigateBack -> {
                            navController.popBackStack()
                        }
                        is AuthUiEvent.CompleteIdVerification -> {
                            viewModel.onEvent(event)
                            navController.navigate("id_verification_success") {
                                popUpTo("id_verification_info") { inclusive = true }
                            }
                        }
                        is AuthUiEvent.SubmitIdVerification -> {
                            viewModel.onEvent(event)
                            navController.navigate("id_verification_success") {
                                popUpTo("id_verification_info") { inclusive = true }
                            }
                        }
                        else -> viewModel.onEvent(event)
                    }
                }
            )
        }
        
        composable("id_verification_success") {
            val viewModel: AuthViewModel = viewModel(factory = ViewModelFactory.createAuthViewModel())
            val uiState by viewModel.uiState.collectAsState()
            
            IdVerificationSuccessScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is AuthUiEvent.NavigateToSignIn -> {
                            navController.navigate("sign_in") {
                                popUpTo("auth_landing") { inclusive = false }
                            }
                            viewModel.resetSignUpState()
                        }
                        else -> viewModel.onEvent(event)
                    }
                }
            )
        }
        
        composable("pin_creation") {
            val authViewModel: AuthViewModel = viewModel(factory = ViewModelFactory.createAuthViewModel())
            val pinViewModel: PinCreationViewModel = viewModel(factory = ViewModelFactory.createPinCreationViewModel())
            val uiState by pinViewModel.uiState.collectAsState()
            
            // Set user data when entering PIN creation
            LaunchedEffect(Unit) {
                authViewModel.getPendingUserData()?.let { userData ->
                    pinViewModel.setUserData(userData)
                }
            }
            
            // Navigate to main app when PIN creation is complete
            LaunchedEffect(uiState.isLoading) {
                if (!uiState.isLoading && 
                    uiState.error == null && 
                    pinViewModel.isPinCreationComplete()) {
                    authViewModel.clearPendingUserData()
                    navController.navigate("main") {
                        popUpTo("pin_creation") { inclusive = true }
                    }
                }
            }
            
            if (uiState.isCreationStep) {
                PinCreationScreen(
                    uiState = uiState,
                    onEvent = { event ->
                        when (event) {
                            is PinUiEvent.NavigateBack -> {
                                navController.popBackStack()
                            }
                            else -> pinViewModel.onEvent(event)
                        }
                    }
                )
            } else {
                PinConfirmationScreen(
                    uiState = uiState,
                    onEvent = { event ->
                        when (event) {
                            is PinUiEvent.NavigateBack -> {
                                pinViewModel.onEvent(event)
                            }
                            else -> pinViewModel.onEvent(event)
                        }
                    }
                )
            }
        }
        
        composable("main") {
            MainScreen(
                onLogout = {
                    navController.navigate("auth_check") {
                        popUpTo("main") { inclusive = true }
                    }
                }
            )
        }
    }
}

