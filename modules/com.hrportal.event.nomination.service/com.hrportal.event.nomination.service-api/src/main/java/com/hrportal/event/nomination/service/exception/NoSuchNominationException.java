/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */
package com.hrportal.event.nomination.service.exception;

import com.liferay.portal.kernel.exception.NoSuchModelException;

/**
 * @author Brian Wing Shun Chan
 */
public class NoSuchNominationException extends NoSuchModelException {

	public NoSuchNominationException() {
	}

	public NoSuchNominationException(String msg) {
		super(msg);
	}

	public NoSuchNominationException(String msg, Throwable throwable) {
		super(msg, throwable);
	}

	public NoSuchNominationException(Throwable throwable) {
		super(throwable);
	}

}