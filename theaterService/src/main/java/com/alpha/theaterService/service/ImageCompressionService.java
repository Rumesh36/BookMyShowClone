
package com.alpha.theaterService.service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.alpha.theaterService.exception.ImageCompressionException;

@Service
public class ImageCompressionService {

    private static final float WEBP_QUALITY = 0.82f;
    private static final long MAX_FILE_SIZE = 15 * 1024 * 1024;
    private static final long MAX_IMAGE_PIXELS = 40_000_000L;

    public byte[] compressPoster(MultipartFile file) {
        return compress(file, 600, 900);
    }

    public byte[] compressBackdrop(MultipartFile file) {
        return compress(file, 1600, 900);
    }

    public byte[] compress(
            MultipartFile file,
            int maxWidth,
            int maxHeight) {

        try {
            // Validate uploaded file
            if (file == null || file.isEmpty()) {
                throw new ImageCompressionException(
                        "Image file is empty.");
            }

            if (file.getSize() > MAX_FILE_SIZE) {
                throw new ImageCompressionException(
                        "Image size must not exceed 15 MB.");
            }

            if (maxWidth <= 0 || maxHeight <= 0) {
                throw new ImageCompressionException(
                        "Maximum dimensions must be positive.");
            }

            // Read uploaded image
            BufferedImage originalImage = ImageIO.read(
                    new ByteArrayInputStream(file.getBytes()));

            if (originalImage == null) {
                throw new ImageCompressionException(
                        "Invalid or unsupported image format.");
            }

            // Validate image dimensions
            long pixels = (long) originalImage.getWidth()
                    * originalImage.getHeight();

            if (pixels > MAX_IMAGE_PIXELS) {
                throw new ImageCompressionException(
                        "Image dimensions are too large.");
            }

            // Calculate resized dimensions while preserving aspect ratio
            double scale = Math.min(
                    1.0,
                    Math.min(
                            (double) maxWidth / originalImage.getWidth(),
                            (double) maxHeight / originalImage.getHeight()
                    )
            );

            int newWidth = Math.max(
                    1, (int) Math.round(originalImage.getWidth() * scale));

            int newHeight = Math.max(
                    1, (int) Math.round(originalImage.getHeight() * scale));

            // Preserve transparency
            int imageType = originalImage.getColorModel().hasAlpha()
                    ? BufferedImage.TYPE_INT_ARGB
                    : BufferedImage.TYPE_INT_RGB;

            BufferedImage resizedImage = new BufferedImage(
                    newWidth, newHeight, imageType);

            Graphics2D graphics = resizedImage.createGraphics();

            try {
                graphics.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                graphics.setRenderingHint(
                        RenderingHints.KEY_RENDERING,
                        RenderingHints.VALUE_RENDER_QUALITY);

                graphics.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                graphics.drawImage(
                        originalImage,
                        0,
                        0,
                        newWidth,
                        newHeight,
                        null);

            } finally {
                graphics.dispose();
            }

            // Find WebP writer
            ImageWriter writer = ImageIO
                    .getImageWritersByFormatName("webp")
                    .hasNext()
                    ? ImageIO.getImageWritersByFormatName("webp").next()
                    : null;

            if (writer == null) {
                throw new ImageCompressionException(
                        "WebP encoder is unavailable. Check the Maven dependency.");
            }

            // Convert image to WebP
            try (ByteArrayOutputStream output =
                         new ByteArrayOutputStream();
                 ImageOutputStream imageOutput =
                         ImageIO.createImageOutputStream(output)) {

                if (imageOutput == null) {
                    throw new ImageCompressionException(
                            "Could not create image output stream.");
                }

                writer.setOutput(imageOutput);

                ImageWriteParam parameters = writer.getDefaultWriteParam();

                if (parameters.canWriteCompressed()) {
                    parameters.setCompressionMode(
                            ImageWriteParam.MODE_EXPLICIT);

                    // Required by this WebP encoder before setting quality
                    parameters.setCompressionType("Lossy");

                    parameters.setCompressionQuality(WEBP_QUALITY);
                }

                writer.write(
                        null,
                        new IIOImage(resizedImage, null, null),
                        parameters);

                imageOutput.flush();

                byte[] compressedImage = output.toByteArray();

                if (compressedImage.length == 0) {
                    throw new ImageCompressionException(
                            "WebP conversion produced an empty image.");
                }

                return compressedImage;

            } finally {
                writer.dispose();
            }

        } catch (ImageCompressionException e) {
            e.printStackTrace();
            throw e;

        } catch (IOException e) {
            e.printStackTrace();
            throw new ImageCompressionException(
                    "Failed to read or compress the uploaded image.", e);

        } catch (Exception e) {
            e.printStackTrace();
            throw new ImageCompressionException(
                    "Unexpected error occurred during image compression.", e);
        }
    }
}
