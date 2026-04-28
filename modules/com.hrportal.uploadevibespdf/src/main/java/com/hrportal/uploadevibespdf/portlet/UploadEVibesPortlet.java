package com.hrportal.uploadevibespdf.portlet;

import com.hrportal.uploadevibespdf.constants.UploadEVibesPortletKeys;

import com.hrportal.uploadevibespdf.util.FolderUtil;

import com.liferay.document.library.kernel.model.DLFileEntry;

import com.liferay.document.library.kernel.model.DLFolderConstants;

import com.liferay.document.library.kernel.service.DLAppServiceUtil;

import com.liferay.expando.kernel.model.ExpandoColumnConstants;

import com.liferay.expando.kernel.service.ExpandoColumnLocalServiceUtil;

import com.liferay.expando.kernel.service.ExpandoTableLocalServiceUtil;

import com.liferay.petra.string.StringPool;

import com.liferay.portal.kernel.exception.PortalException;

import com.liferay.portal.kernel.log.Log;

import com.liferay.portal.kernel.log.LogFactoryUtil;

import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;

import com.liferay.portal.kernel.repository.model.FileEntry;

import com.liferay.portal.kernel.service.ServiceContext;

import com.liferay.portal.kernel.servlet.SessionErrors;

import com.liferay.portal.kernel.servlet.SessionMessages;

import com.liferay.portal.kernel.theme.ThemeDisplay;

import com.liferay.portal.kernel.upload.UploadPortletRequest;

import com.liferay.portal.kernel.util.MimeTypesUtil;

import com.liferay.portal.kernel.util.ParamUtil;

import com.liferay.portal.kernel.util.PortalUtil;

import com.liferay.portal.kernel.util.WebKeys;

import com.liferay.portal.kernel.workflow.WorkflowConstants;

import java.io.File;

import java.io.IOException;

import java.time.Year;

import java.util.HashMap;

import javax.portlet.ActionRequest;

import javax.portlet.ActionResponse;

import javax.portlet.Portlet;

import javax.portlet.PortletException;

import org.osgi.service.component.annotations.Component;

/**
 * 
 * Uploads PDF + cover into /E Vibes/_temp/... and submits PDF to workflow.
 * 
 * Expando LONG fields tell a listener where to move/delete on approval/reject.
 * 
 */

@Component(

		immediate = true,

		property = {

				"com.liferay.portlet.display-category=category.sample",

				"com.liferay.portlet.header-portlet-css=/css/main.css",

				"com.liferay.portlet.instanceable=true",

				"mvc.command.name.default=/evibes/upload",

				"javax.portlet.init-param.template-path=/",

				"javax.portlet.init-param.view-template=/view.jsp",

				"javax.portlet.display-name=UploadEVibes",

				"javax.portlet.name=" + UploadEVibesPortletKeys.UPLOADEVIBES,

				"javax.portlet.resource-bundle=content.Language",

				"javax.portlet.security-role-ref=power-user,user"

		},

		service = Portlet.class

)

public class UploadEVibesPortlet extends MVCPortlet {

	private static final String ROOT_FOLDER_NAME = "E Vibes";

	private static final String EXPANDO_TABLE = "CUSTOM_FIELDS";

	private static final String COL_DEST = "destFolderId";

	private static final String COL_COVER_ID = "coverImageFileEntryId";

	private static final Log _log =

			LogFactoryUtil.getLog(UploadEVibesPortlet.class);

	/* ---------- Expando helpers ---------- */

	private void ensureExpando(long companyId) throws PortalException {

		long tableId = ExpandoTableLocalServiceUtil.addDefaultTable(

				companyId, DLFileEntry.class.getName()).getTableId();

		addColumnIfMissing(tableId, COL_DEST, ExpandoColumnConstants.LONG);

		addColumnIfMissing(tableId, COL_COVER_ID, ExpandoColumnConstants.LONG);

	}

	private void addColumnIfMissing(long tableId, String name, int type)

			throws PortalException {

		try {

			ExpandoColumnLocalServiceUtil.getColumn(tableId, name);

		}

		catch (Exception noColumn) {

			ExpandoColumnLocalServiceUtil.addColumn(tableId, name, type);

			_log.info("[E-VIBES]  Expando column created: " + name);

		}

	}

	/* ---------- Main action ---------- */

	@SuppressWarnings("deprecation")

	@Override

	public void processAction(

			ActionRequest actionRequest, ActionResponse actionResponse)

