/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.hrportal.event.nomination.service.service.persistence.impl;

import com.hrportal.event.nomination.service.exception.NoSuchNominationException;
import com.hrportal.event.nomination.service.model.Nomination;
import com.hrportal.event.nomination.service.model.NominationTable;
import com.hrportal.event.nomination.service.model.impl.NominationImpl;
import com.hrportal.event.nomination.service.model.impl.NominationModelImpl;
import com.hrportal.event.nomination.service.service.persistence.NominationPersistence;
import com.hrportal.event.nomination.service.service.persistence.NominationUtil;
import com.hrportal.event.nomination.service.service.persistence.impl.constants.EVENTPersistenceConstants;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.configuration.Configuration;
import com.liferay.portal.kernel.dao.orm.EntityCache;
import com.liferay.portal.kernel.dao.orm.FinderCache;
import com.liferay.portal.kernel.dao.orm.FinderPath;
import com.liferay.portal.kernel.dao.orm.Query;
import com.liferay.portal.kernel.dao.orm.QueryPos;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.dao.orm.Session;
import com.liferay.portal.kernel.dao.orm.SessionFactory;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;
import com.liferay.portal.kernel.service.persistence.impl.BasePersistenceImpl;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.OrderByComparator;
import com.liferay.portal.kernel.util.PropsKeys;
import com.liferay.portal.kernel.util.PropsUtil;
import com.liferay.portal.kernel.util.ProxyUtil;

import java.io.Serializable;

import java.lang.reflect.InvocationHandler;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.sql.DataSource;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

/**
 * The persistence implementation for the nomination service.
 *
 * <p>
 * Caching information and settings can be found in <code>portal.properties</code>
 * </p>
 *
 * @author Brian Wing Shun Chan
 * @generated
 */
