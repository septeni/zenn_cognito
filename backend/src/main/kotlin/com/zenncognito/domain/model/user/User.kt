package com.zenncognito.domain.model.user

import de.huxhorn.sulky.ulid.ULID

data class User(
    val id: UserId,
    val email: Email,
    val name: UserName,
){
    companion object{
        fun create(email: Email, name: UserName): User = User(UserId(ULID().nextULID()), email, name)
    }
}

interface UserRepository {
    fun find(email: Email): User?

    fun create(user: User)
}