			throws IOException, PortletException {

		UploadPortletRequest upr =

				PortalUtil.getUploadPortletRequest(actionRequest);

		ThemeDisplay td =

				(ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);

		_log.info("[E-VIBES]  Begin upload (user=" + td.getUserId() + ")");

		/* Ensure Expando infrastructure */

		try {

			ensureExpando(td.getCompanyId());

		}

		catch (PortalException pe) {

			_log.error("[E-VIBES]  Expando setup failed", pe);

			SessionErrors.add(actionRequest, "upload-failed");

			return;

		}

		/* Build serialisable ServiceContexts */

		ServiceContext sc = new ServiceContext();

		sc.setCompanyId(td.getCompanyId());

		sc.setScopeGroupId(td.getScopeGroupId());

		sc.setUserId(td.getUserId());

		sc.setAddGroupPermissions(true);

		sc.setAddGuestPermissions(true);

		sc.setWorkflowAction(WorkflowConstants.ACTION_PUBLISH); // PDF → Pending

		sc.setAttributes(new HashMap<>());

		ServiceContext scCover = (ServiceContext) sc.clone();

		scCover.setWorkflowAction(WorkflowConstants.ACTION_SAVE_DRAFT); // Cover → Draft

		/* Form inputs */

		String title = ParamUtil.getString(upr, "title");

		String description = ParamUtil.getString(upr, "description");

		File pdfFile = upr.getFile("file");

		String pdfName = upr.getFileName("file");

		String pdfMime = MimeTypesUtil.getContentType(pdfFile);

		File coverFile = upr.getFile("coverImage");

		String coverName = upr.getFileName("coverImage");

		String coverMime = MimeTypesUtil.getContentType(coverFile);

		try {

			long groupId = td.getScopeGroupId();

			/* Real folder hierarchy -> /E Vibes/<year>/<title>/ */

			long rootId = FolderUtil.getOrCreate(

					groupId, DLFolderConstants.DEFAULT_PARENT_FOLDER_ID,

					ROOT_FOLDER_NAME, sc);

			long yearId = FolderUtil.getOrCreate(

					groupId, rootId, Year.now().toString(), sc);

			long liveId = FolderUtil.getOrCreate(

					groupId, yearId, title, sc);

			_log.info("[E-VIBES]  Live folderId=" + liveId);

			/* Temp staging hierarchy -> /E Vibes/_temp/<year>/<title>/ */

			long tempRoot = FolderUtil.getOrCreate(groupId, rootId, "review and rejected", sc);

			long tempYear = FolderUtil.getOrCreate(groupId, tempRoot, Year.now().toString(), sc);

			long tempId = FolderUtil.getOrCreate(groupId, tempYear, title, sc);

			_log.info("[E-VIBES]  Temp folderId=" + tempId);

			/* Upload PDF (Pending) */

			FileEntry pdfEntry = DLAppServiceUtil.addFileEntry(

					groupId, tempId, pdfName, pdfMime,

					title, description, StringPool.BLANK,

					pdfFile, sc);

			_log.info("[E-VIBES]  PDF uploaded → workflow (fileEntryId="

					+ pdfEntry.getFileEntryId() + ")");

			/* Upload cover (Draft) */

			FileEntry coverEntry = DLAppServiceUtil.addFileEntry(

					groupId, tempId, coverName, coverMime,

					title + " – cover", "Cover image for " + title,

					StringPool.BLANK, coverFile, scCover);

			_log.info("[E-VIBES]  Cover uploaded (fileEntryId="

					+ coverEntry.getFileEntryId() + ")");

			/* Write Expando values (LONG) without permission check */

			pdfEntry.getExpandoBridge().setAttribute(COL_DEST, liveId, false);

			pdfEntry.getExpandoBridge().setAttribute(

					COL_COVER_ID, coverEntry.getFileEntryId(), false);

			_log.info("[E-VIBES]  Expando set: dest=" + liveId +

					", cover=" + coverEntry.getFileEntryId());

		}

		catch (PortalException e) {

			_log.error("[E-VIBES]  Upload failed", e);

			SessionErrors.add(actionRequest, "upload-failed");

			actionResponse.setRenderParameter("mvcPath", "view.jsp");

			return;

		}

		_log.info("[E-VIBES]  Upload finished OK (title=" + title + ")");

		SessionMessages.add(actionRequest, "upload-ok");

		actionResponse.setRenderParameter("mvcPath", "view.jsp");

	}

}
