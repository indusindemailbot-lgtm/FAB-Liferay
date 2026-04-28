/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.hrportal.event.nomination.service.service.persistence;

import com.hrportal.event.nomination.service.exception.NoSuchNominationException;
import com.hrportal.event.nomination.service.model.Nomination;

import com.liferay.portal.kernel.service.persistence.BasePersistence;

import org.osgi.annotation.versioning.ProviderType;

/**
 * The persistence interface for the nomination service.
 *
 * <p>
 * Caching information and settings can be found in <code>portal.properties</code>
 * </p>
 *
 * @author Brian Wing Shun Chan
 * @see NominationUtil
 * @generated
 */
@ProviderType
public interface NominationPersistence extends BasePersistence<Nomination> {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify or reference this interface directly. Always use {@link NominationUtil} to access the nomination persistence. Modify <code>service.xml</code> and rerun ServiceBuilder to regenerate this interface.
	 */

	/**
	 * Returns all the nominations where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @return the matching nominations
	 */
	public java.util.List<Nomination> findByEventName(String eventName);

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
	public java.util.List<Nomination> findByEventName(
		String eventName, int start, int end);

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
	public java.util.List<Nomination> findByEventName(
		String eventName, int start, int end,
		com.liferay.portal.kernel.util.OrderByComparator<Nomination>
			orderByComparator);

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
	public java.util.List<Nomination> findByEventName(
		String eventName, int start, int end,
		com.liferay.portal.kernel.util.OrderByComparator<Nomination>
			orderByComparator,
		boolean useFinderCache);

	/**
	 * Returns the first nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	public Nomination findByEventName_First(
			String eventName,
			com.liferay.portal.kernel.util.OrderByComparator<Nomination>
				orderByComparator)
		throws NoSuchNominationException;

	/**
	 * Returns the first nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	public Nomination fetchByEventName_First(
		String eventName,
		com.liferay.portal.kernel.util.OrderByComparator<Nomination>
			orderByComparator);

	/**
	 * Returns the last nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	public Nomination findByEventName_Last(
			String eventName,
			com.liferay.portal.kernel.util.OrderByComparator<Nomination>
				orderByComparator)
		throws NoSuchNominationException;

	/**
	 * Returns the last nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	public Nomination fetchByEventName_Last(
		String eventName,
		com.liferay.portal.kernel.util.OrderByComparator<Nomination>
			orderByComparator);

	/**
	 * Returns the nominations before and after the current nomination in the ordered set where eventName = &#63;.
	 *
	 * @param nominationId the primary key of the current nomination
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the previous, current, and next nomination
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	public Nomination[] findByEventName_PrevAndNext(
			long nominationId, String eventName,
			com.liferay.portal.kernel.util.OrderByComparator<Nomination>
				orderByComparator)
		throws NoSuchNominationException;

	/**
	 * Removes all the nominations where eventName = &#63; from the database.
	 *
	 * @param eventName the event name
	 */
	public void removeByEventName(String eventName);

	/**
	 * Returns the number of nominations where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @return the number of matching nominations
	 */
	public int countByEventName(String eventName);

	/**
	 * Returns all the nominations where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @return the matching nominations
	 */
	public java.util.List<Nomination> findByNominatorUser(long nominatorUserId);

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
	public java.util.List<Nomination> findByNominatorUser(
		long nominatorUserId, int start, int end);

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
	public java.util.List<Nomination> findByNominatorUser(
		long nominatorUserId, int start, int end,
		com.liferay.portal.kernel.util.OrderByComparator<Nomination>
			orderByComparator);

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
	public java.util.List<Nomination> findByNominatorUser(
		long nominatorUserId, int start, int end,
		com.liferay.portal.kernel.util.OrderByComparator<Nomination>
			orderByComparator,
		boolean useFinderCache);

	/**
	 * Returns the first nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	public Nomination findByNominatorUser_First(
			long nominatorUserId,
			com.liferay.portal.kernel.util.OrderByComparator<Nomination>
				orderByComparator)
		throws NoSuchNominationException;

	/**
	 * Returns the first nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	public Nomination fetchByNominatorUser_First(
		long nominatorUserId,
		com.liferay.portal.kernel.util.OrderByComparator<Nomination>
			orderByComparator);

	/**
	 * Returns the last nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	public Nomination findByNominatorUser_Last(
			long nominatorUserId,
			com.liferay.portal.kernel.util.OrderByComparator<Nomination>
				orderByComparator)
		throws NoSuchNominationException;

	/**
	 * Returns the last nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	public Nomination fetchByNominatorUser_Last(
		long nominatorUserId,
		com.liferay.portal.kernel.util.OrderByComparator<Nomination>
			orderByComparator);

	/**
	 * Returns the nominations before and after the current nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominationId the primary key of the current nomination
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the previous, current, and next nomination
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	public Nomination[] findByNominatorUser_PrevAndNext(
			long nominationId, long nominatorUserId,
			com.liferay.portal.kernel.util.OrderByComparator<Nomination>
				orderByComparator)
		throws NoSuchNominationException;

	/**
	 * Removes all the nominations where nominatorUserId = &#63; from the database.
	 *
	 * @param nominatorUserId the nominator user ID
	 */
	public void removeByNominatorUser(long nominatorUserId);

	/**
	 * Returns the number of nominations where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @return the number of matching nominations
	 */
	public int countByNominatorUser(long nominatorUserId);

	/**
	 * Caches the nomination in the entity cache if it is enabled.
	 *
	 * @param nomination the nomination
	 */
	public void cacheResult(Nomination nomination);

	/**
	 * Caches the nominations in the entity cache if it is enabled.
	 *
	 * @param nominations the nominations
	 */
	public void cacheResult(java.util.List<Nomination> nominations);

	/**
	 * Creates a new nomination with the primary key. Does not add the nomination to the database.
	 *
	 * @param nominationId the primary key for the new nomination
	 * @return the new nomination
	 */
	public Nomination create(long nominationId);

	/**
	 * Removes the nomination with the primary key from the database. Also notifies the appropriate model listeners.
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination that was removed
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	public Nomination remove(long nominationId)
		throws NoSuchNominationException;

	public Nomination updateImpl(Nomination nomination);

	/**
	 * Returns the nomination with the primary key or throws a <code>NoSuchNominationException</code> if it could not be found.
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	public Nomination findByPrimaryKey(long nominationId)
		throws NoSuchNominationException;

	/**
	 * Returns the nomination with the primary key or returns <code>null</code> if it could not be found.
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination, or <code>null</code> if a nomination with the primary key could not be found
	 */
	public Nomination fetchByPrimaryKey(long nominationId);

	/**
	 * Returns all the nominations.
	 *
	 * @return the nominations
	 */
	public java.util.List<Nomination> findAll();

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
	public java.util.List<Nomination> findAll(int start, int end);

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
	public java.util.List<Nomination> findAll(
		int start, int end,
		com.liferay.portal.kernel.util.OrderByComparator<Nomination>
			orderByComparator);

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
	public java.util.List<Nomination> findAll(
		int start, int end,
		com.liferay.portal.kernel.util.OrderByComparator<Nomination>
			orderByComparator,
		boolean useFinderCache);

	/**
	 * Removes all the nominations from the database.
	 */
	public void removeAll();

	/**
	 * Returns the number of nominations.
	 *
	 * @return the number of nominations
	 */
	public int countAll();

}