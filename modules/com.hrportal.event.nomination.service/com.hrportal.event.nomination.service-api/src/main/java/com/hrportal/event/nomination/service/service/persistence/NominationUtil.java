/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.hrportal.event.nomination.service.service.persistence;

import com.hrportal.event.nomination.service.model.Nomination;

import com.liferay.portal.kernel.dao.orm.DynamicQuery;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.OrderByComparator;

import java.io.Serializable;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The persistence utility for the nomination service. This utility wraps <code>com.hrportal.event.nomination.service.service.persistence.impl.NominationPersistenceImpl</code> and provides direct access to the database for CRUD operations. This utility should only be used by the service layer, as it must operate within a transaction. Never access this utility in a JSP, controller, model, or other front-end class.
 *
 * <p>
 * Caching information and settings can be found in <code>portal.properties</code>
 * </p>
 *
 * @author Brian Wing Shun Chan
 * @see NominationPersistence
 * @generated
 */
public class NominationUtil {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this class directly. Modify <code>service.xml</code> and rerun ServiceBuilder to regenerate this class.
	 */

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#clearCache()
	 */
	public static void clearCache() {
		getPersistence().clearCache();
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#clearCache(com.liferay.portal.kernel.model.BaseModel)
	 */
	public static void clearCache(Nomination nomination) {
		getPersistence().clearCache(nomination);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#countWithDynamicQuery(DynamicQuery)
	 */
	public static long countWithDynamicQuery(DynamicQuery dynamicQuery) {
		return getPersistence().countWithDynamicQuery(dynamicQuery);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#fetchByPrimaryKeys(Set)
	 */
	public static Map<Serializable, Nomination> fetchByPrimaryKeys(
		Set<Serializable> primaryKeys) {

		return getPersistence().fetchByPrimaryKeys(primaryKeys);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#findWithDynamicQuery(DynamicQuery)
	 */
	public static List<Nomination> findWithDynamicQuery(
		DynamicQuery dynamicQuery) {

		return getPersistence().findWithDynamicQuery(dynamicQuery);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#findWithDynamicQuery(DynamicQuery, int, int)
	 */
	public static List<Nomination> findWithDynamicQuery(
		DynamicQuery dynamicQuery, int start, int end) {

		return getPersistence().findWithDynamicQuery(dynamicQuery, start, end);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#findWithDynamicQuery(DynamicQuery, int, int, OrderByComparator)
	 */
	public static List<Nomination> findWithDynamicQuery(
		DynamicQuery dynamicQuery, int start, int end,
		OrderByComparator<Nomination> orderByComparator) {

		return getPersistence().findWithDynamicQuery(
			dynamicQuery, start, end, orderByComparator);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#update(com.liferay.portal.kernel.model.BaseModel)
	 */
	public static Nomination update(Nomination nomination) {
		return getPersistence().update(nomination);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#update(com.liferay.portal.kernel.model.BaseModel, ServiceContext)
	 */
	public static Nomination update(
		Nomination nomination, ServiceContext serviceContext) {

		return getPersistence().update(nomination, serviceContext);
	}

	/**
	 * Returns all the nominations where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @return the matching nominations
	 */
	public static List<Nomination> findByEventName(String eventName) {
		return getPersistence().findByEventName(eventName);
	}

	/**
	 * Returns a range of all the nominations where eventName = &#63;.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>NominationModelImpl</code>.
	 * </p>
	 *
	 * @param eventName the event name
	 * @param start the lower bound of the range of nominations
	 * @param end the upper bound of the range of nominations (not inclusive)
	 * @return the range of matching nominations
	 */
	public static List<Nomination> findByEventName(
		String eventName, int start, int end) {

		return getPersistence().findByEventName(eventName, start, end);
	}

	/**
	 * Returns an ordered range of all the nominations where eventName = &#63;.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>NominationModelImpl</code>.
	 * </p>
	 *
	 * @param eventName the event name
	 * @param start the lower bound of the range of nominations
	 * @param end the upper bound of the range of nominations (not inclusive)
	 * @param orderByComparator the comparator to order the results by (optionally <code>null</code>)
	 * @return the ordered range of matching nominations
	 */
	public static List<Nomination> findByEventName(
		String eventName, int start, int end,
		OrderByComparator<Nomination> orderByComparator) {

		return getPersistence().findByEventName(
			eventName, start, end, orderByComparator);
	}

	/**
	 * Returns an ordered range of all the nominations where eventName = &#63;.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>NominationModelImpl</code>.
	 * </p>
	 *
	 * @param eventName the event name
	 * @param start the lower bound of the range of nominations
	 * @param end the upper bound of the range of nominations (not inclusive)
	 * @param orderByComparator the comparator to order the results by (optionally <code>null</code>)
	 * @param useFinderCache whether to use the finder cache
	 * @return the ordered range of matching nominations
	 */
	public static List<Nomination> findByEventName(
		String eventName, int start, int end,
		OrderByComparator<Nomination> orderByComparator,
		boolean useFinderCache) {

		return getPersistence().findByEventName(
			eventName, start, end, orderByComparator, useFinderCache);
	}

	/**
	 * Returns the first nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	public static Nomination findByEventName_First(
			String eventName, OrderByComparator<Nomination> orderByComparator)
		throws com.hrportal.event.nomination.service.exception.
			NoSuchNominationException {

		return getPersistence().findByEventName_First(
			eventName, orderByComparator);
	}

	/**
	 * Returns the first nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	public static Nomination fetchByEventName_First(
		String eventName, OrderByComparator<Nomination> orderByComparator) {

		return getPersistence().fetchByEventName_First(
			eventName, orderByComparator);
	}

	/**
	 * Returns the last nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	public static Nomination findByEventName_Last(
			String eventName, OrderByComparator<Nomination> orderByComparator)
		throws com.hrportal.event.nomination.service.exception.
			NoSuchNominationException {

		return getPersistence().findByEventName_Last(
			eventName, orderByComparator);
	}

	/**
	 * Returns the last nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	public static Nomination fetchByEventName_Last(
		String eventName, OrderByComparator<Nomination> orderByComparator) {

		return getPersistence().fetchByEventName_Last(
			eventName, orderByComparator);
	}

	/**
	 * Returns the nominations before and after the current nomination in the ordered set where eventName = &#63;.
	 *
	 * @param nominationId the primary key of the current nomination
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the previous, current, and next nomination
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	public static Nomination[] findByEventName_PrevAndNext(
			long nominationId, String eventName,
			OrderByComparator<Nomination> orderByComparator)
		throws com.hrportal.event.nomination.service.exception.
			NoSuchNominationException {

		return getPersistence().findByEventName_PrevAndNext(
			nominationId, eventName, orderByComparator);
	}

	/**
	 * Removes all the nominations where eventName = &#63; from the database.
	 *
	 * @param eventName the event name
	 */
	public static void removeByEventName(String eventName) {
		getPersistence().removeByEventName(eventName);
	}

	/**
	 * Returns the number of nominations where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @return the number of matching nominations
	 */
	public static int countByEventName(String eventName) {
		return getPersistence().countByEventName(eventName);
	}

	/**
	 * Returns all the nominations where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @return the matching nominations
	 */
	public static List<Nomination> findByNominatorUser(long nominatorUserId) {
		return getPersistence().findByNominatorUser(nominatorUserId);
	}

	/**
	 * Returns a range of all the nominations where nominatorUserId = &#63;.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>NominationModelImpl</code>.
	 * </p>
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param start the lower bound of the range of nominations
	 * @param end the upper bound of the range of nominations (not inclusive)
	 * @return the range of matching nominations
	 */
	public static List<Nomination> findByNominatorUser(
		long nominatorUserId, int start, int end) {

		return getPersistence().findByNominatorUser(
			nominatorUserId, start, end);
	}

	/**
	 * Returns an ordered range of all the nominations where nominatorUserId = &#63;.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>NominationModelImpl</code>.
	 * </p>
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param start the lower bound of the range of nominations
	 * @param end the upper bound of the range of nominations (not inclusive)
	 * @param orderByComparator the comparator to order the results by (optionally <code>null</code>)
	 * @return the ordered range of matching nominations
	 */
	public static List<Nomination> findByNominatorUser(
		long nominatorUserId, int start, int end,
		OrderByComparator<Nomination> orderByComparator) {

		return getPersistence().findByNominatorUser(
			nominatorUserId, start, end, orderByComparator);
	}

	/**
	 * Returns an ordered range of all the nominations where nominatorUserId = &#63;.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>NominationModelImpl</code>.
	 * </p>
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param start the lower bound of the range of nominations
	 * @param end the upper bound of the range of nominations (not inclusive)
	 * @param orderByComparator the comparator to order the results by (optionally <code>null</code>)
	 * @param useFinderCache whether to use the finder cache
	 * @return the ordered range of matching nominations
	 */
	public static List<Nomination> findByNominatorUser(
		long nominatorUserId, int start, int end,
		OrderByComparator<Nomination> orderByComparator,
		boolean useFinderCache) {

		return getPersistence().findByNominatorUser(
			nominatorUserId, start, end, orderByComparator, useFinderCache);
	}

	/**
	 * Returns the first nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	public static Nomination findByNominatorUser_First(
			long nominatorUserId,
			OrderByComparator<Nomination> orderByComparator)
		throws com.hrportal.event.nomination.service.exception.
			NoSuchNominationException {

		return getPersistence().findByNominatorUser_First(
			nominatorUserId, orderByComparator);
	}

	/**
	 * Returns the first nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	public static Nomination fetchByNominatorUser_First(
		long nominatorUserId, OrderByComparator<Nomination> orderByComparator) {

		return getPersistence().fetchByNominatorUser_First(
			nominatorUserId, orderByComparator);
	}

	/**
	 * Returns the last nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	public static Nomination findByNominatorUser_Last(
			long nominatorUserId,
			OrderByComparator<Nomination> orderByComparator)
		throws com.hrportal.event.nomination.service.exception.
			NoSuchNominationException {

		return getPersistence().findByNominatorUser_Last(
			nominatorUserId, orderByComparator);
	}

	/**
	 * Returns the last nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	public static Nomination fetchByNominatorUser_Last(
		long nominatorUserId, OrderByComparator<Nomination> orderByComparator) {

		return getPersistence().fetchByNominatorUser_Last(
			nominatorUserId, orderByComparator);
	}

	/**
	 * Returns the nominations before and after the current nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominationId the primary key of the current nomination
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the previous, current, and next nomination
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	public static Nomination[] findByNominatorUser_PrevAndNext(
			long nominationId, long nominatorUserId,
			OrderByComparator<Nomination> orderByComparator)
		throws com.hrportal.event.nomination.service.exception.
			NoSuchNominationException {

		return getPersistence().findByNominatorUser_PrevAndNext(
			nominationId, nominatorUserId, orderByComparator);
	}

	/**
	 * Removes all the nominations where nominatorUserId = &#63; from the database.
	 *
	 * @param nominatorUserId the nominator user ID
	 */
	public static void removeByNominatorUser(long nominatorUserId) {
		getPersistence().removeByNominatorUser(nominatorUserId);
	}

	/**
	 * Returns the number of nominations where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @return the number of matching nominations
	 */
	public static int countByNominatorUser(long nominatorUserId) {
		return getPersistence().countByNominatorUser(nominatorUserId);
	}

	/**
	 * Caches the nomination in the entity cache if it is enabled.
	 *
	 * @param nomination the nomination
	 */
	public static void cacheResult(Nomination nomination) {
		getPersistence().cacheResult(nomination);
	}

	/**
	 * Caches the nominations in the entity cache if it is enabled.
	 *
	 * @param nominations the nominations
	 */
	public static void cacheResult(List<Nomination> nominations) {
		getPersistence().cacheResult(nominations);
	}

	/**
	 * Creates a new nomination with the primary key. Does not add the nomination to the database.
	 *
	 * @param nominationId the primary key for the new nomination
	 * @return the new nomination
	 */
	public static Nomination create(long nominationId) {
		return getPersistence().create(nominationId);
	}

	/**
	 * Removes the nomination with the primary key from the database. Also notifies the appropriate model listeners.
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination that was removed
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	public static Nomination remove(long nominationId)
		throws com.hrportal.event.nomination.service.exception.
			NoSuchNominationException {

		return getPersistence().remove(nominationId);
	}

	public static Nomination updateImpl(Nomination nomination) {
		return getPersistence().updateImpl(nomination);
	}

	/**
	 * Returns the nomination with the primary key or throws a <code>NoSuchNominationException</code> if it could not be found.
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	public static Nomination findByPrimaryKey(long nominationId)
		throws com.hrportal.event.nomination.service.exception.
			NoSuchNominationException {

		return getPersistence().findByPrimaryKey(nominationId);
	}

	/**
	 * Returns the nomination with the primary key or returns <code>null</code> if it could not be found.
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination, or <code>null</code> if a nomination with the primary key could not be found
	 */
	public static Nomination fetchByPrimaryKey(long nominationId) {
		return getPersistence().fetchByPrimaryKey(nominationId);
	}

	/**
	 * Returns all the nominations.
	 *
	 * @return the nominations
	 */
	public static List<Nomination> findAll() {
		return getPersistence().findAll();
	}

	/**
	 * Returns a range of all the nominations.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>NominationModelImpl</code>.
	 * </p>
	 *
	 * @param start the lower bound of the range of nominations
	 * @param end the upper bound of the range of nominations (not inclusive)
	 * @return the range of nominations
	 */
	public static List<Nomination> findAll(int start, int end) {
		return getPersistence().findAll(start, end);
	}

	/**
	 * Returns an ordered range of all the nominations.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>NominationModelImpl</code>.
	 * </p>
	 *
	 * @param start the lower bound of the range of nominations
	 * @param end the upper bound of the range of nominations (not inclusive)
	 * @param orderByComparator the comparator to order the results by (optionally <code>null</code>)
	 * @return the ordered range of nominations
	 */
	public static List<Nomination> findAll(
		int start, int end, OrderByComparator<Nomination> orderByComparator) {

		return getPersistence().findAll(start, end, orderByComparator);
	}

	/**
	 * Returns an ordered range of all the nominations.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>NominationModelImpl</code>.
	 * </p>
	 *
	 * @param start the lower bound of the range of nominations
	 * @param end the upper bound of the range of nominations (not inclusive)
	 * @param orderByComparator the comparator to order the results by (optionally <code>null</code>)
	 * @param useFinderCache whether to use the finder cache
	 * @return the ordered range of nominations
	 */
	public static List<Nomination> findAll(
		int start, int end, OrderByComparator<Nomination> orderByComparator,
		boolean useFinderCache) {

		return getPersistence().findAll(
			start, end, orderByComparator, useFinderCache);
	}

	/**
	 * Removes all the nominations from the database.
	 */
	public static void removeAll() {
		getPersistence().removeAll();
	}

	/**
	 * Returns the number of nominations.
	 *
	 * @return the number of nominations
	 */
	public static int countAll() {
		return getPersistence().countAll();
	}

	public static NominationPersistence getPersistence() {
		return _persistence;
	}

	public static void setPersistence(NominationPersistence persistence) {
		_persistence = persistence;
	}

	private static volatile NominationPersistence _persistence;

}