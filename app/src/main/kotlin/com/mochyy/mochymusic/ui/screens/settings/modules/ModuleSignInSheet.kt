// a module's sign-in in a sheet over its page: the library import's own browser bar, web view and apple scripts,
// or for a module that only takes a login and password (VK), Mochy's own form with the codes and checks it asks for

package com.mochyy.mochymusic.ui.screens.settings.modules

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.importer.account.AccountService
import com.mochyy.mochymusic.module.AccountState
import com.mochyy.mochymusic.module.MochyModule
import com.mochyy.mochymusic.module.PasswordAttempt
import com.mochyy.mochymusic.module.PasswordSignInModule
import com.mochyy.mochymusic.module.PasswordStep
import com.mochyy.mochymusic.module.SignInSpec
import com.mochyy.mochymusic.module.ServiceIds
import com.mochyy.mochymusic.module.vkmusic.VkMusicModule
import com.mochyy.mochymusic.modules.security.ModuleUrlGuard
import com.mochyy.mochymusic.ui.component.PopupSheetHandle
import com.mochyy.mochymusic.ui.component.PopupSheetState
import com.mochyy.mochymusic.ui.component.SheetLabel
import com.mochyy.mochymusic.ui.component.SheetPillButton
import com.mochyy.mochymusic.ui.component.SheetTextField
import com.mochyy.mochymusic.ui.screens.search.SearchColors
import com.mochyy.mochymusic.ui.screens.settings.importsync.CaptureWebContent
import com.mochyy.mochymusic.ui.screens.settings.importsync.onSignInTick
import com.mochyy.mochymusic.ui.screens.setup.onboarding.BrowserSheetBar
import com.mochyy.mochymusic.ui.screens.setup.onboarding.ProviderSquircle
import com.mochyy.mochymusic.viewmodels.ModulesViewModel
import org.json.JSONArray

// the import browser's own grey, so both sign-ins look the same
private val BrowserSurface = Color(0xFF1C1C1C)

// domains belonging to mochy's own logins that a third-party module can't hijack via shared webview cookies
private val ProtectedSignInHosts = setOf(
    "google.com", "youtube.com", "googleapis.com", "discord.com", "discordapp.com",
    "spotify.com", "dropbox.com", "onedrive.live.com", "live.com", "microsoftonline.com",
    "last.fm", "libre.fm", "mochy-module-feed.mochyy.workers.dev",
)

private fun isAllowedSignInUrl(url: String, builtIn: Boolean): Boolean {
    if (!url.startsWith("https://", ignoreCase = true)) return false
    if (!ModuleUrlGuard.isSafeRemoteUrl(url)) return false
    if (builtIn) return true
    val host = runCatching { java.net.URI(url).host?.lowercase()?.trimEnd('.') }.getOrNull() ?: return false
    return ProtectedSignInHosts.none { blocked -> host == blocked || host.endsWith(".$blocked") }
}

/** opens the module's sign-in; [onDone] hears how it went once the account is in, the sheet closes itself */
fun PopupSheetState.showModuleSignInSheet(module: MochyModule, viewModel: ModulesViewModel, onDone: (AccountState) -> Unit) {
    val spec = module.signIn ?: return
    val builtIn = module.info.id == ServiceIds.APPLE_MUSIC || module.info.id == ServiceIds.SPOTIFY
    if (!isAllowedSignInUrl(spec.startUrl, builtIn) || spec.sessionOrigins.any { !isAllowedSignInUrl(it, builtIn) }) {
        onDone(AccountState.Expired("lol nice try"))
        return
    }
    var sheet: PopupSheetHandle? = null
    if (module is PasswordSignInModule) {
        sheet = showWithHandle(fullBleed = true, surface = BrowserSurface) {
            ModulePasswordSignInContent(
                module = module,
                spec = spec,
                builtIn = builtIn,
                viewModel = viewModel,
                onDone = { state ->
                    sheet?.dismiss()
                    onDone(state)
                },
                onClose = { sheet?.dismiss() },
            )
        }
        return
    }
    sheet = showWithHandle(fullBleed = true, surface = BrowserSurface) {
        ModuleSignInContent(
            module = module,
            spec = spec,
            viewModel = viewModel,
            onDone = { state ->
                sheet?.dismiss()
                onDone(state)
            },
            onClose = { sheet?.dismiss() },
        )
    }
}

