package com.chunyuw.http.service;

import com.chunyuw.common.constant.HttpStatus;
import com.chunyuw.common.response.ApiResponse;
import org.apache.http.HttpEntity;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;

/**
 * HTTP客户端工具类
 * 提供常用的HTTP请求方法，包括GET、POST、文件下载、文件上传等功能
 * 基于Apache HttpClient实现，支持连接池管理和SSL配置
 *
 * @author reagan
 */
public class HttpClientUtil {

    /**
     * HTTP客户端实例
     * 用于执行HTTP请求，支持连接池和SSL配置
     */
    private final CloseableHttpClient httpClient;

    /**
     * 构造函数
     *
     * @param httpClient HTTP客户端实例
     */
    public HttpClientUtil(CloseableHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    /**
     * 发送GET请求
     *
     * @param url     请求URL
     * @param headers 请求头信息
     * @return 响应结果
     */
    public ApiResponse<String> get(String url, Map<String, String> headers) {
        HttpGet request = new HttpGet(url);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        return executeForString(request);
    }

    /**
     * 发送带查询参数的GET请求
     *
     * @param url         请求URL
     * @param queryParams 查询参数
     * @param headers     请求头信息
     * @return 响应结果
     */
    public ApiResponse<String> get(String url, Map<String, String> queryParams, Map<String, String> headers) {
        String fullUrl = buildUrlWithParams(url, queryParams);
        return get(fullUrl, headers);
    }

    /**
     * 发送JSON格式的POST请求
     *
     * @param url      请求URL
     * @param jsonBody JSON请求体
     * @param headers  请求头信息
     * @return 响应结果
     */
    public ApiResponse<String> postJson(String url, String jsonBody, Map<String, String> headers) {
        HttpPost post = new HttpPost(url);
        StringEntity entity = new StringEntity(jsonBody == null ? "" : jsonBody, ContentType.APPLICATION_JSON);
        post.setEntity(entity);
        if (headers != null) {
            headers.forEach(post::addHeader);
        }
        return executeForString(post);
    }

    /**
     * 发送表单格式的POST请求
     *
     * @param url     请求URL
     * @param form    表单数据
     * @param headers 请求头信息
     * @return 响应结果
     */
    public ApiResponse<String> postForm(String url, Map<String, String> form, Map<String, String> headers) {
        HttpPost post = new HttpPost(url);
        try {
            ArrayList<BasicNameValuePair> pairs = new ArrayList<>();
            if (form != null) {
                for (Map.Entry<String, String> entry : form.entrySet()) {
                    pairs.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
                }
            }
            post.setEntity(new UrlEncodedFormEntity(pairs, StandardCharsets.UTF_8));
            if (headers != null) headers.forEach(post::addHeader);
            return executeForString(post);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.ERROR, e.getMessage());
        }
    }

    /**
     * 下载文件到本地
     *
     * @param url        文件URL
     * @param headers    请求头信息
     * @param targetFile 目标文件
     * @return 下载结果
     */
    public ApiResponse<File> downloadToFile(String url, Map<String, String> headers, File targetFile) {
        HttpGet get = new HttpGet(url);
        if (headers != null) {
            headers.forEach(get::addHeader);
        }
        try (CloseableHttpResponse response = httpClient.execute(get)) {
            int statusCode = response.getStatusLine().getStatusCode();
            if (statusCode >= 200 && statusCode < 300) {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    try (InputStream is = entity.getContent(); FileOutputStream os = new FileOutputStream(targetFile)) {
                        byte[] buffer = new byte[8192];
                        int len;
                        while ((len = is.read(buffer)) != -1) {
                            os.write(buffer, 0, len);
                        }
                    }
                    EntityUtils.consumeQuietly(entity);
                }
                return ApiResponse.success(targetFile);
            }
            return ApiResponse.error(statusCode, "HTTP download failed");
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.ERROR, e.getMessage());
        }
    }

    /**
     * 上传文件
     *
     * @param url           上传URL
     * @param formFields    表单字段
     * @param fileFieldName 文件字段名
     * @param file          要上传的文件
     * @param headers       请求头信息
     * @return 上传结果
     */
    public ApiResponse<String> uploadFile(String url, Map<String, String> formFields, String fileFieldName, File file, Map<String, String> headers) {
        HttpPost post = new HttpPost(url);
        MultipartEntityBuilder builder = MultipartEntityBuilder.create()
                .addPart(fileFieldName, new FileBody(file));
        if (formFields != null) {
            formFields.forEach((k, v) -> builder.addTextBody(k, v, ContentType.TEXT_PLAIN.withCharset(StandardCharsets.UTF_8)));
        }
        post.setEntity(builder.build());
        if (headers != null) headers.forEach(post::addHeader);
        return executeForString(post);
    }

    /**
     * 执行HTTP请求并返回字符串响应
     *
     * @param request HTTP请求对象
     * @return 响应结果
     */
    private ApiResponse<String> executeForString(HttpUriRequest request) {
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getStatusLine().getStatusCode();
            HttpEntity entity = response.getEntity();
            String body = entity == null ? "" : EntityUtils.toString(entity, StandardCharsets.UTF_8);
            if (statusCode >= 200 && statusCode < 300) {
                return ApiResponse.success(body);
            }
            return ApiResponse.error(statusCode, body.isEmpty() ? "HTTP request failed" : body);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.ERROR, e.getMessage());
        }
    }

    /**
     * 构建带查询参数的URL
     *
     * @param url         原始URL
     * @param queryParams 查询参数
     * @return 完整的URL
     */
    private String buildUrlWithParams(String url, Map<String, String> queryParams) {
        if (queryParams == null || queryParams.isEmpty()) {
            return url;
        }
        StringBuilder sb = new StringBuilder(url);
        sb.append(url.contains("?") ? "&" : "?");
        boolean first = true;
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            if (!first) sb.append('&');
            first = false;
            sb.append(encode(entry.getKey())).append('=').append(encode(entry.getValue()));
        }
        return sb.toString();
    }

    /**
     * URL编码
     *
     * @param value 要编码的值
     * @return 编码后的值
     */
    private String encode(String value) {
        try {
            return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            return value;
        }
    }
}


