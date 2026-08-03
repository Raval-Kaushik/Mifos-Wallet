package com.metagridrpt.savmoney.core.data.mapper

import com.metagridrpt.savmoney.core.model.client.Client
import com.metagridrpt.savmoney.core.model.client.ClientAddress
import com.metagridrpt.savmoney.core.model.client.ClientStatus
import com.metagridrpt.savmoney.core.model.client.ClientTimeline
import com.metagridrpt.savmoney.core.model.client.NewClient
import com.metagridrpt.savmoney.core.model.client.UpdatedClient
import com.metagridrpt.savmoney.core.network.model.entity.Page
import com.metagridrpt.savmoney.core.network.model.entity.client.Address
import com.metagridrpt.savmoney.core.network.model.entity.client.ClientEntity
import com.metagridrpt.savmoney.core.network.model.entity.client.ClientTimelineEntity
import com.metagridrpt.savmoney.core.network.model.entity.client.NewClientEntity
import com.metagridrpt.savmoney.core.network.model.entity.client.Status
import com.metagridrpt.savmoney.core.network.model.entity.client.UpdateClientEntity

fun ClientEntity.toModel(): Client {
    return Client(
        id = id ?: 0,
        accountNo = accountNo ?: "",
        externalId = externalId ?: "",
        active = active,
        activationDate = activationDate,
        firstname = firstname ?: "",
        lastname = lastname ?: "",
        displayName = displayName ?: "",
        mobileNo = mobileNo ?: "",
        emailAddress = emailAddress ?: "",
        dateOfBirth = dateOfBirth,
        isStaff = isStaff ?: false,
        officeId = officeId ?: 0,
        officeName = officeName ?: "",
        savingsProductId = savingsProductId ?: "",
        savingsProductName = savingsProductName ?: "",
        savingsAccountId = savingsAccountId ?: 0,
        status = status?.toModel() ?: ClientStatus(),
        timeline = timeline?.toModel() ?: ClientTimeline(),
        legalForm = legalForm?.toModel() ?: ClientStatus(),
    )
}

fun List<ClientEntity>.toModel(): List<Client> = map { it.toModel() }

fun Page<ClientEntity>.toModel(): Page<Client> {
    return Page(
        totalFilteredRecords = this.totalFilteredRecords,
        pageItems = this.pageItems.map { it.toModel() }.toMutableList(),
    )
}

fun NewClient.toEntity(): NewClientEntity {
    return NewClientEntity(
        firstname = firstname,
        lastname = lastname,
        externalId = externalId,
        mobileNo = mobileNo,
        address = address.toEntity(),
        savingsProductId = savingsProductId,
    )
}

fun ClientAddress.toEntity(): Address {
    return Address(
        addressLine1 = addressLine1,
        addressLine2 = addressLine2,
        postalCode = postalCode,
        stateProvinceId = stateProvinceId,
        countryId = countryId,
        addressTypeId = addressTypeId,
    )
}

fun Status.toModel(): ClientStatus {
    return ClientStatus(
        id = id ?: 0,
        code = code ?: "",
        value = value ?: "",
    )
}

fun ClientTimelineEntity.toModel(): ClientTimeline {
    return ClientTimeline(
        submittedOnDate = submittedOnDate,
        activatedOnDate = activatedOnDate,
        activatedByUsername = activatedByUsername,
        activatedByFirstname = activatedByFirstname,
        activatedByLastname = activatedByLastname,
    )
}

fun UpdatedClient.toEntity(): UpdateClientEntity {
    return UpdateClientEntity(
        firstname = firstname,
        lastname = lastname,
        externalId = externalId,
        mobileNo = mobileNo,
        emailAddress = emailAddress,
    )
}
