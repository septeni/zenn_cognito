package com.zenncognito.domain.model.user

data class Email(val value: String) {
    init {
        require(value.isNotBlank()) {"Email cannot be blank"}
        require(value.contains("@")) {"Email must contain @"}
    }
}