/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.hrportal.event.nomination.service.service.persistence.test;

import com.hrportal.event.nomination.service.exception.NoSuchNominationException;
import com.hrportal.event.nomination.service.model.Nomination;
import com.hrportal.event.nomination.service.service.NominationLocalServiceUtil;
import com.hrportal.event.nomination.service.service.persistence.NominationPersistence;
import com.hrportal.event.nomination.service.service.persistence.NominationUtil;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.portal.kernel.dao.orm.ActionableDynamicQuery;
import com.liferay.portal.kernel.dao.orm.DynamicQuery;
import com.liferay.portal.kernel.dao.orm.DynamicQueryFactoryUtil;
import com.liferay.portal.kernel.dao.orm.ProjectionFactoryUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.dao.orm.RestrictionsFactoryUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.transaction.Propagation;
import com.liferay.portal.kernel.util.IntegerWrapper;
import com.liferay.portal.kernel.util.OrderByComparator;
import com.liferay.portal.kernel.util.OrderByComparatorFactoryUtil;
import com.liferay.portal.kernel.util.Time;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portal.test.rule.PersistenceTestRule;
import com.liferay.portal.test.rule.TransactionalTestRule;

import java.io.Serializable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @generated
 */
@RunWith(Arquillian.class)
public class NominationPersistenceTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new AggregateTestRule(
			new LiferayIntegrationTestRule(), PersistenceTestRule.INSTANCE,
			new TransactionalTestRule(
				Propagation.REQUIRED,
				"com.hrportal.event.nomination.service.service"));

	@Before
	public void setUp() {
		_persistence = NominationUtil.getPersistence();

		Class<?> clazz = _persistence.getClass();

		_dynamicQueryClassLoader = clazz.getClassLoader();
	}

	@After
	public void tearDown() throws Exception {
		Iterator<Nomination> iterator = _nominations.iterator();

		while (iterator.hasNext()) {
			_persistence.remove(iterator.next());

			iterator.remove();
		}
	}

	@Test
	public void testCreate() throws Exception {
		long pk = RandomTestUtil.nextLong();

		Nomination nomination = _persistence.create(pk);

		Assert.assertNotNull(nomination);

		Assert.assertEquals(nomination.getPrimaryKey(), pk);
	}

	@Test
	public void testRemove() throws Exception {
		Nomination newNomination = addNomination();

		_persistence.remove(newNomination);

		Nomination existingNomination = _persistence.fetchByPrimaryKey(
			newNomination.getPrimaryKey());

		Assert.assertNull(existingNomination);
	}

	@Test
	public void testUpdateNew() throws Exception {
		addNomination();
	}

	@Test
	public void testUpdateExisting() throws Exception {
		long pk = RandomTestUtil.nextLong();

		Nomination newNomination = _persistence.create(pk);

		newNomination.setEventName(RandomTestUtil.randomString());

		newNomination.setNomineeEmployeeId(RandomTestUtil.randomString());

		newNomination.setNomineeName(RandomTestUtil.randomString());

		newNomination.setNomineeDesignation(RandomTestUtil.randomString());

		newNomination.setNominatorUserId(RandomTestUtil.nextLong());

		newNomination.setNominatorScreenName(RandomTestUtil.randomString());

		newNomination.setNominationType(RandomTestUtil.randomString());

		newNomination.setMessage(RandomTestUtil.randomString());

		newNomination.setPhotoUuid(RandomTestUtil.randomString());

		newNomination.setCreateDate(RandomTestUtil.nextDate());

		newNomination.setModifiedDate(RandomTestUtil.nextDate());

		_nominations.add(_persistence.update(newNomination));

		Nomination existingNomination = _persistence.findByPrimaryKey(
			newNomination.getPrimaryKey());

		Assert.assertEquals(
			existingNomination.getNominationId(),
			newNomination.getNominationId());
		Assert.assertEquals(
			existingNomination.getEventName(), newNomination.getEventName());
		Assert.assertEquals(
			existingNomination.getNomineeEmployeeId(),
			newNomination.getNomineeEmployeeId());
		Assert.assertEquals(
			existingNomination.getNomineeName(),
			newNomination.getNomineeName());
		Assert.assertEquals(
			existingNomination.getNomineeDesignation(),
			newNomination.getNomineeDesignation());
		Assert.assertEquals(
			existingNomination.getNominatorUserId(),
			newNomination.getNominatorUserId());
		Assert.assertEquals(
			existingNomination.getNominatorScreenName(),
			newNomination.getNominatorScreenName());
		Assert.assertEquals(
			existingNomination.getNominationType(),
			newNomination.getNominationType());
		Assert.assertEquals(
			existingNomination.getMessage(), newNomination.getMessage());
		Assert.assertEquals(
			existingNomination.getPhotoUuid(), newNomination.getPhotoUuid());
		Assert.assertEquals(
			Time.getShortTimestamp(existingNomination.getCreateDate()),
			Time.getShortTimestamp(newNomination.getCreateDate()));
		Assert.assertEquals(
			Time.getShortTimestamp(existingNomination.getModifiedDate()),
			Time.getShortTimestamp(newNomination.getModifiedDate()));
	}

	@Test
	public void testCountByEventName() throws Exception {
		_persistence.countByEventName("");

		_persistence.countByEventName("null");

		_persistence.countByEventName((String)null);
	}

	@Test
	public void testCountByNominatorUser() throws Exception {
		_persistence.countByNominatorUser(RandomTestUtil.nextLong());

		_persistence.countByNominatorUser(0L);
	}

	@Test
	public void testFindByPrimaryKeyExisting() throws Exception {
		Nomination newNomination = addNomination();

		Nomination existingNomination = _persistence.findByPrimaryKey(
			newNomination.getPrimaryKey());

		Assert.assertEquals(existingNomination, newNomination);
	}

	@Test(expected = NoSuchNominationException.class)
	public void testFindByPrimaryKeyMissing() throws Exception {
		long pk = RandomTestUtil.nextLong();

		_persistence.findByPrimaryKey(pk);
	}

	@Test
	public void testFindAll() throws Exception {
		_persistence.findAll(
			QueryUtil.ALL_POS, QueryUtil.ALL_POS, getOrderByComparator());
	}

	protected OrderByComparator<Nomination> getOrderByComparator() {
		return OrderByComparatorFactoryUtil.create(
			"RNR_Nomination", "nominationId", true, "eventName", true,
			"nomineeEmployeeId", true, "nomineeName", true,
			"nomineeDesignation", true, "nominatorUserId", true,
			"nominatorScreenName", true, "nominationType", true, "message",
			true, "photoUuid", true, "createDate", true, "modifiedDate", true);
	}

	@Test
	public void testFetchByPrimaryKeyExisting() throws Exception {
		Nomination newNomination = addNomination();

		Nomination existingNomination = _persistence.fetchByPrimaryKey(
			newNomination.getPrimaryKey());

		Assert.assertEquals(existingNomination, newNomination);
	}

	@Test
	public void testFetchByPrimaryKeyMissing() throws Exception {
		long pk = RandomTestUtil.nextLong();

		Nomination missingNomination = _persistence.fetchByPrimaryKey(pk);

		Assert.assertNull(missingNomination);
	}

	@Test
	public void testFetchByPrimaryKeysWithMultiplePrimaryKeysWhereAllPrimaryKeysExist()
		throws Exception {

		Nomination newNomination1 = addNomination();
		Nomination newNomination2 = addNomination();

		Set<Serializable> primaryKeys = new HashSet<Serializable>();

		primaryKeys.add(newNomination1.getPrimaryKey());
		primaryKeys.add(newNomination2.getPrimaryKey());

		Map<Serializable, Nomination> nominations =
			_persistence.fetchByPrimaryKeys(primaryKeys);

		Assert.assertEquals(2, nominations.size());
		Assert.assertEquals(
			newNomination1, nominations.get(newNomination1.getPrimaryKey()));
		Assert.assertEquals(
			newNomination2, nominations.get(newNomination2.getPrimaryKey()));
	}

	@Test
	public void testFetchByPrimaryKeysWithMultiplePrimaryKeysWhereNoPrimaryKeysExist()
		throws Exception {

		long pk1 = RandomTestUtil.nextLong();

		long pk2 = RandomTestUtil.nextLong();

		Set<Serializable> primaryKeys = new HashSet<Serializable>();

		primaryKeys.add(pk1);
		primaryKeys.add(pk2);

		Map<Serializable, Nomination> nominations =
			_persistence.fetchByPrimaryKeys(primaryKeys);

		Assert.assertTrue(nominations.isEmpty());
	}

	@Test
	public void testFetchByPrimaryKeysWithMultiplePrimaryKeysWhereSomePrimaryKeysExist()
		throws Exception {

		Nomination newNomination = addNomination();

		long pk = RandomTestUtil.nextLong();

		Set<Serializable> primaryKeys = new HashSet<Serializable>();

		primaryKeys.add(newNomination.getPrimaryKey());
		primaryKeys.add(pk);

		Map<Serializable, Nomination> nominations =
			_persistence.fetchByPrimaryKeys(primaryKeys);

		Assert.assertEquals(1, nominations.size());
		Assert.assertEquals(
			newNomination, nominations.get(newNomination.getPrimaryKey()));
	}

	@Test
	public void testFetchByPrimaryKeysWithNoPrimaryKeys() throws Exception {
		Set<Serializable> primaryKeys = new HashSet<Serializable>();

		Map<Serializable, Nomination> nominations =
			_persistence.fetchByPrimaryKeys(primaryKeys);

		Assert.assertTrue(nominations.isEmpty());
	}

	@Test
	public void testFetchByPrimaryKeysWithOnePrimaryKey() throws Exception {
		Nomination newNomination = addNomination();

		Set<Serializable> primaryKeys = new HashSet<Serializable>();

		primaryKeys.add(newNomination.getPrimaryKey());

		Map<Serializable, Nomination> nominations =
			_persistence.fetchByPrimaryKeys(primaryKeys);

		Assert.assertEquals(1, nominations.size());
		Assert.assertEquals(
			newNomination, nominations.get(newNomination.getPrimaryKey()));
	}

	@Test
	public void testActionableDynamicQuery() throws Exception {
		final IntegerWrapper count = new IntegerWrapper();

		ActionableDynamicQuery actionableDynamicQuery =
			NominationLocalServiceUtil.getActionableDynamicQuery();

		actionableDynamicQuery.setPerformActionMethod(
			new ActionableDynamicQuery.PerformActionMethod<Nomination>() {

				@Override
				public void performAction(Nomination nomination) {
					Assert.assertNotNull(nomination);

					count.increment();
				}

			});

		actionableDynamicQuery.performActions();

		Assert.assertEquals(count.getValue(), _persistence.countAll());
	}

	@Test
	public void testDynamicQueryByPrimaryKeyExisting() throws Exception {
		Nomination newNomination = addNomination();

		DynamicQuery dynamicQuery = DynamicQueryFactoryUtil.forClass(
			Nomination.class, _dynamicQueryClassLoader);

		dynamicQuery.add(
			RestrictionsFactoryUtil.eq(
				"nominationId", newNomination.getNominationId()));

		List<Nomination> result = _persistence.findWithDynamicQuery(
			dynamicQuery);

		Assert.assertEquals(1, result.size());

		Nomination existingNomination = result.get(0);

		Assert.assertEquals(existingNomination, newNomination);
	}

	@Test
	public void testDynamicQueryByPrimaryKeyMissing() throws Exception {
		DynamicQuery dynamicQuery = DynamicQueryFactoryUtil.forClass(
			Nomination.class, _dynamicQueryClassLoader);

		dynamicQuery.add(
			RestrictionsFactoryUtil.eq(
				"nominationId", RandomTestUtil.nextLong()));

		List<Nomination> result = _persistence.findWithDynamicQuery(
			dynamicQuery);

		Assert.assertEquals(0, result.size());
	}

	@Test
	public void testDynamicQueryByProjectionExisting() throws Exception {
		Nomination newNomination = addNomination();

		DynamicQuery dynamicQuery = DynamicQueryFactoryUtil.forClass(
			Nomination.class, _dynamicQueryClassLoader);

		dynamicQuery.setProjection(
			ProjectionFactoryUtil.property("nominationId"));

		Object newNominationId = newNomination.getNominationId();

		dynamicQuery.add(
			RestrictionsFactoryUtil.in(
				"nominationId", new Object[] {newNominationId}));

		List<Object> result = _persistence.findWithDynamicQuery(dynamicQuery);

		Assert.assertEquals(1, result.size());

		Object existingNominationId = result.get(0);

		Assert.assertEquals(existingNominationId, newNominationId);
	}

	@Test
	public void testDynamicQueryByProjectionMissing() throws Exception {
		DynamicQuery dynamicQuery = DynamicQueryFactoryUtil.forClass(
			Nomination.class, _dynamicQueryClassLoader);

		dynamicQuery.setProjection(
			ProjectionFactoryUtil.property("nominationId"));

		dynamicQuery.add(
			RestrictionsFactoryUtil.in(
				"nominationId", new Object[] {RandomTestUtil.nextLong()}));

		List<Object> result = _persistence.findWithDynamicQuery(dynamicQuery);

		Assert.assertEquals(0, result.size());
	}

	protected Nomination addNomination() throws Exception {
		long pk = RandomTestUtil.nextLong();

		Nomination nomination = _persistence.create(pk);

		nomination.setEventName(RandomTestUtil.randomString());

		nomination.setNomineeEmployeeId(RandomTestUtil.randomString());

		nomination.setNomineeName(RandomTestUtil.randomString());

		nomination.setNomineeDesignation(RandomTestUtil.randomString());

		nomination.setNominatorUserId(RandomTestUtil.nextLong());

		nomination.setNominatorScreenName(RandomTestUtil.randomString());

		nomination.setNominationType(RandomTestUtil.randomString());

		nomination.setMessage(RandomTestUtil.randomString());

		nomination.setPhotoUuid(RandomTestUtil.randomString());

		nomination.setCreateDate(RandomTestUtil.nextDate());

		nomination.setModifiedDate(RandomTestUtil.nextDate());

		_nominations.add(_persistence.update(nomination));

		return nomination;
	}

	private List<Nomination> _nominations = new ArrayList<Nomination>();
	private NominationPersistence _persistence;
	private ClassLoader _dynamicQueryClassLoader;

}