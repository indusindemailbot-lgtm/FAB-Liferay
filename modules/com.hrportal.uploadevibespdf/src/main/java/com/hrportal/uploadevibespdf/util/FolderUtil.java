package com.hrportal.uploadevibespdf.util;

import com.liferay.document.library.kernel.exception.NoSuchFolderException;

import com.liferay.document.library.kernel.service.DLAppServiceUtil;

import com.liferay.portal.kernel.exception.PortalException;

import com.liferay.portal.kernel.repository.model.Folder;     

import com.liferay.portal.kernel.service.ServiceContext;

import com.liferay.petra.string.StringPool;      

public class FolderUtil {

	 private FolderUtil() {}   // static helper
 
	    public static long getOrCreate(

	            long groupId, long parentFolderId, String name, ServiceContext sc)

	            throws PortalException {
 
	        try {

	            Folder folder = DLAppServiceUtil.getFolder(groupId, parentFolderId, name);

	            return folder.getFolderId();
 
	        } catch (NoSuchFolderException nf) {         // not found → create it

	            Folder newFolder = DLAppServiceUtil.addFolder(

	                    StringPool.BLANK,                // externalReferenceCode (7.4+)

	                    groupId,

	                    parentFolderId,

	                    name,

	                    StringPool.BLANK,                // description

	                    sc);
 
	            return newFolder.getFolderId();

	        }

	    }

}

 