package com.doteloper.noun.member.infrastructure

import com.doteloper.noun.exception.ErrorCode
import com.doteloper.noun.member.domain.entity.*
import com.doteloper.noun.member.domain.repository.MemberRepository
import com.doteloper.noun.member.infrastructure.entity.MemberEntity
import com.doteloper.noun.member.infrastructure.entity.MemberEntityType
import com.gipi.noun.exception.CustomException
import org.jetbrains.exposed.sql.*
import org.springframework.stereotype.Repository
import java.util.*

@Repository
class MemberExposedRepository : MemberRepository {
    override fun save(member: Member): Member {
        if (update(member) == 0) {
            MemberEntity.insert {
                it[id] = member.id
                it[email] = member.email
                it[name] = member.name
                it[invitationCode] = member.invitationCode
                it[serviceUseAgreement] = member.agreement.serviceUseAgreement
                it[privacyPolicyAgreement] = member.agreement.privacyPolicyAgreement
                it[marketingAgreement] = member.agreement.marketingAgreement
                it[createdDate] = member.createdDate

                when (member) {
                    is OnAppMember -> {
                        it[type] = MemberEntityType.ON_APP
                        it[password] = member.password
                    }

                    is SocialMember -> {
                        it[type] = MemberEntityType.SOCIAL
                        it[socialType] = member.socialType
                    }
                }
            }
        }
        return member
    }

    private fun update(member: Member): Int {
        return MemberEntity.update({ MemberEntity.id eq member.id }) {
            it[name] = member.name
            it[password] = member.password
            it[serviceUseAgreement] = member.agreement.serviceUseAgreement
            it[marketingAgreement] = member.agreement.marketingAgreement
        }
    }

    override fun existByEmail(email: String): Boolean {
        return MemberEntity.selectAll()
            .where { MemberEntity.email eq email }
            .count() > 0
    }

    override fun findByIdOrThrow(id: UUID): Member {
        return MemberEntity.selectAll()
            .where { MemberEntity.id eq id }
            .firstOrNull()
            ?.let(this::toMember)
            ?: throw CustomException(ErrorCode.NOT_FOUND_USER)
    }

    override fun findById(id: UUID): Member? {
        return MemberEntity.selectAll()
            .where { MemberEntity.id eq id }
            .firstOrNull()
            ?.let(this::toMember)
    }

    override fun findByEmail(email: String): Member? {
        return MemberEntity.selectAll()
            .where { MemberEntity.email eq email }
            .firstOrNull()
            ?.let(this::toMember)
    }

    override fun findByEmailAndSocialType(email: String, socialType: SocialType): Member? {
        return MemberEntity.selectAll()
            .where { (MemberEntity.email eq email) and (MemberEntity.socialType eq socialType) }
            .firstOrNull()
            ?.let(this::toMember)
    }

    override fun findByInvitationCodeOrThrow(invitationCode: String): Member {
        return MemberEntity.selectAll()
            .where { MemberEntity.invitationCode eq invitationCode }
            .firstOrNull()
            ?.let(this::toMember)
            ?: throw CustomException(ErrorCode.NOT_FOUND_USER)
    }

    private fun toMember(result: ResultRow): Member {
        return when {
            result[MemberEntity.type] == MemberEntityType.SOCIAL -> {
                SocialMember(
                    id = result[MemberEntity.id].value,
                    email = result[MemberEntity.email],
                    name = result[MemberEntity.name],
                    socialType = result[MemberEntity.socialType]
                        ?: throw CustomException(ErrorCode.NOT_FOUND_SOCIAL_MEMBER),
                    invitationCode = result[MemberEntity.invitationCode],
                    agreement = MemberAgreement(
                        serviceUseAgreement = result[MemberEntity.serviceUseAgreement],
                        privacyPolicyAgreement = result[MemberEntity.privacyPolicyAgreement],
                        marketingAgreement = result[MemberEntity.marketingAgreement],
                    ),
                    createdDate = result[MemberEntity.createdDate]
                )
            }

            result[MemberEntity.type] == MemberEntityType.ON_APP -> {
                OnAppMember(
                    id = result[MemberEntity.id].value,
                    email = result[MemberEntity.email],
                    name = result[MemberEntity.name],
                    password = result[MemberEntity.password] ?: throw CustomException(ErrorCode.NOT_FOUND_USER),
                    invitationCode = result[MemberEntity.invitationCode],
                    agreement = MemberAgreement(
                        serviceUseAgreement = result[MemberEntity.serviceUseAgreement],
                        privacyPolicyAgreement = result[MemberEntity.privacyPolicyAgreement],
                        marketingAgreement = result[MemberEntity.marketingAgreement],
                    ),
                    createdDate = result[MemberEntity.createdDate]
                )
            }

            else -> throw CustomException(ErrorCode.NOT_FOUND_USER)
        }
    }
}