@Component(service = NominationPersistence.class)
public class NominationPersistenceImpl
	extends BasePersistenceImpl<Nomination> implements NominationPersistence {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify or reference this class directly. Always use <code>NominationUtil</code> to access the nomination persistence. Modify <code>service.xml</code> and rerun ServiceBuilder to regenerate this class.
	 */
	public static final String FINDER_CLASS_NAME_ENTITY =
		NominationImpl.class.getName();

	public static final String FINDER_CLASS_NAME_LIST_WITH_PAGINATION =
		FINDER_CLASS_NAME_ENTITY + ".List1";

	public static final String FINDER_CLASS_NAME_LIST_WITHOUT_PAGINATION =
		FINDER_CLASS_NAME_ENTITY + ".List2";

	private FinderPath _finderPathWithPaginationFindAll;
	private FinderPath _finderPathWithoutPaginationFindAll;
	private FinderPath _finderPathCountAll;
	private FinderPath _finderPathWithPaginationFindByEventName;
	private FinderPath _finderPathWithoutPaginationFindByEventName;
	private FinderPath _finderPathCountByEventName;

	/**
	 * Returns all the nominations where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @return the matching nominations
	 */
	@Override
	public List<Nomination> findByEventName(String eventName) {
		return findByEventName(
			eventName, QueryUtil.ALL_POS, QueryUtil.ALL_POS, null);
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
	@Override
	public List<Nomination> findByEventName(
		String eventName, int start, int end) {

		return findByEventName(eventName, start, end, null);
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
	@Override
	public List<Nomination> findByEventName(
		String eventName, int start, int end,
		OrderByComparator<Nomination> orderByComparator) {

		return findByEventName(eventName, start, end, orderByComparator, true);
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
	@Override
	public List<Nomination> findByEventName(
		String eventName, int start, int end,
		OrderByComparator<Nomination> orderByComparator,
		boolean useFinderCache) {

		eventName = Objects.toString(eventName, "");

		FinderPath finderPath = null;
		Object[] finderArgs = null;

		if ((start == QueryUtil.ALL_POS) && (end == QueryUtil.ALL_POS) &&
			(orderByComparator == null)) {

			if (useFinderCache) {
				finderPath = _finderPathWithoutPaginationFindByEventName;
				finderArgs = new Object[] {eventName};
			}
		}
		else if (useFinderCache) {
			finderPath = _finderPathWithPaginationFindByEventName;
			finderArgs = new Object[] {
				eventName, start, end, orderByComparator
			};
		}

		List<Nomination> list = null;

		if (useFinderCache) {
			list = (List<Nomination>)finderCache.getResult(
				finderPath, finderArgs, this);

			if ((list != null) && !list.isEmpty()) {
				for (Nomination nomination : list) {
					if (!eventName.equals(nomination.getEventName())) {
						list = null;

						break;
					}
				}
			}
		}

		if (list == null) {
			StringBundler sb = null;

			if (orderByComparator != null) {
				sb = new StringBundler(
					3 + (orderByComparator.getOrderByFields().length * 2));
			}
			else {
				sb = new StringBundler(3);
			}

			sb.append(_SQL_SELECT_NOMINATION_WHERE);

			boolean bindEventName = false;

			if (eventName.isEmpty()) {
				sb.append(_FINDER_COLUMN_EVENTNAME_EVENTNAME_3);
			}
			else {
				bindEventName = true;

				sb.append(_FINDER_COLUMN_EVENTNAME_EVENTNAME_2);
			}

			if (orderByComparator != null) {
				appendOrderByComparator(
					sb, _ORDER_BY_ENTITY_ALIAS, orderByComparator);
			}
			else {
				sb.append(NominationModelImpl.ORDER_BY_JPQL);
			}

			String sql = sb.toString();

			Session session = null;

			try {
				session = openSession();

				Query query = session.createQuery(sql);

				QueryPos queryPos = QueryPos.getInstance(query);

				if (bindEventName) {
					queryPos.add(eventName);
				}

				list = (List<Nomination>)QueryUtil.list(
					query, getDialect(), start, end);

				cacheResult(list);

				if (useFinderCache) {
					finderCache.putResult(finderPath, finderArgs, list);
				}
			}
			catch (Exception exception) {
				throw processException(exception);
			}
			finally {
				closeSession(session);
			}
		}

		return list;
	}

	/**
	 * Returns the first nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	@Override
	public Nomination findByEventName_First(
			String eventName, OrderByComparator<Nomination> orderByComparator)
		throws NoSuchNominationException {

		Nomination nomination = fetchByEventName_First(
			eventName, orderByComparator);

		if (nomination != null) {
			return nomination;
		}

		StringBundler sb = new StringBundler(4);

		sb.append(_NO_SUCH_ENTITY_WITH_KEY);

		sb.append("eventName=");
		sb.append(eventName);

		sb.append("}");

		throw new NoSuchNominationException(sb.toString());
	}

	/**
	 * Returns the first nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	@Override
	public Nomination fetchByEventName_First(
		String eventName, OrderByComparator<Nomination> orderByComparator) {

		List<Nomination> list = findByEventName(
			eventName, 0, 1, orderByComparator);

		if (!list.isEmpty()) {
			return list.get(0);
		}

		return null;
	}

	/**
	 * Returns the last nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	@Override
	public Nomination findByEventName_Last(
			String eventName, OrderByComparator<Nomination> orderByComparator)
		throws NoSuchNominationException {

		Nomination nomination = fetchByEventName_Last(
			eventName, orderByComparator);

		if (nomination != null) {
			return nomination;
		}

		StringBundler sb = new StringBundler(4);

		sb.append(_NO_SUCH_ENTITY_WITH_KEY);

		sb.append("eventName=");
		sb.append(eventName);

		sb.append("}");

		throw new NoSuchNominationException(sb.toString());
	}

	/**
	 * Returns the last nomination in the ordered set where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	@Override
	public Nomination fetchByEventName_Last(
		String eventName, OrderByComparator<Nomination> orderByComparator) {

		int count = countByEventName(eventName);

		if (count == 0) {
			return null;
		}

		List<Nomination> list = findByEventName(
			eventName, count - 1, count, orderByComparator);

		if (!list.isEmpty()) {
			return list.get(0);
		}

		return null;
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
	@Override
	public Nomination[] findByEventName_PrevAndNext(
			long nominationId, String eventName,
			OrderByComparator<Nomination> orderByComparator)
		throws NoSuchNominationException {

		eventName = Objects.toString(eventName, "");

		Nomination nomination = findByPrimaryKey(nominationId);

		Session session = null;

		try {
			session = openSession();

			Nomination[] array = new NominationImpl[3];

			array[0] = getByEventName_PrevAndNext(
				session, nomination, eventName, orderByComparator, true);

			array[1] = nomination;

			array[2] = getByEventName_PrevAndNext(
				session, nomination, eventName, orderByComparator, false);

			return array;
		}
		catch (Exception exception) {
			throw processException(exception);
		}
		finally {
			closeSession(session);
		}
	}

	protected Nomination getByEventName_PrevAndNext(
		Session session, Nomination nomination, String eventName,
		OrderByComparator<Nomination> orderByComparator, boolean previous) {

		StringBundler sb = null;

		if (orderByComparator != null) {
			sb = new StringBundler(
				4 + (orderByComparator.getOrderByConditionFields().length * 3) +
					(orderByComparator.getOrderByFields().length * 3));
		}
		else {
			sb = new StringBundler(3);
		}

		sb.append(_SQL_SELECT_NOMINATION_WHERE);

		boolean bindEventName = false;

		if (eventName.isEmpty()) {
			sb.append(_FINDER_COLUMN_EVENTNAME_EVENTNAME_3);
		}
		else {
			bindEventName = true;

			sb.append(_FINDER_COLUMN_EVENTNAME_EVENTNAME_2);
		}

		if (orderByComparator != null) {
			String[] orderByConditionFields =
				orderByComparator.getOrderByConditionFields();

			if (orderByConditionFields.length > 0) {
				sb.append(WHERE_AND);
			}

			for (int i = 0; i < orderByConditionFields.length; i++) {
				sb.append(_ORDER_BY_ENTITY_ALIAS);
				sb.append(orderByConditionFields[i]);

				if ((i + 1) < orderByConditionFields.length) {
					if (orderByComparator.isAscending() ^ previous) {
						sb.append(WHERE_GREATER_THAN_HAS_NEXT);
					}
					else {
						sb.append(WHERE_LESSER_THAN_HAS_NEXT);
					}
				}
				else {
					if (orderByComparator.isAscending() ^ previous) {
						sb.append(WHERE_GREATER_THAN);
					}
					else {
						sb.append(WHERE_LESSER_THAN);
					}
				}
			}

			sb.append(ORDER_BY_CLAUSE);

			String[] orderByFields = orderByComparator.getOrderByFields();

			for (int i = 0; i < orderByFields.length; i++) {
				sb.append(_ORDER_BY_ENTITY_ALIAS);
				sb.append(orderByFields[i]);

				if ((i + 1) < orderByFields.length) {
					if (orderByComparator.isAscending() ^ previous) {
						sb.append(ORDER_BY_ASC_HAS_NEXT);
					}
					else {
						sb.append(ORDER_BY_DESC_HAS_NEXT);
					}
				}
				else {
					if (orderByComparator.isAscending() ^ previous) {
						sb.append(ORDER_BY_ASC);
					}
					else {
						sb.append(ORDER_BY_DESC);
					}
				}
			}
		}
		else {
			sb.append(NominationModelImpl.ORDER_BY_JPQL);
		}

		String sql = sb.toString();

		Query query = session.createQuery(sql);

		query.setFirstResult(0);
		query.setMaxResults(2);

		QueryPos queryPos = QueryPos.getInstance(query);

		if (bindEventName) {
			queryPos.add(eventName);
		}

		if (orderByComparator != null) {
			for (Object orderByConditionValue :
					orderByComparator.getOrderByConditionValues(nomination)) {

				queryPos.add(orderByConditionValue);
			}
		}

		List<Nomination> list = query.list();

		if (list.size() == 2) {
			return list.get(1);
		}
		else {
			return null;
		}
	}

	/**
	 * Removes all the nominations where eventName = &#63; from the database.
	 *
	 * @param eventName the event name
	 */
	@Override
	public void removeByEventName(String eventName) {
		for (Nomination nomination :
				findByEventName(
					eventName, QueryUtil.ALL_POS, QueryUtil.ALL_POS, null)) {

			remove(nomination);
		}
	}

	/**
	 * Returns the number of nominations where eventName = &#63;.
	 *
	 * @param eventName the event name
	 * @return the number of matching nominations
	 */
	@Override
	public int countByEventName(String eventName) {
		eventName = Objects.toString(eventName, "");

		FinderPath finderPath = _finderPathCountByEventName;

		Object[] finderArgs = new Object[] {eventName};

		Long count = (Long)finderCache.getResult(finderPath, finderArgs, this);

		if (count == null) {
			StringBundler sb = new StringBundler(2);

			sb.append(_SQL_COUNT_NOMINATION_WHERE);

			boolean bindEventName = false;

			if (eventName.isEmpty()) {
				sb.append(_FINDER_COLUMN_EVENTNAME_EVENTNAME_3);
			}
			else {
				bindEventName = true;

				sb.append(_FINDER_COLUMN_EVENTNAME_EVENTNAME_2);
			}

			String sql = sb.toString();

			Session session = null;

			try {
				session = openSession();

				Query query = session.createQuery(sql);

				QueryPos queryPos = QueryPos.getInstance(query);

				if (bindEventName) {
					queryPos.add(eventName);
				}

				count = (Long)query.uniqueResult();

				finderCache.putResult(finderPath, finderArgs, count);
			}
			catch (Exception exception) {
				throw processException(exception);
			}
			finally {
				closeSession(session);
			}
		}

		return count.intValue();
	}

	private static final String _FINDER_COLUMN_EVENTNAME_EVENTNAME_2 =
		"nomination.eventName = ?";

	private static final String _FINDER_COLUMN_EVENTNAME_EVENTNAME_3 =
		"(nomination.eventName IS NULL OR nomination.eventName = '')";

	private FinderPath _finderPathWithPaginationFindByNominatorUser;
	private FinderPath _finderPathWithoutPaginationFindByNominatorUser;
	private FinderPath _finderPathCountByNominatorUser;

	/**
	 * Returns all the nominations where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @return the matching nominations
	 */
	@Override
	public List<Nomination> findByNominatorUser(long nominatorUserId) {
		return findByNominatorUser(
			nominatorUserId, QueryUtil.ALL_POS, QueryUtil.ALL_POS, null);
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
	@Override
	public List<Nomination> findByNominatorUser(
		long nominatorUserId, int start, int end) {

		return findByNominatorUser(nominatorUserId, start, end, null);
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
	@Override
	public List<Nomination> findByNominatorUser(
		long nominatorUserId, int start, int end,
		OrderByComparator<Nomination> orderByComparator) {

		return findByNominatorUser(
			nominatorUserId, start, end, orderByComparator, true);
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
	@Override
	public List<Nomination> findByNominatorUser(
		long nominatorUserId, int start, int end,
		OrderByComparator<Nomination> orderByComparator,
		boolean useFinderCache) {

		FinderPath finderPath = null;
		Object[] finderArgs = null;

		if ((start == QueryUtil.ALL_POS) && (end == QueryUtil.ALL_POS) &&
			(orderByComparator == null)) {

			if (useFinderCache) {
				finderPath = _finderPathWithoutPaginationFindByNominatorUser;
				finderArgs = new Object[] {nominatorUserId};
			}
		}
		else if (useFinderCache) {
			finderPath = _finderPathWithPaginationFindByNominatorUser;
			finderArgs = new Object[] {
				nominatorUserId, start, end, orderByComparator
			};
		}

		List<Nomination> list = null;

		if (useFinderCache) {
			list = (List<Nomination>)finderCache.getResult(
				finderPath, finderArgs, this);

			if ((list != null) && !list.isEmpty()) {
				for (Nomination nomination : list) {
					if (nominatorUserId != nomination.getNominatorUserId()) {
						list = null;

						break;
					}
				}
			}
		}

		if (list == null) {
			StringBundler sb = null;

			if (orderByComparator != null) {
				sb = new StringBundler(
					3 + (orderByComparator.getOrderByFields().length * 2));
			}
			else {
				sb = new StringBundler(3);
			}

			sb.append(_SQL_SELECT_NOMINATION_WHERE);

			sb.append(_FINDER_COLUMN_NOMINATORUSER_NOMINATORUSERID_2);

			if (orderByComparator != null) {
				appendOrderByComparator(
					sb, _ORDER_BY_ENTITY_ALIAS, orderByComparator);
			}
			else {
				sb.append(NominationModelImpl.ORDER_BY_JPQL);
			}

			String sql = sb.toString();

			Session session = null;

			try {
				session = openSession();

				Query query = session.createQuery(sql);

				QueryPos queryPos = QueryPos.getInstance(query);

				queryPos.add(nominatorUserId);

				list = (List<Nomination>)QueryUtil.list(
					query, getDialect(), start, end);

				cacheResult(list);

				if (useFinderCache) {
					finderCache.putResult(finderPath, finderArgs, list);
				}
			}
			catch (Exception exception) {
				throw processException(exception);
			}
			finally {
				closeSession(session);
			}
		}

		return list;
	}

	/**
	 * Returns the first nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	@Override
	public Nomination findByNominatorUser_First(
			long nominatorUserId,
			OrderByComparator<Nomination> orderByComparator)
		throws NoSuchNominationException {

		Nomination nomination = fetchByNominatorUser_First(
			nominatorUserId, orderByComparator);

		if (nomination != null) {
			return nomination;
		}

		StringBundler sb = new StringBundler(4);

		sb.append(_NO_SUCH_ENTITY_WITH_KEY);

		sb.append("nominatorUserId=");
		sb.append(nominatorUserId);

		sb.append("}");

		throw new NoSuchNominationException(sb.toString());
	}

	/**
	 * Returns the first nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the first matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	@Override
	public Nomination fetchByNominatorUser_First(
		long nominatorUserId, OrderByComparator<Nomination> orderByComparator) {

		List<Nomination> list = findByNominatorUser(
			nominatorUserId, 0, 1, orderByComparator);

		if (!list.isEmpty()) {
			return list.get(0);
		}

		return null;
	}

	/**
	 * Returns the last nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination
	 * @throws NoSuchNominationException if a matching nomination could not be found
	 */
	@Override
	public Nomination findByNominatorUser_Last(
			long nominatorUserId,
			OrderByComparator<Nomination> orderByComparator)
		throws NoSuchNominationException {

		Nomination nomination = fetchByNominatorUser_Last(
			nominatorUserId, orderByComparator);

		if (nomination != null) {
			return nomination;
		}

		StringBundler sb = new StringBundler(4);

		sb.append(_NO_SUCH_ENTITY_WITH_KEY);

		sb.append("nominatorUserId=");
		sb.append(nominatorUserId);

		sb.append("}");

		throw new NoSuchNominationException(sb.toString());
	}

	/**
	 * Returns the last nomination in the ordered set where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @param orderByComparator the comparator to order the set by (optionally <code>null</code>)
	 * @return the last matching nomination, or <code>null</code> if a matching nomination could not be found
	 */
	@Override
	public Nomination fetchByNominatorUser_Last(
		long nominatorUserId, OrderByComparator<Nomination> orderByComparator) {

		int count = countByNominatorUser(nominatorUserId);

		if (count == 0) {
			return null;
		}

		List<Nomination> list = findByNominatorUser(
			nominatorUserId, count - 1, count, orderByComparator);

		if (!list.isEmpty()) {
			return list.get(0);
		}

		return null;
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
	@Override
	public Nomination[] findByNominatorUser_PrevAndNext(
			long nominationId, long nominatorUserId,
			OrderByComparator<Nomination> orderByComparator)
		throws NoSuchNominationException {

		Nomination nomination = findByPrimaryKey(nominationId);

		Session session = null;

		try {
			session = openSession();

			Nomination[] array = new NominationImpl[3];

			array[0] = getByNominatorUser_PrevAndNext(
				session, nomination, nominatorUserId, orderByComparator, true);

			array[1] = nomination;

			array[2] = getByNominatorUser_PrevAndNext(
				session, nomination, nominatorUserId, orderByComparator, false);

			return array;
		}
		catch (Exception exception) {
			throw processException(exception);
		}
		finally {
			closeSession(session);
		}
	}

	protected Nomination getByNominatorUser_PrevAndNext(
		Session session, Nomination nomination, long nominatorUserId,
		OrderByComparator<Nomination> orderByComparator, boolean previous) {

		StringBundler sb = null;

		if (orderByComparator != null) {
			sb = new StringBundler(
				4 + (orderByComparator.getOrderByConditionFields().length * 3) +
					(orderByComparator.getOrderByFields().length * 3));
		}
		else {
			sb = new StringBundler(3);
		}

		sb.append(_SQL_SELECT_NOMINATION_WHERE);

		sb.append(_FINDER_COLUMN_NOMINATORUSER_NOMINATORUSERID_2);

		if (orderByComparator != null) {
			String[] orderByConditionFields =
				orderByComparator.getOrderByConditionFields();

			if (orderByConditionFields.length > 0) {
				sb.append(WHERE_AND);
			}

			for (int i = 0; i < orderByConditionFields.length; i++) {
				sb.append(_ORDER_BY_ENTITY_ALIAS);
				sb.append(orderByConditionFields[i]);

				if ((i + 1) < orderByConditionFields.length) {
					if (orderByComparator.isAscending() ^ previous) {
						sb.append(WHERE_GREATER_THAN_HAS_NEXT);
					}
					else {
						sb.append(WHERE_LESSER_THAN_HAS_NEXT);
					}
				}
				else {
					if (orderByComparator.isAscending() ^ previous) {
						sb.append(WHERE_GREATER_THAN);
					}
					else {
						sb.append(WHERE_LESSER_THAN);
					}
				}
			}

			sb.append(ORDER_BY_CLAUSE);

			String[] orderByFields = orderByComparator.getOrderByFields();

			for (int i = 0; i < orderByFields.length; i++) {
				sb.append(_ORDER_BY_ENTITY_ALIAS);
				sb.append(orderByFields[i]);

				if ((i + 1) < orderByFields.length) {
					if (orderByComparator.isAscending() ^ previous) {
						sb.append(ORDER_BY_ASC_HAS_NEXT);
					}
					else {
						sb.append(ORDER_BY_DESC_HAS_NEXT);
					}
				}
				else {
					if (orderByComparator.isAscending() ^ previous) {
						sb.append(ORDER_BY_ASC);
					}
					else {
						sb.append(ORDER_BY_DESC);
					}
				}
			}
		}
		else {
			sb.append(NominationModelImpl.ORDER_BY_JPQL);
		}

		String sql = sb.toString();

		Query query = session.createQuery(sql);

		query.setFirstResult(0);
		query.setMaxResults(2);

		QueryPos queryPos = QueryPos.getInstance(query);

		queryPos.add(nominatorUserId);

		if (orderByComparator != null) {
			for (Object orderByConditionValue :
					orderByComparator.getOrderByConditionValues(nomination)) {

				queryPos.add(orderByConditionValue);
			}
		}

		List<Nomination> list = query.list();

		if (list.size() == 2) {
			return list.get(1);
		}
		else {
			return null;
		}
	}

	/**
	 * Removes all the nominations where nominatorUserId = &#63; from the database.
	 *
	 * @param nominatorUserId the nominator user ID
	 */
	@Override
	public void removeByNominatorUser(long nominatorUserId) {
		for (Nomination nomination :
				findByNominatorUser(
					nominatorUserId, QueryUtil.ALL_POS, QueryUtil.ALL_POS,
					null)) {

			remove(nomination);
		}
	}

	/**
	 * Returns the number of nominations where nominatorUserId = &#63;.
	 *
	 * @param nominatorUserId the nominator user ID
	 * @return the number of matching nominations
	 */
	@Override
	public int countByNominatorUser(long nominatorUserId) {
		FinderPath finderPath = _finderPathCountByNominatorUser;

		Object[] finderArgs = new Object[] {nominatorUserId};

		Long count = (Long)finderCache.getResult(finderPath, finderArgs, this);

		if (count == null) {
			StringBundler sb = new StringBundler(2);

			sb.append(_SQL_COUNT_NOMINATION_WHERE);

			sb.append(_FINDER_COLUMN_NOMINATORUSER_NOMINATORUSERID_2);

			String sql = sb.toString();

			Session session = null;

			try {
				session = openSession();

				Query query = session.createQuery(sql);

				QueryPos queryPos = QueryPos.getInstance(query);

				queryPos.add(nominatorUserId);

				count = (Long)query.uniqueResult();

				finderCache.putResult(finderPath, finderArgs, count);
			}
			catch (Exception exception) {
				throw processException(exception);
			}
			finally {
				closeSession(session);
			}
		}

		return count.intValue();
	}

	private static final String _FINDER_COLUMN_NOMINATORUSER_NOMINATORUSERID_2 =
		"nomination.nominatorUserId = ?";

	public NominationPersistenceImpl() {
		setModelClass(Nomination.class);

		setModelImplClass(NominationImpl.class);
		setModelPKClass(long.class);

		setTable(NominationTable.INSTANCE);
	}

	/**
	 * Caches the nomination in the entity cache if it is enabled.
	 *
	 * @param nomination the nomination
	 */
	@Override
	public void cacheResult(Nomination nomination) {
		entityCache.putResult(
			NominationImpl.class, nomination.getPrimaryKey(), nomination);
	}

	private int _valueObjectFinderCacheListThreshold;

	/**
	 * Caches the nominations in the entity cache if it is enabled.
	 *
	 * @param nominations the nominations
	 */
	@Override
	public void cacheResult(List<Nomination> nominations) {
		if ((_valueObjectFinderCacheListThreshold == 0) ||
			((_valueObjectFinderCacheListThreshold > 0) &&
			 (nominations.size() > _valueObjectFinderCacheListThreshold))) {

			return;
		}

		for (Nomination nomination : nominations) {
			if (entityCache.getResult(
					NominationImpl.class, nomination.getPrimaryKey()) == null) {

				cacheResult(nomination);
			}
		}
	}

	/**
	 * Clears the cache for all nominations.
	 *
	 * <p>
	 * The <code>EntityCache</code> and <code>FinderCache</code> are both cleared by this method.
	 * </p>
	 */
	@Override
	public void clearCache() {
		entityCache.clearCache(NominationImpl.class);

		finderCache.clearCache(NominationImpl.class);
	}

	/**
	 * Clears the cache for the nomination.
	 *
	 * <p>
	 * The <code>EntityCache</code> and <code>FinderCache</code> are both cleared by this method.
	 * </p>
	 */
	@Override
	public void clearCache(Nomination nomination) {
		entityCache.removeResult(NominationImpl.class, nomination);
	}

	@Override
	public void clearCache(List<Nomination> nominations) {
		for (Nomination nomination : nominations) {
			entityCache.removeResult(NominationImpl.class, nomination);
		}
	}

	@Override
	public void clearCache(Set<Serializable> primaryKeys) {
		finderCache.clearCache(NominationImpl.class);

		for (Serializable primaryKey : primaryKeys) {
			entityCache.removeResult(NominationImpl.class, primaryKey);
		}
	}

	/**
	 * Creates a new nomination with the primary key. Does not add the nomination to the database.
	 *
	 * @param nominationId the primary key for the new nomination
	 * @return the new nomination
	 */
	@Override
	public Nomination create(long nominationId) {
		Nomination nomination = new NominationImpl();

		nomination.setNew(true);
		nomination.setPrimaryKey(nominationId);

		return nomination;
	}

	/**
	 * Removes the nomination with the primary key from the database. Also notifies the appropriate model listeners.
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination that was removed
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	@Override
	public Nomination remove(long nominationId)
		throws NoSuchNominationException {

		return remove((Serializable)nominationId);
	}

	/**
	 * Removes the nomination with the primary key from the database. Also notifies the appropriate model listeners.
	 *
	 * @param primaryKey the primary key of the nomination
	 * @return the nomination that was removed
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	@Override
	public Nomination remove(Serializable primaryKey)
		throws NoSuchNominationException {

		Session session = null;

		try {
			session = openSession();

			Nomination nomination = (Nomination)session.get(
				NominationImpl.class, primaryKey);

			if (nomination == null) {
				if (_log.isDebugEnabled()) {
					_log.debug(_NO_SUCH_ENTITY_WITH_PRIMARY_KEY + primaryKey);
				}

				throw new NoSuchNominationException(
					_NO_SUCH_ENTITY_WITH_PRIMARY_KEY + primaryKey);
			}

			return remove(nomination);
		}
		catch (NoSuchNominationException noSuchEntityException) {
			throw noSuchEntityException;
		}
		catch (Exception exception) {
			throw processException(exception);
		}
		finally {
			closeSession(session);
		}
	}

	@Override
	protected Nomination removeImpl(Nomination nomination) {
		Session session = null;

		try {
			session = openSession();

			if (!session.contains(nomination)) {
				nomination = (Nomination)session.get(
					NominationImpl.class, nomination.getPrimaryKeyObj());
			}

			if (nomination != null) {
				session.delete(nomination);
			}
		}
		catch (Exception exception) {
			throw processException(exception);
		}
		finally {
			closeSession(session);
		}

		if (nomination != null) {
			clearCache(nomination);
		}

		return nomination;
	}

	@Override
	public Nomination updateImpl(Nomination nomination) {
		boolean isNew = nomination.isNew();

		if (!(nomination instanceof NominationModelImpl)) {
			InvocationHandler invocationHandler = null;

			if (ProxyUtil.isProxyClass(nomination.getClass())) {
				invocationHandler = ProxyUtil.getInvocationHandler(nomination);

				throw new IllegalArgumentException(
					"Implement ModelWrapper in nomination proxy " +
						invocationHandler.getClass());
			}

			throw new IllegalArgumentException(
				"Implement ModelWrapper in custom Nomination implementation " +
					nomination.getClass());
		}

		NominationModelImpl nominationModelImpl =
			(NominationModelImpl)nomination;

		ServiceContext serviceContext =
			ServiceContextThreadLocal.getServiceContext();

		Date date = new Date();

		if (isNew && (nomination.getCreateDate() == null)) {
			if (serviceContext == null) {
				nomination.setCreateDate(date);
			}
			else {
				nomination.setCreateDate(serviceContext.getCreateDate(date));
			}
		}

		if (!nominationModelImpl.hasSetModifiedDate()) {
			if (serviceContext == null) {
				nomination.setModifiedDate(date);
			}
			else {
				nomination.setModifiedDate(
					serviceContext.getModifiedDate(date));
			}
		}

		Session session = null;

		try {
			session = openSession();

			if (isNew) {
				session.save(nomination);
			}
			else {
				nomination = (Nomination)session.merge(nomination);
			}
		}
		catch (Exception exception) {
			throw processException(exception);
		}
		finally {
			closeSession(session);
		}

		entityCache.putResult(
			NominationImpl.class, nominationModelImpl, false, true);

		if (isNew) {
			nomination.setNew(false);
		}

		nomination.resetOriginalValues();

		return nomination;
	}

	/**
	 * Returns the nomination with the primary key or throws a <code>com.liferay.portal.kernel.exception.NoSuchModelException</code> if it could not be found.
	 *
	 * @param primaryKey the primary key of the nomination
	 * @return the nomination
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	@Override
	public Nomination findByPrimaryKey(Serializable primaryKey)
		throws NoSuchNominationException {

		Nomination nomination = fetchByPrimaryKey(primaryKey);

		if (nomination == null) {
			if (_log.isDebugEnabled()) {
				_log.debug(_NO_SUCH_ENTITY_WITH_PRIMARY_KEY + primaryKey);
			}

			throw new NoSuchNominationException(
				_NO_SUCH_ENTITY_WITH_PRIMARY_KEY + primaryKey);
		}

		return nomination;
	}

	/**
	 * Returns the nomination with the primary key or throws a <code>NoSuchNominationException</code> if it could not be found.
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination
	 * @throws NoSuchNominationException if a nomination with the primary key could not be found
	 */
	@Override
	public Nomination findByPrimaryKey(long nominationId)
		throws NoSuchNominationException {

		return findByPrimaryKey((Serializable)nominationId);
	}

	/**
	 * Returns the nomination with the primary key or returns <code>null</code> if it could not be found.
	 *
	 * @param nominationId the primary key of the nomination
	 * @return the nomination, or <code>null</code> if a nomination with the primary key could not be found
	 */
	@Override
	public Nomination fetchByPrimaryKey(long nominationId) {
		return fetchByPrimaryKey((Serializable)nominationId);
	}

	/**
	 * Returns all the nominations.
	 *
	 * @return the nominations
	 */
	@Override
	public List<Nomination> findAll() {
		return findAll(QueryUtil.ALL_POS, QueryUtil.ALL_POS, null);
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
	@Override
	public List<Nomination> findAll(int start, int end) {
		return findAll(start, end, null);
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
	@Override
	public List<Nomination> findAll(
		int start, int end, OrderByComparator<Nomination> orderByComparator) {

		return findAll(start, end, orderByComparator, true);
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
	@Override
	public List<Nomination> findAll(
		int start, int end, OrderByComparator<Nomination> orderByComparator,
		boolean useFinderCache) {

		FinderPath finderPath = null;
		Object[] finderArgs = null;

		if ((start == QueryUtil.ALL_POS) && (end == QueryUtil.ALL_POS) &&
			(orderByComparator == null)) {

			if (useFinderCache) {
				finderPath = _finderPathWithoutPaginationFindAll;
				finderArgs = FINDER_ARGS_EMPTY;
			}
		}
		else if (useFinderCache) {
			finderPath = _finderPathWithPaginationFindAll;
			finderArgs = new Object[] {start, end, orderByComparator};
		}

		List<Nomination> list = null;

		if (useFinderCache) {
			list = (List<Nomination>)finderCache.getResult(
				finderPath, finderArgs, this);
		}

		if (list == null) {
			StringBundler sb = null;
			String sql = null;

			if (orderByComparator != null) {
				sb = new StringBundler(
					2 + (orderByComparator.getOrderByFields().length * 2));

				sb.append(_SQL_SELECT_NOMINATION);

				appendOrderByComparator(
					sb, _ORDER_BY_ENTITY_ALIAS, orderByComparator);

				sql = sb.toString();
			}
			else {
				sql = _SQL_SELECT_NOMINATION;

				sql = sql.concat(NominationModelImpl.ORDER_BY_JPQL);
			}

			Session session = null;

			try {
				session = openSession();

				Query query = session.createQuery(sql);

				list = (List<Nomination>)QueryUtil.list(
					query, getDialect(), start, end);

				cacheResult(list);

				if (useFinderCache) {
					finderCache.putResult(finderPath, finderArgs, list);
				}
			}
			catch (Exception exception) {
				throw processException(exception);
			}
			finally {
				closeSession(session);
			}
		}

		return list;
	}

	/**
	 * Removes all the nominations from the database.
	 *
	 */
	@Override
	public void removeAll() {
		for (Nomination nomination : findAll()) {
			remove(nomination);
		}
	}

	/**
	 * Returns the number of nominations.
	 *
	 * @return the number of nominations
	 */
	@Override
	public int countAll() {
		Long count = (Long)finderCache.getResult(
			_finderPathCountAll, FINDER_ARGS_EMPTY, this);

		if (count == null) {
			Session session = null;

			try {
				session = openSession();

				Query query = session.createQuery(_SQL_COUNT_NOMINATION);

				count = (Long)query.uniqueResult();

				finderCache.putResult(
					_finderPathCountAll, FINDER_ARGS_EMPTY, count);
			}
			catch (Exception exception) {
				throw processException(exception);
			}
			finally {
				closeSession(session);
			}
		}

		return count.intValue();
	}

	@Override
	protected EntityCache getEntityCache() {
		return entityCache;
	}

	@Override
	protected String getPKDBName() {
		return "nominationId";
	}

	@Override
	protected String getSelectSQL() {
		return _SQL_SELECT_NOMINATION;
	}

	@Override
	protected Map<String, Integer> getTableColumnsMap() {
		return NominationModelImpl.TABLE_COLUMNS_MAP;
	}

	/**
	 * Initializes the nomination persistence.
	 */
	@Activate
	public void activate() {
		_valueObjectFinderCacheListThreshold = GetterUtil.getInteger(
			PropsUtil.get(PropsKeys.VALUE_OBJECT_FINDER_CACHE_LIST_THRESHOLD));

		_finderPathWithPaginationFindAll = new FinderPath(
			FINDER_CLASS_NAME_LIST_WITH_PAGINATION, "findAll", new String[0],
			new String[0], true);

		_finderPathWithoutPaginationFindAll = new FinderPath(
			FINDER_CLASS_NAME_LIST_WITHOUT_PAGINATION, "findAll", new String[0],
			new String[0], true);

		_finderPathCountAll = new FinderPath(
			FINDER_CLASS_NAME_LIST_WITHOUT_PAGINATION, "countAll",
			new String[0], new String[0], false);

		_finderPathWithPaginationFindByEventName = new FinderPath(
			FINDER_CLASS_NAME_LIST_WITH_PAGINATION, "findByEventName",
			new String[] {
				String.class.getName(), Integer.class.getName(),
				Integer.class.getName(), OrderByComparator.class.getName()
			},
			new String[] {"eventName"}, true);

		_finderPathWithoutPaginationFindByEventName = new FinderPath(
			FINDER_CLASS_NAME_LIST_WITHOUT_PAGINATION, "findByEventName",
			new String[] {String.class.getName()}, new String[] {"eventName"},
			true);

		_finderPathCountByEventName = new FinderPath(
			FINDER_CLASS_NAME_LIST_WITHOUT_PAGINATION, "countByEventName",
			new String[] {String.class.getName()}, new String[] {"eventName"},
			false);

		_finderPathWithPaginationFindByNominatorUser = new FinderPath(
			FINDER_CLASS_NAME_LIST_WITH_PAGINATION, "findByNominatorUser",
			new String[] {
				Long.class.getName(), Integer.class.getName(),
				Integer.class.getName(), OrderByComparator.class.getName()
			},
			new String[] {"nominatorUserId"}, true);

		_finderPathWithoutPaginationFindByNominatorUser = new FinderPath(
			FINDER_CLASS_NAME_LIST_WITHOUT_PAGINATION, "findByNominatorUser",
			new String[] {Long.class.getName()},
			new String[] {"nominatorUserId"}, true);

		_finderPathCountByNominatorUser = new FinderPath(
			FINDER_CLASS_NAME_LIST_WITHOUT_PAGINATION, "countByNominatorUser",
			new String[] {Long.class.getName()},
			new String[] {"nominatorUserId"}, false);

		NominationUtil.setPersistence(this);
	}

	@Deactivate
	public void deactivate() {
		NominationUtil.setPersistence(null);

		entityCache.removeCache(NominationImpl.class.getName());
	}

	@Override
	@Reference(
		target = EVENTPersistenceConstants.SERVICE_CONFIGURATION_FILTER,
		unbind = "-"
	)
	public void setConfiguration(Configuration configuration) {
	}

	@Override
	@Reference(
		target = EVENTPersistenceConstants.ORIGIN_BUNDLE_SYMBOLIC_NAME_FILTER,
		unbind = "-"
	)
	public void setDataSource(DataSource dataSource) {
		super.setDataSource(dataSource);
	}

	@Override
	@Reference(
		target = EVENTPersistenceConstants.ORIGIN_BUNDLE_SYMBOLIC_NAME_FILTER,
		unbind = "-"
	)
	public void setSessionFactory(SessionFactory sessionFactory) {
		super.setSessionFactory(sessionFactory);
	}

	@Reference
	protected EntityCache entityCache;

	@Reference
	protected FinderCache finderCache;

	private static final String _SQL_SELECT_NOMINATION =
		"SELECT nomination FROM Nomination nomination";

	private static final String _SQL_SELECT_NOMINATION_WHERE =
		"SELECT nomination FROM Nomination nomination WHERE ";

	private static final String _SQL_COUNT_NOMINATION =
		"SELECT COUNT(nomination) FROM Nomination nomination";

	private static final String _SQL_COUNT_NOMINATION_WHERE =
		"SELECT COUNT(nomination) FROM Nomination nomination WHERE ";

	private static final String _ORDER_BY_ENTITY_ALIAS = "nomination.";

	private static final String _NO_SUCH_ENTITY_WITH_PRIMARY_KEY =
		"No Nomination exists with the primary key ";

	private static final String _NO_SUCH_ENTITY_WITH_KEY =
		"No Nomination exists with the key {";

	private static final Log _log = LogFactoryUtil.getLog(
		NominationPersistenceImpl.class);

	@Override
	protected FinderCache getFinderCache() {
		return finderCache;
	}

}