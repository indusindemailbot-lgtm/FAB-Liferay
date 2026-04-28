/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.hrportal.event.nomination.service.service;

import com.liferay.portal.kernel.service.ServiceWrapper;
import com.liferay.portal.kernel.service.persistence.BasePersistence;

/**
 * Provides a wrapper for {@link NominationLocalService}.
 *
 * @author Brian Wing Shun Chan
 * @see NominationLocalService
 * @generated
 */
public class NominationLocalServiceWrapper
	implements NominationLocalService, ServiceWrapper<NominationLocalService> {

	public NominationLocalServiceWrapper() {
		this(null);
	}

	public NominationLocalServiceWrapper(
		NominationLocalService nominationLocalService) {

		_nominationLocalService = nominationLocalService;
	}

	/**
	 * Adds the nomination to the database. Also notifies the appropriate model listeners.
	 *
	 * <p>
	 * <strong>Important:</strong> Inspect NominationLocalServiceImpl for overloaded versions of the method. If provided, use these entry points to the API, as the implementation logic may require the additional parameters defined there.
	 * </p>
	 *
	 * @param nomination the nomination
	 * @return the nomination that was added
	 */
	@Override
	public com.hrportal.event.nomination.service.model.Nomination addNomination(
		com.hrportal.event.nomination.service.model.Nomination nomination) {

		return _nominationLocalService.addNomination(nomination);
	}

	/**
	 * Create and persist a Nomination.
	 *
	 * NOTE: adapt column names/types if your service.xml uses different fields.
	 */
	@Override
	public com.hrportal.event.nomination.service.model.Nomination addNomination(
		String eventName, String nomineeEmployeeId, String nomineeName,
		String nomineeDesignation, long nominatorUserId,
		String nominatorScreenName, String nominationType, String message,
		String photoUuid) {

		return _nominationLocalService.addNomination(
			eventName, nomineeEmployeeId, nomineeName, nomineeDesignation,
			nominatorUserId, nominatorScreenName, nominationType, message,
			photoUuid);
	}

	/**
	 * Creates a new nomination with the primary key. Does not add the nomination to the database.
	 *
	 * @param nominationId the primary key for the new nomination
	 * @return the new nomination
	 */
	@Override
	public com.hrportal.event.nomination.service.model.Nomination
		createNomination(long nominationId) {

		return _nominationLocalService.createNomination(nominationId);
	}

	/**
	 * @throws PortalException
	 */
	@Override
	public com.liferay.portal.kernel.model.PersistedModel createPersistedModel(
			java.io.Serializable primaryKeyObj)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _nominationLocalService.createPersistedModel(primaryKeyObj);
	}

	/**
	 * Deletes the nomination with the primary key from the database. Also notifies the appropriate model listeners.
	 *
	 * <p>
	 * <strong>Important:</strong> Inspect NominationLocalServiceImpl for overloaded versions of the method. If provided, use these entry points to the API, as the implementation logic may require the additional parameters defined there.
	 * </p>
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination that was removed
	 * @throws PortalException if a nomination with the primary key could not be found
	 */
	@Override
	public com.hrportal.event.nomination.service.model.Nomination
			deleteNomination(long nominationId)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _nominationLocalService.deleteNomination(nominationId);
	}

	/**
	 * Deletes the nomination from the database. Also notifies the appropriate model listeners.
	 *
	 * <p>
	 * <strong>Important:</strong> Inspect NominationLocalServiceImpl for overloaded versions of the method. If provided, use these entry points to the API, as the implementation logic may require the additional parameters defined there.
	 * </p>
	 *
	 * @param nomination the nomination
	 * @return the nomination that was removed
	 */
	@Override
	public com.hrportal.event.nomination.service.model.Nomination
		deleteNomination(
			com.hrportal.event.nomination.service.model.Nomination nomination) {

		return _nominationLocalService.deleteNomination(nomination);
	}

	/**
	 * @throws PortalException
	 */
	@Override
	public com.liferay.portal.kernel.model.PersistedModel deletePersistedModel(
			com.liferay.portal.kernel.model.PersistedModel persistedModel)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _nominationLocalService.deletePersistedModel(persistedModel);
	}

	@Override
	public <T> T dslQuery(com.liferay.petra.sql.dsl.query.DSLQuery dslQuery) {
		return _nominationLocalService.dslQuery(dslQuery);
	}

	@Override
	public int dslQueryCount(
		com.liferay.petra.sql.dsl.query.DSLQuery dslQuery) {

		return _nominationLocalService.dslQueryCount(dslQuery);
	}

	@Override
	public com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery() {
		return _nominationLocalService.dynamicQuery();
	}

	/**
	 * Performs a dynamic query on the database and returns the matching rows.
	 *
	 * @param dynamicQuery the dynamic query
	 * @return the matching rows
	 */
	@Override
	public <T> java.util.List<T> dynamicQuery(
		com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery) {

		return _nominationLocalService.dynamicQuery(dynamicQuery);
	}

	/**
	 * Performs a dynamic query on the database and returns a range of the matching rows.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>com.liferay.portal.kernel.dao.orm.QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>com.hrportal.event.nomination.service.model.impl.NominationModelImpl</code>.
	 * </p>
	 *
	 * @param dynamicQuery the dynamic query
	 * @param start the lower bound of the range of model instances
	 * @param end the upper bound of the range of model instances (not inclusive)
	 * @return the range of matching rows
	 */
	@Override
	public <T> java.util.List<T> dynamicQuery(
		com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery, int start,
		int end) {

		return _nominationLocalService.dynamicQuery(dynamicQuery, start, end);
	}

	/**
	 * Performs a dynamic query on the database and returns an ordered range of the matching rows.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>com.liferay.portal.kernel.dao.orm.QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>com.hrportal.event.nomination.service.model.impl.NominationModelImpl</code>.
	 * </p>
	 *
	 * @param dynamicQuery the dynamic query
	 * @param start the lower bound of the range of model instances
	 * @param end the upper bound of the range of model instances (not inclusive)
	 * @param orderByComparator the comparator to order the results by (optionally <code>null</code>)
	 * @return the ordered range of matching rows
	 */
	@Override
	public <T> java.util.List<T> dynamicQuery(
		com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery, int start,
		int end,
		com.liferay.portal.kernel.util.OrderByComparator<T> orderByComparator) {

		return _nominationLocalService.dynamicQuery(
			dynamicQuery, start, end, orderByComparator);
	}

	/**
	 * Returns the number of rows matching the dynamic query.
	 *
	 * @param dynamicQuery the dynamic query
	 * @return the number of rows matching the dynamic query
	 */
	@Override
	public long dynamicQueryCount(
		com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery) {

		return _nominationLocalService.dynamicQueryCount(dynamicQuery);
	}

	/**
	 * Returns the number of rows matching the dynamic query.
	 *
	 * @param dynamicQuery the dynamic query
	 * @param projection the projection to apply to the query
	 * @return the number of rows matching the dynamic query
	 */
	@Override
	public long dynamicQueryCount(
		com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery,
		com.liferay.portal.kernel.dao.orm.Projection projection) {

		return _nominationLocalService.dynamicQueryCount(
			dynamicQuery, projection);
	}

	@Override
	public com.hrportal.event.nomination.service.model.Nomination
		fetchNomination(long nominationId) {

		return _nominationLocalService.fetchNomination(nominationId);
	}

	@Override
	public com.liferay.portal.kernel.dao.orm.ActionableDynamicQuery
		getActionableDynamicQuery() {

		return _nominationLocalService.getActionableDynamicQuery();
	}

	@Override
	public com.liferay.portal.kernel.dao.orm.IndexableActionableDynamicQuery
		getIndexableActionableDynamicQuery() {

		return _nominationLocalService.getIndexableActionableDynamicQuery();
	}

	/**
	 * Returns the nomination with the primary key.
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination
	 * @throws PortalException if a nomination with the primary key could not be found
	 */
	@Override
	public com.hrportal.event.nomination.service.model.Nomination getNomination(
			long nominationId)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _nominationLocalService.getNomination(nominationId);
	}

	/**
	 * Returns a range of all the nominations.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>com.liferay.portal.kernel.dao.orm.QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>com.hrportal.event.nomination.service.model.impl.NominationModelImpl</code>.
	 * </p>
	 *
	 * @param start the lower bound of the range of nominations
	 * @param end the upper bound of the range of nominations (not inclusive)
	 * @return the range of nominations
	 */
	@Override
	public java.util.List
		<com.hrportal.event.nomination.service.model.Nomination> getNominations(
			int start, int end) {

		return _nominationLocalService.getNominations(start, end);
	}

	/**
	 * Returns the number of nominations.
	 *
	 * @return the number of nominations
	 */
	@Override
	public int getNominationsCount() {
		return _nominationLocalService.getNominationsCount();
	}

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	@Override
	public String getOSGiServiceIdentifier() {
		return _nominationLocalService.getOSGiServiceIdentifier();
	}

	/**
	 * @throws PortalException
	 */
	@Override
	public com.liferay.portal.kernel.model.PersistedModel getPersistedModel(
			java.io.Serializable primaryKeyObj)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _nominationLocalService.getPersistedModel(primaryKeyObj);
	}

	/**
	 * Updates the nomination in the database or adds it if it does not yet exist. Also notifies the appropriate model listeners.
	 *
	 * <p>
	 * <strong>Important:</strong> Inspect NominationLocalServiceImpl for overloaded versions of the method. If provided, use these entry points to the API, as the implementation logic may require the additional parameters defined there.
	 * </p>
	 *
	 * @param nomination the nomination
	 * @return the nomination that was updated
	 */
	@Override
	public com.hrportal.event.nomination.service.model.Nomination
		updateNomination(
			com.hrportal.event.nomination.service.model.Nomination nomination) {

		return _nominationLocalService.updateNomination(nomination);
	}

	@Override
	public BasePersistence<?> getBasePersistence() {
		return _nominationLocalService.getBasePersistence();
	}

	@Override
	public NominationLocalService getWrappedService() {
		return _nominationLocalService;
	}

	@Override
	public void setWrappedService(
		NominationLocalService nominationLocalService) {

		_nominationLocalService = nominationLocalService;
	}

	private NominationLocalService _nominationLocalService;

}