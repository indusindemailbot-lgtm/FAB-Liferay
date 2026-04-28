/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.hrportal.event.nomination.service.model.impl;

import com.hrportal.event.nomination.service.model.Nomination;

import com.liferay.petra.lang.HashUtil;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.model.CacheModel;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;

import java.util.Date;

/**
 * The cache model class for representing Nomination in entity cache.
 *
 * @author Brian Wing Shun Chan
 * @generated
 */
public class NominationCacheModel
	implements CacheModel<Nomination>, Externalizable {

	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}

		if (!(object instanceof NominationCacheModel)) {
			return false;
		}

		NominationCacheModel nominationCacheModel =
			(NominationCacheModel)object;

		if (nominationId == nominationCacheModel.nominationId) {
			return true;
		}

		return false;
	}

	@Override
	public int hashCode() {
		return HashUtil.hash(0, nominationId);
	}

	@Override
	public String toString() {
		StringBundler sb = new StringBundler(25);

		sb.append("{nominationId=");
		sb.append(nominationId);
		sb.append(", eventName=");
		sb.append(eventName);
		sb.append(", nomineeEmployeeId=");
		sb.append(nomineeEmployeeId);
		sb.append(", nomineeName=");
		sb.append(nomineeName);
		sb.append(", nomineeDesignation=");
		sb.append(nomineeDesignation);
		sb.append(", nominatorUserId=");
		sb.append(nominatorUserId);
		sb.append(", nominatorScreenName=");
		sb.append(nominatorScreenName);
		sb.append(", nominationType=");
		sb.append(nominationType);
		sb.append(", message=");
		sb.append(message);
		sb.append(", photoUuid=");
		sb.append(photoUuid);
		sb.append(", createDate=");
		sb.append(createDate);
		sb.append(", modifiedDate=");
		sb.append(modifiedDate);
		sb.append("}");

		return sb.toString();
	}

	@Override
	public Nomination toEntityModel() {
		NominationImpl nominationImpl = new NominationImpl();

		nominationImpl.setNominationId(nominationId);

		if (eventName == null) {
			nominationImpl.setEventName("");
		}
		else {
			nominationImpl.setEventName(eventName);
		}

		if (nomineeEmployeeId == null) {
			nominationImpl.setNomineeEmployeeId("");
		}
		else {
			nominationImpl.setNomineeEmployeeId(nomineeEmployeeId);
		}

		if (nomineeName == null) {
			nominationImpl.setNomineeName("");
		}
		else {
			nominationImpl.setNomineeName(nomineeName);
		}

		if (nomineeDesignation == null) {
			nominationImpl.setNomineeDesignation("");
		}
		else {
			nominationImpl.setNomineeDesignation(nomineeDesignation);
		}

		nominationImpl.setNominatorUserId(nominatorUserId);

		if (nominatorScreenName == null) {
			nominationImpl.setNominatorScreenName("");
		}
		else {
			nominationImpl.setNominatorScreenName(nominatorScreenName);
		}

		if (nominationType == null) {
			nominationImpl.setNominationType("");
		}
		else {
			nominationImpl.setNominationType(nominationType);
		}

		if (message == null) {
			nominationImpl.setMessage("");
		}
		else {
			nominationImpl.setMessage(message);
		}

		if (photoUuid == null) {
			nominationImpl.setPhotoUuid("");
		}
		else {
			nominationImpl.setPhotoUuid(photoUuid);
		}

		if (createDate == Long.MIN_VALUE) {
			nominationImpl.setCreateDate(null);
		}
		else {
			nominationImpl.setCreateDate(new Date(createDate));
		}

		if (modifiedDate == Long.MIN_VALUE) {
			nominationImpl.setModifiedDate(null);
		}
		else {
			nominationImpl.setModifiedDate(new Date(modifiedDate));
		}

		nominationImpl.resetOriginalValues();

		return nominationImpl;
	}

	@Override
	public void readExternal(ObjectInput objectInput) throws IOException {
		nominationId = objectInput.readLong();
		eventName = objectInput.readUTF();
		nomineeEmployeeId = objectInput.readUTF();
		nomineeName = objectInput.readUTF();
		nomineeDesignation = objectInput.readUTF();

		nominatorUserId = objectInput.readLong();
		nominatorScreenName = objectInput.readUTF();
		nominationType = objectInput.readUTF();
		message = objectInput.readUTF();
		photoUuid = objectInput.readUTF();
		createDate = objectInput.readLong();
		modifiedDate = objectInput.readLong();
	}

	@Override
	public void writeExternal(ObjectOutput objectOutput) throws IOException {
		objectOutput.writeLong(nominationId);

		if (eventName == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(eventName);
		}

		if (nomineeEmployeeId == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(nomineeEmployeeId);
		}

		if (nomineeName == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(nomineeName);
		}

		if (nomineeDesignation == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(nomineeDesignation);
		}

		objectOutput.writeLong(nominatorUserId);

		if (nominatorScreenName == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(nominatorScreenName);
		}

		if (nominationType == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(nominationType);
		}

		if (message == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(message);
		}

		if (photoUuid == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(photoUuid);
		}

		objectOutput.writeLong(createDate);
		objectOutput.writeLong(modifiedDate);
	}

	public long nominationId;
	public String eventName;
	public String nomineeEmployeeId;
	public String nomineeName;
	public String nomineeDesignation;
	public long nominatorUserId;
	public String nominatorScreenName;
	public String nominationType;
	public String message;
	public String photoUuid;
	public long createDate;
	public long modifiedDate;

}