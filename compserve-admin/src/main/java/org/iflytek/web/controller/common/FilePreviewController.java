package org.iflytek.web.controller.common;

import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.common.utils.file.QiniuUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.iflytek.common.utils.SecurityUtils;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/common/preview")
public class FilePreviewController {

    private static final Logger log = LoggerFactory.getLogger(FilePreviewController.class);

    @Autowired
    private QiniuUtils qiniuUtils;

    /**
     * Proxy file content to avoid CORS or for secure access
     */
    @PreAuthorize("@ss.hasRole('teacher') or @ss.hasRole('student') or @ss.hasRole('admin')")
    @GetMapping("/url")
    public void getFile(@RequestParam("url") String url, HttpServletResponse response) {
        try {
            // If it's a private Qiniu URL, we might need to sign it if not already signed
            // But usually the frontend passes a signed URL or we sign it here.
            // Assuming the URL passed is accessible (or we sign it)
            String signedUrl = url;
            if (url.contains("?")) {
                 // already signed or has params
            } else {
                 signedUrl = qiniuUtils.getPrivateUrl(url);
            }

            URL remoteUrl = new URL(signedUrl);
            HttpURLConnection conn = (HttpURLConnection) remoteUrl.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(30000);

            response.setContentType(conn.getContentType());
            response.setContentLength(conn.getContentLength());
            
            IOUtils.copy(conn.getInputStream(), response.getOutputStream());
        } catch (Exception e) {
            log.error("Proxy file failed", e);
            response.setStatus(500);
        }
    }

    /**
     * Get ZIP file tree structure
     */
    @PreAuthorize("@ss.hasRole('teacher') or @ss.hasRole('student') or @ss.hasRole('admin')")
    @GetMapping("/zip/tree")
    public AjaxResult getZipTree(@RequestParam("url") String url) {
        Path tempFile = null;
        try {
            String signedUrl = url.contains("?") ? url : qiniuUtils.getPrivateUrl(url);
            
            // Download to temp
            tempFile = Files.createTempFile("preview_zip_", ".zip");
            URL remoteUrl = new URL(signedUrl);
            FileUtils.copyURLToFile(remoteUrl, tempFile.toFile());

            List<Map<String, Object>> tree = new ArrayList<>();
            try {
                // Try UTF-8 first (default)
                readZipEntries(tempFile.toFile(), tree, StandardCharsets.UTF_8);
            } catch (IllegalArgumentException | java.util.zip.ZipException e) {
                // If failed, try GBK
                log.warn("Read ZIP with UTF-8 failed, retrying with GBK: {}", e.getMessage());
                tree.clear();
                readZipEntries(tempFile.toFile(), tree, Charset.forName("GBK"));
            }
            
            // Convert flat list to tree if needed, or just return list and let frontend handle
            return AjaxResult.success(tree);

        } catch (Exception e) {
            log.error("Read ZIP failed", e);
            return AjaxResult.error("Read ZIP failed: " + e.getMessage());
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {}
            }
        }
    }

    private void readZipEntries(File file, List<Map<String, Object>> tree, Charset charset) throws IOException {
        try (ZipFile zipFile = new ZipFile(file, charset)) {
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                Map<String, Object> node = new HashMap<>();
                node.put("path", entry.getName());
                node.put("isDirectory", entry.isDirectory());
                node.put("size", entry.getSize());
                tree.add(node);
            }
        }
    }

    /**
     * Convert Office file to PDF and stream back
     */
    @PreAuthorize("@ss.hasRole('teacher') or @ss.hasRole('student') or @ss.hasRole('admin')")
    @GetMapping("/convert/pdf")
    public void convertToPdf(@RequestParam("url") String url, HttpServletResponse response) {
        Path tempIn = null;
        Path tempOutDir = null;
        try {
            String signedUrl = url.contains("?") ? url : qiniuUtils.getPrivateUrl(url);
            String extension = StringUtils.substringAfterLast(url.split("\\?")[0], ".");
            if (StringUtils.isEmpty(extension)) extension = "tmp";

            tempIn = Files.createTempFile("preview_office_", "." + extension);
            FileUtils.copyURLToFile(new URL(signedUrl), tempIn.toFile());

            tempOutDir = Files.createTempDirectory("preview_pdf_out_");

            // Command: soffice --headless --convert-to pdf --outdir <dir> <file>
            List<String> command = new ArrayList<>();
            // Assume 'soffice' is in PATH. On Windows it might be 'soffice.exe'
            String os = System.getProperty("os.name").toLowerCase();
            String sofficeCommand = "soffice";
            
            if (os.contains("win")) {
                // Try to find soffice in common paths if not in PATH
                String[] commonPaths = {
                    "C:\\Program Files\\LibreOffice\\program\\soffice.exe",
                    "C:\\Program Files (x86)\\LibreOffice\\program\\soffice.exe"
                };
                for (String path : commonPaths) {
                    if (Files.exists(Path.of(path))) {
                        sofficeCommand = path;
                        break;
                    }
                }
                
                command.add("cmd");
                command.add("/c");
                command.add(sofficeCommand); 
            } else {
                command.add("soffice");
            }
            command.add("--headless");
            command.add("--convert-to");
            command.add("pdf");
            command.add("--outdir");
            command.add(tempOutDir.toString());
            command.add(tempIn.toAbsolutePath().toString());

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            // Capture output
            String output = IOUtils.toString(process.getInputStream(), StandardCharsets.UTF_8);
            
            // Wait for completion (timeout 30s)
            boolean finished = process.waitFor(30, TimeUnit.SECONDS);
            if (!finished) {
                process.destroy();
                throw new IOException("Conversion timed out. Output: " + output);
            }
            
            int exitCode = process.exitValue();
            if (exitCode != 0) {
                throw new IOException("Conversion process failed with exit code " + exitCode + ". Output: " + output);
            }

            // Find result file
            String originalName = tempIn.getFileName().toString();
            // LibreOffice usually keeps the name but changes extension
            String pdfName = originalName.substring(0, originalName.lastIndexOf(".")) + ".pdf";
            Path pdfPath = tempOutDir.resolve(pdfName);

            if (Files.exists(pdfPath)) {
                response.setContentType("application/pdf");
                Files.copy(pdfPath, response.getOutputStream());
            } else {
                // Fallback: check if any pdf was created
                try (var stream = Files.list(tempOutDir)) {
                    Optional<Path> anyPdf = stream.filter(p -> p.toString().endsWith(".pdf")).findFirst();
                    if (anyPdf.isPresent()) {
                        response.setContentType("application/pdf");
                        Files.copy(anyPdf.get(), response.getOutputStream());
                    } else {
                        throw new IOException("PDF conversion failed, output not found. Process Output: " + output);
                    }
                }
            }

        } catch (Exception e) {
            log.error("Convert to PDF failed", e);
            response.setStatus(500);
            try {
                response.getWriter().write("Conversion failed: " + e.getMessage());
            } catch (IOException ignored) {}
        } finally {
            try {
                if (tempIn != null) Files.deleteIfExists(tempIn);
                if (tempOutDir != null) FileUtils.deleteDirectory(tempOutDir.toFile());
            } catch (IOException ignored) {}
        }
    }
}
