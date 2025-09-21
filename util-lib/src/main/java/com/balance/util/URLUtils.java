package com.balance.util;

//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class URLUtils {
    private static final Logger logger = LoggerFactory.getLogger(URLUtils.class);

    public static String get(String url) throws IOException {
        return null;
//        return URLUtils.get(url, new HashMap<>(), Charset.defaultCharset());
    }

    public static String get(String url, Map<String, String> headers) throws IOException {
//        return URLUtils.get(url, headers, Charset.defaultCharset());
        return null;
    }

    public static String get(String url, Map<String, String> headers, Charset charset) throws IOException {
        return null;
//        logger.info("Calling [GET] URL: {}, the request headers are {}", url, headers);
//        HttpURLConnection connection = null;
//        BufferedReader in = null;
//        try {
//            URL website = new URL(url);
//            connection = (HttpURLConnection) website.openConnection();
//            connection.setRequestMethod("GET");
//
//            for (String key : headers.keySet()) {
//                String value = headers.get(key);
//                if (StringUtils.isAnyBlank(key, value))
//                    continue;
//                connection.setRequestProperty(key, value);
//            }
//            in = new BufferedReader(new InputStreamReader(connection.getInputStream(),
//                    charset == null ? StandardCharsets.UTF_8 : charset));
//            String inputLine;
//            StringBuilder content = new StringBuilder();
//            while ((inputLine = in.readLine()) != null) {
//                content.append(inputLine);
//            }
//            return content.toString();
//        } catch (Exception e) {
//            logger.error("Error when call {}, error is ", url, e);
//            throw new RuntimeException();
//        } finally {
//            if (in != null)
//                in.close();
//            if (connection != null)
//                connection.disconnect();
//        }
    }

    public static Map<String, Object> post(String url, Map<String, String> headers, Map<String, Object> data, Charset charset) throws IOException {
//        logger.info("Calling [POST] URL: {}, the request headers are {}, the data is {}", url, headers, data);
//        HttpURLConnection connection = null;
//        try {
//            URL website = new URL(url);
//            connection = (HttpURLConnection) website.openConnection();
//            connection.setRequestMethod("POST");
//            connection.setUseCaches(false);
//            connection.setInstanceFollowRedirects(true);
//            connection.setDoOutput(true);
//            connection.setDoInput(true);
//            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
//            connection.setRequestProperty("connection", "keep-alive");
//            connection.setRequestProperty("Accept", "application/json");
//            for (String key : headers.keySet()) {
//                String value = headers.get(key);
//                if (StringUtils.isAnyBlank(key, value))
//                    continue;
//                connection.setRequestProperty(key, value);
//            }
//            try (OutputStream os = connection.getOutputStream()) {
//                os.write(JsonUtils.toJson(data).getBytes(StandardCharsets.UTF_8));
//            }
//
//            int status = connection.getResponseCode();
//            InputStream inputStream = (status >= 200 && status < 300)
//                    ? connection.getInputStream()
//                    : connection.getErrorStream();
//
//            try (BufferedReader br = new BufferedReader(
//                    new InputStreamReader(inputStream,
//                            charset == null ? StandardCharsets.UTF_8 : charset))) {
//
//                StringBuilder response = new StringBuilder();
//                String line;
//                while ((line = br.readLine()) != null) {
//                    response.append(line.trim());
//                }
//
//                return JsonUtils.fromJson(response.toString());
//            }
//        } catch (Exception e) {
//            logger.error("Error when post url: {}", url, e);
//            throw e;
//        } finally {
//            if (connection != null) {
//                connection.disconnect();
//            }
//        }
        return null;
    }

    public static void download(String url, String filePath) throws IOException {
//        File file = new File(filePath);
//        if (file.exists()) {
//            logger.warn("file - {} exists, stop download", filePath);
//            return;
//        }
//        FileUtils.mkdir(file.getParent());
//        URL website = new URL(url);
//        try (ReadableByteChannel rbc = Channels.newChannel(website.openStream());
//             FileOutputStream fos = new FileOutputStream(file)) {
//            long transferred = fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
//            logger.info("Download completed, total bytes: {}, path: {}", transferred, filePath);
//        } catch (IOException e) {
//            logger.error("Download failed, url: {}, path: {}", url, filePath, e);
//            if (file.exists()) {
//                boolean deleted = file.delete();
//                if (!deleted) {
//                    logger.warn("Failed to delete incomplete file: {}", filePath);
//                }
//            }
//            throw e;
//        }
    }
}
