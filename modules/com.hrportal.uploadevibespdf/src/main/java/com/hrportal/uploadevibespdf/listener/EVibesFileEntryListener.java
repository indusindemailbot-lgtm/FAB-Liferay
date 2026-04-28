package com.hrportal.uploadevibespdf.listener;

import com.liferay.document.library.kernel.model.DLFileEntry;
import com.liferay.document.library.kernel.service.DLFileEntryLocalServiceUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.BaseModelListener;
import com.liferay.portal.kernel.model.ModelListener;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.workflow.WorkflowConstants;

import java.io.Serializable;

import org.osgi.service.component.annotations.Component;

@Component(
    immediate = true,
    service = ModelListener.class
)
public class EVibesFileEntryListener extends BaseModelListener<DLFileEntry> {

    private static final Log _log =
        LogFactoryUtil.getLog(EVibesFileEntryListener.class);

    private static final String COL_DEST = "destFolderId";
    private static final String COL_COVER_ID = "coverImageFileEntryId";

    @Override
    public void onAfterUpdate(DLFileEntry original, DLFileEntry updated) {
        if (_log.isDebugEnabled()) {
            _log.debug("[E-VIBES] Listener triggered for fileEntryId: " + updated.getFileEntryId() +
                " with title '" + updated.getTitle() + "' and status " + updated.getStatus());
        }

        // === FIX: MORE ROBUST GUARD CLAUSE ===
        // Check if the attribute exists AND has a valid, positive value.
        Serializable destObj = updated.getExpandoBridge().getAttribute(COL_DEST, false);

        if (!(destObj instanceof Number) || ((Number) destObj).longValue() <= 0) {
            // This is not an E-Vibes entry we need to process.
            if (_log.isDebugEnabled()) {
                _log.debug("[E-VIBES] Not an E-Vibes entry, skipping processing for fileEntryId: " + updated.getFileEntryId());
            }
            return; // Exit immediately
        }
        // ===================================

        _log.info("[E-VIBES] E-Vibes entry detected. Processing fileEntryId: " + updated.getFileEntryId());
        int status = updated.getStatus();

        if (status == WorkflowConstants.STATUS_APPROVED) {
            try {
                moveOnce(updated);
            } catch (Exception e) {
                _log.error("[E-VIBES] Listener move error (entryId=" + updated.getFileEntryId() + ")", e);
            }
        } else if (status == WorkflowConstants.STATUS_DENIED) {
            try {
                deleteOnce(updated);
            } catch (Exception e) {
                _log.error("[E-VIBES] Listener delete error (entryId=" + updated.getFileEntryId() + ")", e);
            }
        }
    }

    /* ---------- Helpers ---------- */

    private void moveOnce(DLFileEntry pdf) throws Exception {
        long pdfId = pdf.getFileEntryId();
        long currentFolderId = pdf.getFolderId();

        Serializable destObj = pdf.getExpandoBridge().getAttribute(COL_DEST, false);
        Serializable coverObj = pdf.getExpandoBridge().getAttribute(COL_COVER_ID, false);

        long destFolderId = ((Number) destObj).longValue();
        long coverId = (coverObj instanceof Number) ? ((Number) coverObj).longValue() : 0;

        _log.info("[E-VIBES] Preparing to move. Read Expando values: destFolderId=" + destFolderId + ", coverId=" + coverId);

        /* already moved? */
        if (currentFolderId == destFolderId) {
            _log.warn("[E-VIBES] File entry " + pdfId + " is already in the destination folder. Aborting move.");
            return;
        }

        _log.info("[E-VIBES] APPROVED - moving PDF=" + pdfId +
            ", cover=" + coverId + " to destination folderId=" + destFolderId);

        ServiceContext sc = new ServiceContext();
        // It's good practice to set the user ID for audit purposes
        sc.setUserId(pdf.getUserId());

        DLFileEntryLocalServiceUtil.moveFileEntry(
            pdf.getUserId(), pdfId, destFolderId, sc);

        if (coverId > 0) {
            DLFileEntryLocalServiceUtil.moveFileEntry(
                pdf.getUserId(), coverId, destFolderId, sc);
        } else {
            _log.warn("[E-VIBES] No valid coverId found to move for PDF " + pdfId);
        }

        _log.info("[E-VIBES] Move complete for PDF (entryId=" + pdfId + ")");
    }

    private void deleteOnce(DLFileEntry pdf) throws Exception {
        long pdfId = pdf.getFileEntryId();

        Serializable coverObj = pdf.getExpandoBridge()
            .getAttribute(COL_COVER_ID, false);

        long coverId = (coverObj instanceof Number) ?
            ((Number) coverObj).longValue() : 0;

        _log.info("[E-VIBES] DENIED - deleting PDF=" + pdfId +
            (coverId > 0 ? ", cover=" + coverId : ""));

        DLFileEntryLocalServiceUtil.deleteFileEntry(pdfId);
        if (coverId > 0) {
            DLFileEntryLocalServiceUtil.deleteFileEntry(coverId);
        }
    }
}