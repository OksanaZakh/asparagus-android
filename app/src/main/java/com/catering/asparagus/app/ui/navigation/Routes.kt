package com.catering.asparagus.app.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object Splash

@Serializable
object Login

@Serializable
object Register

@Serializable
data class Verify(
    val email: String,
    val checkRegistrationStatus: Boolean = false
)

@Serializable
object Forgot

@Serializable
data class ResetPassword(val email: String)

@Serializable
object Home

@Serializable
object Onboarding

@Serializable
object AddChild

@Serializable
data class EditChild(val childId: Int)

@Serializable
object Invoices

@Serializable
object TransactionHistory

@Serializable
object ServiceActs

@Serializable
object MenuDocuments

@Serializable
object Messages

@Serializable
object ContactUs

@Serializable
object ChangePassword
