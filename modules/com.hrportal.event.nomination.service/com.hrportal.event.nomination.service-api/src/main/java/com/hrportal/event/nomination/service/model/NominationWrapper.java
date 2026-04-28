/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.hrportal.event.nomination.service.model;

import com.liferay.portal.kernel.model.ModelWrapper;
import com.liferay.portal.kernel.model.wrapper.BaseModelWrapper;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * This class is a wrapper for {@link Nomination}.
 * </p>
 *
 * @author Brian Wing Shun Chan
 * @see Nomination
 * @generated
 */
public class NominationWrapper
	extends BaseModelWrapper<Nomination>
	implements ModelWrapper<Nomination>, Nomination {

	public NominationWrapper(Nomination nomination) {
		super(nomination);
	}

	@Override
	public Map<String, Object> getModelAttributes() {
		Map<String, Object> attributes = new HashMap<String, Object>();

		attributes.put("nominationId", getNominationId());
		attributes.put("eventName", getEventName());
		attributes.put("nomineeEmployeeId", getNomineeEmployeeId());
		attributes.put("nomineeName", getNomineeName());
		attributes.put("nomineeDesignation", getNomineeDesignation());
		attributes.put("nominatorUserId", getNominatorUserId());
		attributes.put("nominatorScreenName", getNominatorScreenName());
		attributes.put("nominationType", getNominationType());
		attributes.put("message", getMessage());
		attributes.put("photoUuid", getPhotoUuid());
		attributes.put("createDate", getCreateDate());
		attributes.put("modifiedDate", getModifiedDate());

		return attributes;
	}

	@Override
	public void setModelAttributes(Map<String, Object> attributes) {
		Long nominationId = (Long)attributes.get("nominationId");

		if (nominationId != null) {
			setNominationId(nominationId);
		}

		String eventName = (String)attributes.get("eventName");

		if (eventName != null) {
			setEventName(eventName);
		}

		String nomineeEmployeeId = (String)attributes.get("nomineeEmployeeId");

		if (nomineeEmployeeId != null) {
			setNomineeEmployeeId(nomineeEmployeeId);
		}

		String nomineeName = (String)attributes.get("nomineeName");

		if (nomineeName != null) {
			setNomineeName(nomineeName);
		}

		String nomineeDesignation = (String)attributes.get(
			"nomineeDesignation");

		if (nomineeDesignation != null) {
			setNomineeDesignation(nomineeDesignation);
		}

		Long nominatorUserId = (Long)attributes.get("nominatorUserId");

		if (nominatorUserId != null) {
			setNominatorUserId(nominatorUserId);
		}

		String nominatorScreenName = (String)attributes.get(
			"nominatorScreenName");

		if (nominatorScreenName != null) {
			setNominatorScreenName(nominatorScreenName);
		}

		String nominationType = (String)attributes.get("nominationType");

		if (nominationType != null) {
			setNominationType(nominationType);
		}

		String message = (String)attributes.get("message");

		if (message != null) {
			setMessage(message);
		}

		String photoUuid = (String)attributes.get("photoUuid");

		if (photoUuid != null) {
			setPhotoUuid(photoUuid);
		}

		Date createDate = (Date)attributes.get("createDate");

		if (createDate != null) {
			setCreateDate(createDate);
		}

		Date modifiedDate = (Date)attributes.get("modifiedDate");

		if (modifiedDate != null) {
			setModifiedDate(modifiedDate);
		}
	}

	@Override
	public Nomination cloneWithOriginalValues() {
		return wrap(model.cloneWithOriginalValues());
	}

	/**
	 * Returns the create date of this nomination.
	 *
	 * @return the create date of this nomination
	 */
	@Override
	public Date getCreateDate() {
		return model.getCreateDate();
	}

	/**
	 * Returns the event name of this nomination.
	 *
	 * @return the event name of this nomination
	 */
	@Override
	public String getEventName() {
		return model.getEventName();
	}

	/**
	 * Returns the message of this nomination.
	 *
	 * @return the message of this nomination
	 */
	@Override
	public String getMessage() {
		return model.getMessage();
	}

	/**
	 * Returns the modified date of this nomination.
	 *
	 * @return the modified date of this nomination
	 */
	@Override
	public Date getModifiedDate() {
		return model.getModifiedDate();
	}

	/**
	 * Returns the nomination ID of this nomination.
	 *
	 * @return the nomination ID of this nomination
	 */
	@Override
	public long getNominationId() {
		return model.getNominationId();
	}

	/**
	 * Returns the nomination type of this nomination.
	 *
	 * @return the nomination type of this nomination
	 */
	@Override
	public String getNominationType() {
		return model.getNominationType();
	}

	/**
	 * Returns the nominator screen name of this nomination.
	 *
	 * @return the nominator screen name of this nomination
	 */
	@Override
	public String getNominatorScreenName() {
		return model.getNominatorScreenName();
	}

	/**
	 * Returns the nominator user ID of this nomination.
	 *
	 * @return the nominator user ID of this nomination
	 */
	@Override
	public long getNominatorUserId() {
		return model.getNominatorUserId();
	}

	/**
	 * Returns the nominator user uuid of this nomination.
	 *
	 * @return the nominator user uuid of this nomination
	 */
	@Override
	public String getNominatorUserUuid() {
		return model.getNominatorUserUuid();
	}

	/**
	 * Returns the nominee designation of this nomination.
	 *
	 * @return the nominee designation of this nomination
	 */
	@Override
	public String getNomineeDesignation() {
		return model.getNomineeDesignation();
	}

	/**
	 * Returns the nominee employee ID of this nomination.
	 *
	 * @return the nominee employee ID of this nomination
	 */
	@Override
	public String getNomineeEmployeeId() {
		return model.getNomineeEmployeeId();
	}

	/**
	 * Returns the nominee name of this nomination.
	 *
	 * @return the nominee name of this nomination
	 */
	@Override
	public String getNomineeName() {
		return model.getNomineeName();
	}

	/**
	 * Returns the photo uuid of this nomination.
	 *
	 * @return the photo uuid of this nomination
	 */
	@Override
	public String getPhotoUuid() {
		return model.getPhotoUuid();
	}

	/**
	 * Returns the primary key of this nomination.
	 *
	 * @return the primary key of this nomination
	 */
	@Override
	public long getPrimaryKey() {
		return model.getPrimaryKey();
	}

	@Override
	public void persist() {
		model.persist();
	}

	/**
	 * Sets the create date of this nomination.
	 *
	 * @param createDate the create date of this nomination
	 */
	@Override
	public void setCreateDate(Date createDate) {
		model.setCreateDate(createDate);
	}

	/**
	 * Sets the event name of this nomination.
	 *
	 * @param eventName the event name of this nomination
	 */
	@Override
	public void setEventName(String eventName) {
		model.setEventName(eventName);
	}

	/**
	 * Sets the message of this nomination.
	 *
	 * @param message the message of this nomination
	 */
	@Override
	public void setMessage(String message) {
		model.setMessage(message);
	}

	/**
	 * Sets the modified date of this nomination.
	 *
	 * @param modifiedDate the modified date of this nomination
	 */
	@Override
	public void setModifiedDate(Date modifiedDate) {
		model.setModifiedDate(modifiedDate);
	}

	/**
	 * Sets the nomination ID of this nomination.
	 *
	 * @param nominationId the nomination ID of this nomination
	 */
	@Override
	public void setNominationId(long nominationId) {
		model.setNominationId(nominationId);
	}

	/**
	 * Sets the nomination type of this nomination.
	 *
	 * @param nominationType the nomination type of this nomination
	 */
	@Override
	public void setNominationType(String nominationType) {
		model.setNominationType(nominationType);
	}

	/**
	 * Sets the nominator screen name of this nomination.
	 *
	 * @param nominatorScreenName the nominator screen name of this nomination
	 */
	@Override
	public void setNominatorScreenName(String nominatorScreenName) {
		model.setNominatorScreenName(nominatorScreenName);
	}

	/**
	 * Sets the nominator user ID of this nomination.
	 *
	 * @param nominatorUserId the nominator user ID of this nomination
	 */
	@Override
	public void setNominatorUserId(long nominatorUserId) {
		model.setNominatorUserId(nominatorUserId);
	}

	/**
	 * Sets the nominator user uuid of this nomination.
	 *
	 * @param nominatorUserUuid the nominator user uuid of this nomination
	 */
	@Override
	public void setNominatorUserUuid(String nominatorUserUuid) {
		model.setNominatorUserUuid(nominatorUserUuid);
	}

	/**
	 * Sets the nominee designation of this nomination.
	 *
	 * @param nomineeDesignation the nominee designation of this nomination
	 */
	@Override
	public void setNomineeDesignation(String nomineeDesignation) {
		model.setNomineeDesignation(nomineeDesignation);
	}

	/**
	 * Sets the nominee employee ID of this nomination.
	 *
	 * @param nomineeEmployeeId the nominee employee ID of this nomination
	 */
	@Override
	public void setNomineeEmployeeId(String nomineeEmployeeId) {
		model.setNomineeEmployeeId(nomineeEmployeeId);
	}

	/**
	 * Sets the nominee name of this nomination.
	 *
	 * @param nomineeName the nominee name of this nomination
	 */
	@Override
	public void setNomineeName(String nomineeName) {
		model.setNomineeName(nomineeName);
	}

	/**
	 * Sets the photo uuid of this nomination.
	 *
	 * @param photoUuid the photo uuid of this nomination
	 */
	@Override
	public void setPhotoUuid(String photoUuid) {
		model.setPhotoUuid(photoUuid);
	}

	/**
	 * Sets the primary key of this nomination.
	 *
	 * @param primaryKey the primary key of this nomination
	 */
	@Override
	public void setPrimaryKey(long primaryKey) {
		model.setPrimaryKey(primaryKey);
	}

	@Override
	public String toXmlString() {
		return model.toXmlString();
	}

	@Override
	protected NominationWrapper wrap(Nomination nomination) {
		return new NominationWrapper(nomination);
	}

}