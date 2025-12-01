package com.zenncognito.domain.model.user

data class UserId(val value: String) {
    init {
        require(value.isNotBlank()) {"Id cannot be blank"}
    }
}