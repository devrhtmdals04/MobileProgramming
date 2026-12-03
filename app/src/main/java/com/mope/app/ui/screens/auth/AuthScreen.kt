package com.mope.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mope.app.R
import com.mope.app.ui.components.GrooButton
import com.mope.app.ui.components.GrooIcon
import com.mope.app.ui.components.GrooLabel
import com.mope.app.ui.components.GrooTextField
import com.mope.app.ui.components.quietClick
import com.mope.app.ui.theme.GrooBackground
import com.mope.app.ui.theme.GrooBlue
import com.mope.app.ui.theme.GrooError
import com.mope.app.ui.theme.GrooInk
import com.mope.app.ui.theme.GrooMuted
import com.mope.app.ui.theme.GrooPlaceholder
import com.mope.app.ui.theme.MopeTheme

@Composable
fun AuthScreen(
    form: AuthFormState,
    session: AuthSessionUiState,
    onPhoneNumberChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onRequestCode: () -> Unit,
    onChangePhoneNumber: () -> Unit,
    onSubmit: () -> Unit,
    onRetrySession: () -> Unit,
    onExplore: (() -> Unit)? = null,
    onCancelProfile: () -> Unit = {},
    emulatorMode: Boolean = false,
    authenticationEnabled: Boolean = true,
) {
    Column(
        Modifier.fillMaxSize().background(GrooBackground).verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp).padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(23.dp),
    ) {
        BrandRow()
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("좋아하는 게 같으면,\n우리는 이미 한 모임.", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 29.sp, lineHeight = 39.sp)
            Text("동아리부터 가벼운 소모임까지.\n내 캠퍼스에서 함께할 사람들을 만나보세요.", color = GrooMuted, fontSize = 13.sp, lineHeight = 20.sp)
        }
        when (session) {
            AuthSessionUiState.Restoring -> {
                Text("로그인 상태를 확인하는 중이에요.", color = GrooMuted, fontSize = 13.sp)
                CircularProgressIndicator(color = GrooBlue)
            }
            is AuthSessionUiState.Unavailable -> {
                Text(session.message, color = GrooError, fontSize = 13.sp)
                GrooButton("다시 시도", onRetrySession)
            }
            is AuthSessionUiState.SignedIn -> {
                Text("${session.user.displayName}님, 잠시만요.", color = GrooInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                CircularProgressIndicator(color = GrooBlue)
            }
            AuthSessionUiState.SignedOut -> LoginForm(
                form, onPhoneNumberChange, onCodeChange, onDisplayNameChange, onRequestCode,
                onChangePhoneNumber, onSubmit, onExplore, onCancelProfile, emulatorMode, authenticationEnabled,
            )
        }
    }
}

