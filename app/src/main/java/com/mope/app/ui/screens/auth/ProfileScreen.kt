package com.mope.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mope.app.R
import com.mope.app.data.model.User
import com.mope.app.data.model.UserRole
import com.mope.app.ui.components.EmptyHint
import com.mope.app.ui.components.GrooButton
import com.mope.app.ui.components.GrooEmptyState
import com.mope.app.ui.components.GrooOutlineButton
import com.mope.app.ui.theme.GrooBackground
import com.mope.app.ui.theme.GrooInk
import com.mope.app.ui.theme.GrooMuted
import com.mope.app.ui.theme.MopeTheme

@Composable
fun ProfileScreen(
    user: User?,
    onSignOut: () -> Unit,
    onLogin: (() -> Unit)? = null,
    onHistory: (() -> Unit)? = null,
    onManageClubs: (() -> Unit)? = null,
    onSurvey: (() -> Unit)? = null,
    onRequests: (() -> Unit)? = null,
) {
    Column(
        Modifier.fillMaxSize().background(GrooBackground).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("마이", color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        if (user == null) {
            GrooEmptyState(
                R.drawable.ic_user,
                "방문자로 둘러보는 중이에요",
                "로그인하면 내 의견과 신청을\n이 화면에서 이어서 볼 수 있어요.",
                listOf(
                    EmptyHint(R.drawable.ic_sprout, "수요조사 참여", "원하는 모임이 있는지 알려 주세요."),
                    EmptyHint(R.drawable.ic_sparkles, "동아리 개설 의견", "만들고 싶은 동아리를 남겨요."),
                ),
                if (onLogin != null) "로그인" else "",
                onLogin ?: {},
            )
        } else {
            Text(user.displayName, color = GrooInk, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(roleLabel(user.role), color = GrooMuted, fontSize = 13.sp)
            onSurvey?.let { GrooOutlineButton("수요조사", it) }
            onRequests?.let { GrooOutlineButton("동아리 개설 의견", it) }
            onHistory?.let { GrooOutlineButton("내 가입 신청", it) }
            onManageClubs?.let { GrooOutlineButton("내 동아리 관리", it) }
            GrooButton("로그아웃", onSignOut)
        }
    }
}

private fun roleLabel(role: UserRole): String = when (role) {
    UserRole.STUDENT -> "역할 · 학생"
    UserRole.CLUB_ADMIN -> "역할 · 동아리 관리자"
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ProfilePreview() = MopeTheme {
    ProfileScreen(user = User("u1", "민성"), onSignOut = {})
}
