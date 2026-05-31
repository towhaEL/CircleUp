package com.example.compose_clean_architecture.presentation.screens.user.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.compose_clean_architecture.core.constants.AppConstant
import com.example.compose_clean_architecture.domain.entity.UserEntity
import com.example.compose_clean_architecture.presentation.components.AppText

@Composable
fun UserList(users: List<UserEntity>) {
    LazyColumn {
        items(users) { user ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppConstant.horizontalGap8),
                shape = RoundedCornerShape(AppConstant.borderRadius12)
            ) {
                Column(modifier = Modifier.padding(AppConstant.horizontalGap16)) {
                    AppText.TitleMedium(user.name)
                    AppText.BodyLarge(user.email)
                    AppText.BodyLarge(
                        "${user.city}, ${user.address}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
