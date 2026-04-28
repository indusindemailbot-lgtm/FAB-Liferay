/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.hrportal.event.nomination.service.model;

import com.liferay.portal.kernel.annotation.ImplementationClassName;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.util.Accessor;

import org.osgi.annotation.versioning.ProviderType;

/**
 * The extended model interface for the Nomination service. Represents a row in the &quot;RNR_Nomination&quot; database table, with each column mapped to a property of this class.
 *
 * @author Brian Wing Shun Chan
 * @see NominationModel
 * @generated
 */
@ImplementationClassName(
	"com.hrportal.event.nomination.service.model.impl.NominationImpl"
)
@ProviderType
public interface Nomination extends NominationModel, PersistedModel {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add methods to <code>com.hrportal.event.nomination.service.model.impl.NominationImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface.
	 */
	public static final Accessor<Nomination, Long> NOMINATION_ID_ACCESSOR =
		new Accessor<Nomination, Long>() {

			@Override
			public Long get(Nomination nomination) {
				return nomination.getNominationId();
			}

			@Override
			public Class<Long> getAttributeClass() {
				return Long.class;
			}

			@Override
			public Class<Nomination> getTypeClass() {
				return Nomination.class;
			}

		};

}