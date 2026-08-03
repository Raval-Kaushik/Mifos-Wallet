package com.metagridrpt.savmoney.core.datastore

import com.metagridrpt.savmoney.core.datastore.model.ClientPreferences
import com.metagridrpt.savmoney.core.datastore.model.RolePreferences
import com.metagridrpt.savmoney.core.datastore.model.UserInfoPreferences
import com.metagridrpt.savmoney.core.model.client.Client
import com.metagridrpt.savmoney.core.model.user.RoleInfo
import com.metagridrpt.savmoney.core.model.user.UserInfo

fun ClientPreferences.toClientInfo(): Client {
    return Client(
        id = id,
        accountNo = accountNo,
        externalId = externalId,
        active = active,
        activationDate = activationDate,
        firstname = firstname,
        lastname = lastname,
        displayName = displayName,
        mobileNo = mobileNo,
        emailAddress = emailAddress,
        dateOfBirth = dateOfBirth,
        isStaff = isStaff,
        officeId = officeId,
        officeName = officeName,
        savingsProductId = savingsProductId,
        savingsProductName = savingsProductName,
        savingsAccountId = savingsAccountId,
    )
}

fun Client.toClientPreferences(): ClientPreferences {
    return ClientPreferences(
        id = id,
        accountNo = accountNo,
        externalId = externalId,
        active = active,
        activationDate = activationDate,
        firstname = firstname,
        lastname = lastname,
        displayName = displayName,
        mobileNo = mobileNo,
        emailAddress = emailAddress,
        dateOfBirth = dateOfBirth,
        isStaff = isStaff,
        officeId = officeId,
        officeName = officeName,
        savingsProductId = savingsProductId,
        savingsProductName = savingsProductName,
        savingsAccountId = savingsAccountId,
    )
}

fun RolePreferences.toRoleInfo(): RoleInfo {
    return RoleInfo(
        id = id,
        name = name,
        description = description,
        disabled = disabled,
    )
}

fun RoleInfo.toRolePreferences(): RolePreferences {
    return RolePreferences(
        id = id,
        name = name,
        description = description,
        disabled = disabled,
    )
}

fun UserInfoPreferences.toUserInfo(): UserInfo {
    return UserInfo(
        username = username,
        userId = userId,
        base64EncodedAuthenticationKey = base64EncodedAuthenticationKey,
        authenticated = authenticated,
        officeId = officeId,
        officeName = officeName,
        roles = roles.map { it.toRoleInfo() },
        permissions = permissions,
        clients = clients,
        shouldRenewPassword = shouldRenewPassword,
        isTwoFactorAuthenticationRequired = isTwoFactorAuthenticationRequired,
    )
}

fun UserInfo.toUserInfoPreferences(): UserInfoPreferences {
    return UserInfoPreferences(
        username = username,
        userId = userId,
        base64EncodedAuthenticationKey = base64EncodedAuthenticationKey,
        authenticated = authenticated,
        officeId = officeId,
        officeName = officeName,
        roles = roles.map { it.toRolePreferences() },
        permissions = permissions,
        clients = clients,
        shouldRenewPassword = shouldRenewPassword,
        isTwoFactorAuthenticationRequired = isTwoFactorAuthenticationRequired,
    )
}
