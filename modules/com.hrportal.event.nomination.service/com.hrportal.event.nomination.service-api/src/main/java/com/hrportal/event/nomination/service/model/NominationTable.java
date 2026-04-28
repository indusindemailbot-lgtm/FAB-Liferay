/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.hrportal.event.nomination.service.model;

import com.liferay.petra.sql.dsl.Column;
import com.liferay.petra.sql.dsl.base.BaseTable;

import java.sql.Types;

import java.util.Date;

/**
 * The table class for the &quot;RNR_Nomination&quot; database table.
 *
 * @author Brian Wing Shun Chan
 * @see Nomination
 * @generated
 */
public class NominationTable extends BaseTable<NominationTable> {

	public static final NominationTable INSTANCE = new NominationTable();

	public final Column<NominationTable, Long> nominationId = createColumn(
		"nominationId", Long.class, Types.BIGINT, Column.FLAG_PRIMARY);
	public final Column<NominationTable, String> eventName = createColumn(
		"eventName", String.class, Types.VARCHAR, Column.FLAG_DEFAULT);
	public final Column<NominationTable, String> nomineeEmployeeId =
		createColumn(
			"nomineeEmployeeId", String.class, Types.VARCHAR,
			Column.FLAG_DEFAULT);
	public final Column<NominationTable, String> nomineeName = createColumn(
		"nomineeName", String.class, Types.VARCHAR, Column.FLAG_DEFAULT);
	public final Column<NominationTable, String> nomineeDesignation =
		createColumn(
			"nomineeDesignation", String.class, Types.VARCHAR,
			Column.FLAG_DEFAULT);
	public final Column<NominationTable, Long> nominatorUserId = createColumn(
		"nominatorUserId", Long.class, Types.BIGINT, Column.FLAG_DEFAULT);
	public final Column<NominationTable, String> nominatorScreenName =
		createColumn(
			"nominatorScreenName", String.class, Types.VARCHAR,
			Column.FLAG_DEFAULT);
	public final Column<NominationTable, String> nominationType = createColumn(
		"nominationType", String.class, Types.VARCHAR, Column.FLAG_DEFAULT);
	public final Column<NominationTable, String> message = createColumn(
		"message", String.class, Types.VARCHAR, Column.FLAG_DEFAULT);
	public final Column<NominationTable, String> photoUuid = createColumn(
		"photoUuid", String.class, Types.VARCHAR, Column.FLAG_DEFAULT);
	public final Column<NominationTable, Date> createDate = createColumn(
		"createDate", Date.class, Types.TIMESTAMP, Column.FLAG_DEFAULT);
	public final Column<NominationTable, Date> modifiedDate = createColumn(
		"modifiedDate", Date.class, Types.TIMESTAMP, Column.FLAG_DEFAULT);

	private NominationTable() {
		super("RNR_Nomination", NominationTable::new);
	}

}