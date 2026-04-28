package com.hrportal.pfp.upload.action;

import com.hrportal.pfp.upload.constants.ProfilePicturePortletKeys;

import com.liferay.portal.kernel.exception.NoSuchUserException;

import com.liferay.portal.kernel.model.User;

import com.liferay.portal.kernel.portlet.bridges.mvc.BaseMVCActionCommand;

import com.liferay.portal.kernel.portlet.bridges.mvc.MVCActionCommand;

import com.liferay.portal.kernel.service.UserLocalService;

import com.liferay.portal.kernel.theme.ThemeDisplay;

import com.liferay.portal.kernel.upload.UploadPortletRequest;

import com.liferay.portal.kernel.util.PortalUtil;

import com.liferay.portal.kernel.util.WebKeys;

import com.liferay.portal.kernel.log.Log;

import com.liferay.portal.kernel.log.LogFactoryUtil;

import java.awt.Color;

import java.awt.Graphics2D;

import java.awt.image.BufferedImage;

import java.io.ByteArrayOutputStream;

import java.io.File;

import java.util.Iterator;

import javax.imageio.IIOImage;

import javax.imageio.ImageIO;

import javax.imageio.ImageWriteParam;

import javax.imageio.ImageWriter;

import javax.imageio.stream.ImageOutputStream;

import javax.portlet.ActionRequest;

import javax.portlet.ActionResponse;

import org.osgi.service.component.annotations.Component;

import org.osgi.service.component.annotations.Reference;

@Component(

    immediate = true,

    property = {

        "javax.portlet.name=" + ProfilePicturePortletKeys.PROFILE_PICTURE,

        "mvc.command.name=/upload_profiles"

    },

    service = MVCActionCommand.class

)

public class UploadProfilesMVCActionCommand extends BaseMVCActionCommand {

    private static final Log _log = LogFactoryUtil.getLog(UploadProfilesMVCActionCommand.class);

    private static final long MAX_FILE_SIZE = 1048576; // 1 MB in bytes

    @Reference

    private UserLocalService _userLocalService;

    @Override

    protected void doProcessAction(ActionRequest actionRequest, ActionResponse actionResponse) throws Exception {

        ThemeDisplay themeDisplay = (ThemeDisplay) actionRequest.getAttribute(WebKeys.THEME_DISPLAY);

        long companyId = themeDisplay.getCompanyId();

        UploadPortletRequest uploadRequest = PortalUtil.getUploadPortletRequest(actionRequest);

        File[] files = uploadRequest.getFiles("profileImages");

        String[] fileNames = uploadRequest.getFileNames("profileImages");

        if (files == null || files.length == 0) {

            _log.warn("No files were uploaded.");

            return;

        }

        int successCount = 0;

        int skipCount = 0;

        for (int i = 0; i < files.length; i++) {

            File file = files[i];

            String fileName = fileNames[i];

            if (file == null || !file.exists()) continue;

            // 1. Check size (< 1MB)

            if (file.length() > MAX_FILE_SIZE) {

                _log.warn("File " + fileName + " exceeds 1MB limit. Skipping.");

                skipCount++;

                continue;

            }

            // 2. Extract screenName from filename (remove extension)

            String screenName = extractScreenName(fileName);

            if (screenName.isEmpty()) continue;

            // 3. Check if user exists

            User user;

            try {

                user = _userLocalService.getUserByScreenName(companyId, screenName);

            } catch (NoSuchUserException e) {

                _log.info("User with screenName " + screenName + " not found. Skipping.");

                skipCount++;

                continue;

            }

            // 4. Auto Compress Image

            byte[] compressedBytes = compressImageToJpeg(file);

            if (compressedBytes == null || compressedBytes.length == 0) {

                _log.error("Failed to compress image: " + fileName);

                skipCount++;

                continue;

            }

            // 5. Update Profile Picture in Liferay

            _userLocalService.updatePortrait(user.getUserId(), compressedBytes);

            successCount++;

            _log.info("Successfully updated profile picture for: " + screenName);

        }

        // Pass counts back to JSP if needed

        actionRequest.setAttribute("successCount", successCount);

        actionRequest.setAttribute("skipCount", skipCount);

    }

    private String extractScreenName(String fileName) {

        if (fileName == null || fileName.isEmpty()) return "";

        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex > 0) {

            return fileName.substring(0, dotIndex);

        }

        return fileName;

    }

    private byte[] compressImageToJpeg(File inputFile) {

        try {

            BufferedImage image = ImageIO.read(inputFile);

            if (image == null) return null;

            // Strip alpha channel (transparency) by drawing it onto a white background RGB image

            // This prevents visual corruption (black/pink backgrounds) when compressing PNG/GIFs into JPEG.

            BufferedImage rgbImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);

            Graphics2D g = rgbImage.createGraphics();

            g.drawImage(image, 0, 0, Color.WHITE, null);

            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");

            if (!writers.hasNext()) {

                throw new IllegalStateException("No JPEG writers found");

            }

            ImageWriter writer = writers.next();

            try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {

                writer.setOutput(ios);

                ImageWriteParam param = writer.getDefaultWriteParam();

                if (param.canWriteCompressed()) {

                    param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);

                    param.setCompressionQuality(0.6f); // 60% quality compression (adjust as needed)

                }

                writer.write(null, new IIOImage(rgbImage, null, null), param);

            } finally {

                writer.dispose();

            }

            return baos.toByteArray();

        } catch (Exception e) {

            _log.error("Error compressing image file", e);

            return null;

        }

    }

}
 