package com.mochyy.mochymusic.module

/**
 * a module whose service only lets an app in by its login and password, typed into Mochy's own form
 * instead of a web page (VK's own apps sign in this way). The password goes to the service in
 * [signInWithPassword] and nowhere else: Mochy never stores it, the module keeps only what the service
 * hands back. Codes and robot checks the service asks for on the way are answered step by step.
 */
interface PasswordSignInModule : MochyModule {
    val passwordSignIn: PasswordSignInSpec

    /** one try; the form calls it again with what the last [PasswordStep] asked for, with the same login and password */
    suspend fun signInWithPassword(attempt: PasswordAttempt): PasswordStep
}

data class PasswordSignInSpec(
    /** a line under the title: what the form is and where the password goes */
    val about: String,
    /** what the login field takes, such as "Phone or email" */
    val loginHint: String,
)

data class PasswordAttempt(
    val login: String,
    val password: String,
    /** the code the last [PasswordStep.NeedCode] asked for */
    val code: String? = null,
    /** what the page of the last [PasswordStep.NeedCheckPage] handed back once solved */
    val checkToken: String? = null,
    /** the last [PasswordStep.NeedCaptcha] picture's sid, and the letters read off it */
    val captchaSid: String? = null,
    val captchaKey: String? = null,
)

sealed interface PasswordStep {
    /** in: the module keeps what the service handed back, Mochy checks the account next */
    data object Done : PasswordStep

    /** a code from an SMS, a call or an authenticator app; [message] says which */
    data class NeedCode(val message: String) : PasswordStep

    /** letters to read off a picture */
    data class NeedCaptcha(val imageUrl: String, val sid: String) : PasswordStep

    /**
     * a robot check on the service's own page at [url]: once it's solved the page fetches json holding
     * [tokenField], and that token goes into the next try as [PasswordAttempt.checkToken]
     */
    data class NeedCheckPage(val url: String, val tokenField: String) : PasswordStep

    /** the service wants the rest on its own page at [url], which ends the sign-in itself the way a web sign-in does */
    data class NeedPage(val url: String) : PasswordStep

    data class Failed(val message: String) : PasswordStep
}