@Composable
private fun ModuleSignInContent(
    module: MochyModule,
    spec: SignInSpec,
    viewModel: ModulesViewModel,
    onDone: (AccountState) -> Unit,
    onClose: () -> Unit,
) {
    val id = module.info.id
    // apple music is the import's apple music: same page, same scripts pressing sign in and reading musickit's tokens
    val importService = when (id) {
        ServiceIds.APPLE_MUSIC -> AccountService.APPLE_MUSIC
        ServiceIds.SPOTIFY -> AccountService.SPOTIFY
        else -> null
    }
    // tall enough for apple's whole sign-in, short enough to stay a sheet
    val pageHeight = (LocalConfiguration.current.screenHeightDp * 0.78f).dp
    var url by remember { mutableStateOf(spec.startUrl) }

    DisposableEffect(Unit) {
        viewModel.resetSignIn()
        onDispose { }
    }

    Column(Modifier.fillMaxWidth()) {
        BrowserSheetBar(
            icon = {
                if (importService != null) ProviderSquircle(importService, size = 38.dp) else ModuleLogo(id, module.info.name, size = 38)
            },
            title = stringResource(R.string.module_sign_in_to, module.info.name),
            url = url,
            onClose = onClose,
        )
        Spacer(Modifier.height(12.dp))
        CaptureWebContent(
            startUrl = spec.startUrl,
            playerOrigins = spec.sessionOrigins,
            desktopSite = spec.desktopSite,
            onHeader = { name, value, at -> viewModel.onSignInHeader(id, name, value, at, onDone) },
            onTick = { view ->
                importService?.onSignInTick(
                    view,
                    onApplePageProbe = { viewModel.onApplePageProbe(id, it, onDone) },
                    onCookies = { viewModel.onAppleCookies(id, it, onDone) },
                )
            },
            onExit = onClose,
            onUrlChange = { changed ->
                // VK hands its token back in the page address (#access_token=…), which no request carries:
                // the VK module reads it from there, and the bar never shows it
                if (id == VkMusicModule.Id) {
                    viewModel.onSignInHeader(id, VkMusicModule.SignInPageHeader, changed, changed, onDone)
                    url = changed.substringBefore('#')
                } else {
                    url = changed
                }
            },
            modifier = Modifier.fillMaxWidth().height(pageHeight),
        )
    }
}

// listens on a robot check's page for the json answer holding the token it hands out once solved; asked again
// every couple of seconds, it gives back what it caught so far ('' till then). Put in before the page's own
// scripts where the web view can, and again after each load where it can't
private fun checkHookJs(field: String): String = """
(function(f){
  if(!window.__mochyCheckHooked){
    window.__mochyCheckHooked=true;
    var grab=function(d){try{var r=d&&(d.response||d);if(r&&typeof r[f]==='string'&&r[f])window.__mochyCheckToken=r[f];}catch(e){}};
    var of=window.fetch;
    if(of){window.fetch=function(){return of.apply(this,arguments).then(function(res){try{res.clone().json().then(grab).catch(function(){});}catch(e){}return res;});};}
    var os=XMLHttpRequest.prototype.send;
    XMLHttpRequest.prototype.send=function(){this.addEventListener('load',function(){try{grab(JSON.parse(this.responseText));}catch(e){}});return os.apply(this,arguments);};
  }
  return window.__mochyCheckToken||'';
})(${JSONArray(listOf(field)).toString().removeSurrounding("[", "]")})
"""

private fun originOf(url: String): String? = runCatching {
    val uri = java.net.URI(url)
    "${uri.scheme}://${uri.host}".takeIf { uri.scheme != null && uri.host != null }
}.getOrNull()

