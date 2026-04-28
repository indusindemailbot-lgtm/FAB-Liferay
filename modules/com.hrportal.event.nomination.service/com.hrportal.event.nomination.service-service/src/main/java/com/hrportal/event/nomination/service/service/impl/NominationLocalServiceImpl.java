package com.hrportal.event.nomination.service.service.impl;

import com.hrportal.event.nomination.service.model.Nomination;
import com.hrportal.event.nomination.service.service.base.NominationLocalServiceBaseImpl;

import com.liferay.portal.aop.AopService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import org.osgi.service.component.annotations.Component;

import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service implementation for Nomination. Adds a convenience addNomination(...) method.
 */
@Component(
    property = "model.class.name=com.hrportal.event.nomination.service.model.Nomination",
    service = AopService.class
)
public class NominationLocalServiceImpl extends NominationLocalServiceBaseImpl {

    private static final Log _log = LogFactoryUtil.getLog(NominationLocalServiceImpl.class);

    // Simple thread-safe id generator fallback (only used if service builder sequence not configured)
    private final AtomicLong _idGen = new AtomicLong(System.currentTimeMillis());

    /**
     * Create and persist a Nomination.
     *
     * NOTE: adapt column names/types if your service.xml uses different fields.
     */
    public Nomination addNomination(
            String eventName,
            String nomineeEmployeeId,
            String nomineeName,
            String nomineeDesignation,
            long nominatorUserId,
            String nominatorScreenName,
            String nominationType,
            String message,
            String photoUuid
    ) {
        try {
            long pk = counterLocalService.increment(); // recommended: use counterLocalService
            Nomination nomination = nominationPersistence.create(pk);

            nomination.setEventName(eventName);
            nomination.setNomineeEmployeeId(nomineeEmployeeId);
            nomination.setNomineeName(nomineeName);
            nomination.setNomineeDesignation(nomineeDesignation);
            nomination.setNominatorUserId(nominatorUserId);
            nomination.setNominatorScreenName(nominatorScreenName);
            nomination.setNominationType(nominationType);
            nomination.setMessage(message);
            nomination.setPhotoUuid(photoUuid);
            nomination.setCreateDate(new Date());
            nomination.setModifiedDate(new Date());

            nominationPersistence.update(nomination);

            _log.info("Persisted Nomination id=" + nomination.getNominationId());
            return nomination;
        } catch (Exception e) {
            _log.error("Failed to persist nomination", e);
            throw new RuntimeException(e);
        }
    }
}