@Composable
private fun LoginForm(
    form: AuthFormState,
    onPhoneNumberChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onRequestCode: () -> Unit,
    onChangePhoneNumber: () -> Unit,
    onSubmit: () -> Unit,
    onExplore: (() -> Unit)?,
    onCancelProfile: () -> Unit,
    emulatorMode: Boolean,
    authenticationEnabled: Boolean,
) {
    var codeVisible by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        when (form.step) {
            AuthStep.Phone -> {
                GrooLabel("휴대전화 번호")
                GrooTextField(
                    form.phoneNumber, onPhoneNumberChange, "010-1234-5678",
                    enabled = !form.isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                Text("전화번호 인증으로 가입하고 로그인해요.", color = GrooPlaceholder, fontSize = 11.sp)
            }
            AuthStep.Code -> {
                GrooLabel("인증번호")
                Text("${form.phoneNumber}로 보낸 6자리를 입력해 주세요.", color = GrooMuted, fontSize = 12.sp)
                GrooTextField(
                    form.code, onCodeChange, "인증번호 6자리",
                    enabled = !form.isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = if (codeVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailing = {
                        GrooIcon(
                            R.drawable.ic_eye_off, if (codeVisible) "인증번호 가리기" else "인증번호 보기", 18.dp, GrooMuted,
                            Modifier.quietClick { codeVisible = !codeVisible },
                        )
                    },
                )
            }
            AuthStep.Profile -> {
                GrooLabel("이름")
                Text("전화번호 인증을 마쳤어요. 사용할 이름을 알려주세요.", color = GrooMuted, fontSize = 12.sp)
                GrooTextField(form.displayName, onDisplayNameChange, "표시 이름", enabled = !form.isSubmitting)
            }
        }
        if (emulatorMode && form.step != AuthStep.Profile) {
            Text("로컬 테스트: 실제 문자는 발송되지 않아요. 인증번호는 개발 터미널에서 확인해 주세요.", color = GrooPlaceholder, fontSize = 11.sp)
        }
        form.errorMessage?.let { Text(it, color = GrooError, fontSize = 12.sp) }
        if (form.step == AuthStep.Code) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("인증번호 다시 받기", color = GrooMuted, fontSize = 12.sp, modifier = Modifier.clickable(enabled = !form.isSubmitting, onClick = onRequestCode))
                Text("번호 변경", color = GrooMuted, fontSize = 12.sp, modifier = Modifier.clickable(enabled = !form.isSubmitting, onClick = onChangePhoneNumber))
            }
        }
        if (form.step == AuthStep.Profile) {
            Text("다른 번호로 시작", color = GrooMuted, fontSize = 12.sp, modifier = Modifier.clickable(enabled = !form.isSubmitting, onClick = onCancelProfile))
        }
        val action = when (form.step) {
            AuthStep.Phone -> onRequestCode
            else -> onSubmit
        }
        val label = if (form.isSubmitting) "처리 중…" else when (form.step) {
            AuthStep.Phone -> "로그인"
            AuthStep.Code -> "로그인"
            AuthStep.Profile -> "가입 완료"
        }
        GrooButton(label, action, enabled = authenticationEnabled && !form.isSubmitting)
        if (!authenticationEnabled && onExplore != null) {
            GrooButton("동아리 둘러보기", onExplore)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("아직 모여가 처음이신가요?  ", color = GrooMuted, fontSize = 12.sp)
            Text(
                "회원가입",
                color = GrooBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.clickable(enabled = !form.isSubmitting) {
                    if (form.step == AuthStep.Phone && authenticationEnabled) onRequestCode() else onExplore?.invoke()
                },
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            GrooIcon(R.drawable.ic_shield, null, 14.dp, GrooPlaceholder)
            Text("  학교 인증으로 더 안심되는 캠퍼스 커뮤니티", color = GrooPlaceholder, fontSize = 10.sp)
        }
    }
}

@Composable
private fun BrandRow() {
    Row(Modifier.fillMaxWidth().height(42.dp), verticalAlignment = Alignment.CenterVertically) {
        GrooIcon(R.drawable.ic_sprout, null, 28.dp, GrooBlue)
        Text("그루", color = GrooBlue, fontWeight = FontWeight.Bold, fontSize = 28.sp, modifier = Modifier.padding(start = 7.dp))
        Text("GROO", color = GrooBlue.copy(alpha = 0.7f), fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(start = 6.dp).offset(y = 6.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            Text("우리 학교 모임의 시작", color = GrooMuted, fontSize = 11.sp)
        }
    }
}

@Composable
fun AuthScreen(onExplore: () -> Unit) {
    var form by remember { mutableStateOf(AuthFormState()) }
    AuthScreen(
        form = form,
        session = AuthSessionUiState.SignedOut,
        onPhoneNumberChange = { form = form.copy(phoneNumber = it, errorMessage = null) },
        onCodeChange = { form = form.copy(code = it, errorMessage = null) },
        onDisplayNameChange = { form = form.copy(displayName = it, errorMessage = null) },
        onRequestCode = {},
        onChangePhoneNumber = { form = form.copy(step = AuthStep.Phone, code = "", errorMessage = null) },
        onSubmit = {},
        onRetrySession = {},
        onExplore = onExplore,
        authenticationEnabled = false,
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 900)
@Composable
private fun AuthPreview() = MopeTheme { AuthScreen(onExplore = {}) }