/** a login form of Mochy's own for a module that only takes a login and password; the password lives only in this form */
@Composable
private fun ModulePasswordSignInContent(
    module: PasswordSignInModule,
    spec: SignInSpec,
    builtIn: Boolean,
    viewModel: ModulesViewModel,
    onDone: (AccountState) -> Unit,
    onClose: () -> Unit,
) {
    val id = module.info.id
    val form = module.passwordSignIn
    val keyboard = LocalSoftwareKeyboardController.current
    val pageHeight = (LocalConfiguration.current.screenHeightDp * 0.7f).dp
    var login by rememberSaveable { mutableStateOf("") }
    // plain remember on purpose, a saveable password would be written into the saved screen state
    var password by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var codeAsked by remember { mutableStateOf(false) }
    var captchaKey by remember { mutableStateOf("") }
    var step by remember { mutableStateOf<PasswordStep?>(null) }
    var busy by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        viewModel.resetSignIn()
        onDispose { }
    }

    fun send(checkToken: String? = null) {
        val asked = step
        busy = true
        problem = null
        keyboard?.hide()
        val attempt = PasswordAttempt(
            login = login,
            password = password,
            code = code.takeIf { codeAsked && it.isNotBlank() },
            checkToken = checkToken,
            captchaSid = (asked as? PasswordStep.NeedCaptcha)?.sid,
            captchaKey = captchaKey.takeIf { asked is PasswordStep.NeedCaptcha },
        )
        viewModel.passwordSignIn(
            id,
            attempt,
            onStep = { next ->
                busy = false
                captchaKey = ""
                when (next) {
                    is PasswordStep.Failed -> {
                        problem = next.message
                        step = null
                        codeAsked = false
                        code = ""
                    }
                    is PasswordStep.NeedCheckPage, is PasswordStep.NeedPage -> {
                        val url = (next as? PasswordStep.NeedCheckPage)?.url ?: (next as PasswordStep.NeedPage).url
                        if (isAllowedSignInUrl(url, builtIn)) step = next else problem = "lol nice try"
                    }
                    is PasswordStep.NeedCode -> {
                        if (codeAsked) code = ""
                        codeAsked = true
                        step = next
                    }
                    else -> step = next
                }
            },
            onDone = onDone,
        )
    }

    val current = step
    val canSubmit = !busy && login.isNotBlank() && password.isNotEmpty() &&
        (current !is PasswordStep.NeedCode || code.isNotBlank()) &&
        (current !is PasswordStep.NeedCaptcha || captchaKey.isNotBlank())

    Column(Modifier.fillMaxWidth()) {
        BrowserSheetBar(
            icon = { ModuleLogo(id, module.info.name, size = 38) },
            title = stringResource(R.string.module_sign_in_to, module.info.name),
            url = originOf(spec.startUrl)?.substringAfter("://") ?: module.info.name,
            onClose = onClose,
        )
        Spacer(Modifier.height(12.dp))
        when (current) {
            is PasswordStep.NeedCheckPage -> {
                Text(
                    stringResource(R.string.module_password_check, module.info.name),
                    color = SearchColors.Secondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 6.dp),
                )
                val hook = remember(current) { checkHookJs(current.tokenField) }
                var caught by remember(current) { mutableStateOf(false) }
                CaptureWebContent(
                    startUrl = current.url,
                    playerOrigins = emptySet(),
                    desktopSite = false,
                    onHeader = { _, _, _ -> },
                    onTick = { view ->
                        view.evaluateJavascript(hook) { raw ->
                            val token = runCatching { JSONArray("[$raw]").optString(0) }.getOrNull().orEmpty()
                            if (token.isNotEmpty() && !caught) {
                                caught = true
                                step = null
                                send(checkToken = token)
                            }
                        }
                    },
                    onExit = { step = null },
                    pageScript = hook,
                    pageScriptOrigins = setOfNotNull(originOf(current.url)),
                    modifier = Modifier.fillMaxWidth().height(pageHeight),
                )
            }
            is PasswordStep.NeedPage -> {
                // the service finishes on its own page and hands the token back in an address, the way its web sign-in does
                CaptureWebContent(
                    startUrl = current.url,
                    playerOrigins = spec.sessionOrigins,
                    desktopSite = spec.desktopSite,
                    onHeader = { name, value, at -> viewModel.onSignInHeader(id, name, value, at, onDone) },
                    onTick = { },
                    onExit = { step = null },
                    onUrlChange = { changed -> viewModel.onSignInHeader(id, VkMusicModule.SignInPageHeader, changed, changed, onDone) },
                    modifier = Modifier.fillMaxWidth().height(pageHeight),
                )
            }
            else -> Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 24.dp),
            ) {
                Text(form.about, color = SearchColors.Secondary, fontSize = 14.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(20.dp))

                SheetLabel(stringResource(R.string.module_password_login))
                Spacer(Modifier.height(8.dp))
                SheetTextField(
                    value = login,
                    onValueChange = {
                        login = it
                        problem = null
                    },
                    placeholder = form.loginHint,
                    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    modifier = Modifier.semantics { contentType = ContentType.Username },
                )
                Spacer(Modifier.height(16.dp))

                SheetLabel(stringResource(R.string.password))
                Spacer(Modifier.height(8.dp))
                SheetTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        problem = null
                    },
                    placeholder = stringResource(R.string.password),
                    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (canSubmit) send() }),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.semantics { contentType = ContentType.Password },
                )

                if (codeAsked) {
                    Spacer(Modifier.height(16.dp))
                    SheetLabel(stringResource(R.string.module_password_code))
                    (current as? PasswordStep.NeedCode)?.let {
                        Text(it.message, color = SearchColors.Secondary, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    SheetTextField(
                        value = code,
                        onValueChange = { code = it.trim() },
                        placeholder = stringResource(R.string.module_password_code_hint),
                        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (canSubmit) send() }),
                    )
                }

                if (current is PasswordStep.NeedCaptcha) {
                    Spacer(Modifier.height(16.dp))
                    SheetLabel(stringResource(R.string.module_password_captcha))
                    Spacer(Modifier.height(8.dp))
                    AsyncImage(model = current.imageUrl, contentDescription = null, modifier = Modifier.height(64.dp))
                    Spacer(Modifier.height(8.dp))
                    SheetTextField(
                        value = captchaKey,
                        onValueChange = { captchaKey = it },
                        placeholder = stringResource(R.string.module_password_captcha),
                        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (canSubmit) send() }),
                    )
                }

                problem?.let {
                    Text(it, color = ProblemColor, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 12.dp, start = 4.dp))
                }
                Spacer(Modifier.height(22.dp))
                SheetPillButton(
                    text = stringResource(
                        when {
                            busy -> R.string.scrobble_signing_in
                            current == null -> R.string.scrobble_sign_in_button
                            else -> R.string.module_password_continue
                        },
                    ),
                    onClick = { send() },
                    enabled = canSubmit,
                )
            }
        }
    }
}
