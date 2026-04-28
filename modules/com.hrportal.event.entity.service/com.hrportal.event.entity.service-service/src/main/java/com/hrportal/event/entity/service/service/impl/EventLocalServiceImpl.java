/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.hrportal.event.entity.service.service.impl;

import com.hrportal.event.entity.service.model.Event;
import com.hrportal.event.entity.service.service.base.EventLocalServiceBaseImpl;

import com.liferay.portal.aop.AopService;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import org.osgi.service.component.annotations.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Service implementation for Event.
 *
 * Add custom service methods in this class. This is the class that runs in the
 * OSGi container. Make sure to rebuild and deploy the -service module after changes.
 *
 * Example usage from other modules:
 *   @Reference
 *   private EventLocalService _eventLocalService;
 *
 *   _eventLocalService.addEvent(...);
 */
@Component(
    property = "model.class.name=com.hrportal.event.entity.service.model.Event",
    service = AopService.class
)
public class EventLocalServiceImpl extends EventLocalServiceBaseImpl {

    private static final Log _log = LogFactoryUtil.getLog(EventLocalServiceImpl.class);

    /**
     * Convenience method to create and persist an Event.
     *
     * @param name        event name (required)
     * @param description event description (optional)
     * @param startDate   start date (may be null)
     * @param endDate     end date (may be null)
     * @param active      active flag
     * @param userId      creator user id (optional)
     * @return persisted Event
     */
    public Event addEvent(
            String name,
            String description,
            Date startDate,
            Date endDate,
            boolean active,
            long userId) {

        try {
            long pk = counterLocalService.increment();

            Event event = eventPersistence.create(pk);

            event.setName(name);
            event.setDescription(description);
            event.setStartDate(startDate);
            event.setEndDate(endDate);
            event.setActive(active);

            Date now = new Date();
            event.setCreateDate(now);
            event.setModifiedDate(now);

            // persist
            eventPersistence.update(event);

            _log.info("Created Event id=" + event.getEventId() + " name=" + name);

            return event;
        } catch (Exception e) {
            _log.error("Failed to create Event name=" + name, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns events that are currently active.
     *
     * This method uses the generated finder findByActive(true) then additionally
     * filters by startDate/endDate (if provided) so only events whose window
     * includes "now" are returned.
     *
     * @return list of active Event objects (never null)
     */
    public List<Event> getActiveEvents() {
        try {
            List<Event> byFlag = eventPersistence.findByActive(true);

            if (byFlag == null || byFlag.isEmpty()) {
                return new ArrayList<>();
            }

            Date now = new Date();
            List<Event> result = new ArrayList<>();

            for (Event e : byFlag) {
                Date s = e.getStartDate();
                Date ed = e.getEndDate();

                boolean ok = true;
                if (s != null && now.before(s)) {
                    ok = false;
                }
                if (ed != null && now.after(ed)) {
                    ok = false;
                }
                if (ok) {
                    result.add(e);
                }
            }

            return result;
        } catch (Exception ex) {
            _log.error("Error fetching active events", ex);
            return new ArrayList<>();
        }
    }
}
