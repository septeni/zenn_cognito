package com.zenncognito.infrastructure.repository

import com.zenncognito.domain.model.user.Email
import com.zenncognito.infrastructure.table.Users
import com.zenncognito.domain.model.user.User
import com.zenncognito.domain.model.user.UserId
import com.zenncognito.domain.model.user.UserName
import com.zenncognito.domain.model.user.UserRepository
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
class UserRdbRepository : UserRepository {

    @Transactional
    override fun find(email: Email): User? {
        val user = Users.selectAll().where { Users.email eq email.value }.firstOrNull() ?: return null
        return User(UserId(user[Users.id]), Email(user[Users.email]), UserName(user[Users.name]))
    }

    @Transactional
    override fun create(user: User) {
        Users.insert {
            it[id] = user.id.value
            it[email] = user.email.value
            it[name] = user.name.value
        }
    }
}