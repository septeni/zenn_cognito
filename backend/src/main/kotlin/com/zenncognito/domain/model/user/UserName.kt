package com.zenncognito.domain.model.user

data class UserName(val value: String) {
    init {
        require(value.isNotBlank()) {"Name cannot be blank"}
    }
}