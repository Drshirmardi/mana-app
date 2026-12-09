package com.android.volley.toolbox;

import android.os.SystemClock;
import com.android.volley.AuthFailureError;
import com.android.volley.Cache;
import com.android.volley.Network;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.RedirectError;
import com.android.volley.Request;
import com.android.volley.RetryPolicy;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.SocketTimeoutException;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.StatusLine;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.impl.cookie.DateUtils;

/* JADX INFO: loaded from: classes.dex */
public class BasicNetwork implements Network {
    protected static final boolean DEBUG = VolleyLog.DEBUG;
    private static int DEFAULT_POOL_SIZE = 4096;
    private static int SLOW_REQUEST_THRESHOLD_MS = 3000;
    protected final HttpStack mHttpStack;
    protected final ByteArrayPool mPool;

    public BasicNetwork(HttpStack httpStack) {
        this(httpStack, new ByteArrayPool(DEFAULT_POOL_SIZE));
    }

    public BasicNetwork(HttpStack httpStack, ByteArrayPool byteArrayPool) {
        this.mHttpStack = httpStack;
        this.mPool = byteArrayPool;
    }

    /* JADX WARN: Code duplicated, block: B:49:0x00ef  */
    /* JADX WARN: Code duplicated, block: B:51:0x00fb A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:54:0x0112  */
    /* JADX WARN: Code duplicated, block: B:56:0x0127  */
    /* JADX WARN: Code duplicated, block: B:58:0x013b  */
    /* JADX WARN: Code duplicated, block: B:88:0x0169 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:89:0x0163 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:90:0x0157 A[ADDED_TO_REGION, REMOVE, SYNTHETIC] */
    @Override // com.android.volley.Network
    public NetworkResponse performRequest(Request<?> request) throws VolleyError {
        Map<String, String> map;
        int statusCode;
        NetworkResponse networkResponse;
        Map<String, String> map2;
        byte[] bArrEntityToBytes;
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        while (true) {
            Map<String, String> mapEmptyMap = Collections.emptyMap();
            HttpResponse httpResponsePerformRequest = null;
            byte[] bArr = null;
            try {
                try {
                    HashMap map3 = new HashMap();
                    addCacheHeaders(map3, request.getCacheEntry());
                    httpResponsePerformRequest = this.mHttpStack.performRequest(request, map3);
                    try {
                        StatusLine statusLine = httpResponsePerformRequest.getStatusLine();
                        int statusCode2 = statusLine.getStatusCode();
                        Map<String, String> mapConvertHeaders = convertHeaders(httpResponsePerformRequest.getAllHeaders());
                        if (statusCode2 == 304) {
                            Cache.Entry cacheEntry = request.getCacheEntry();
                            if (cacheEntry == null) {
                                return new NetworkResponse(304, null, mapConvertHeaders, true, SystemClock.elapsedRealtime() - jElapsedRealtime);
                            }
                            cacheEntry.responseHeaders.putAll(mapConvertHeaders);
                            return new NetworkResponse(304, cacheEntry.data, cacheEntry.responseHeaders, true, SystemClock.elapsedRealtime() - jElapsedRealtime);
                        }
                        if (statusCode2 == 301 || statusCode2 == 302) {
                            try {
                                request.setRedirectUrl(mapConvertHeaders.get("Location"));
                            } catch (IOException e) {
                                e = e;
                                map2 = mapConvertHeaders;
                                bArr = null;
                                map = map2;
                                if (httpResponsePerformRequest != null) {
                                    statusCode = httpResponsePerformRequest.getStatusLine().getStatusCode();
                                    if (statusCode != 301 || statusCode == 302) {
                                        VolleyLog.e("Request at %s has been redirected to %s", request.getOriginUrl(), request.getUrl());
                                    } else {
                                        VolleyLog.e("Unexpected response code %d for %s", Integer.valueOf(statusCode), request.getUrl());
                                    }
                                    if (bArr != null) {
                                        networkResponse = new NetworkResponse(statusCode, bArr, map, false, SystemClock.elapsedRealtime() - jElapsedRealtime);
                                        if (statusCode != 401 || statusCode == 403) {
                                            attemptRetryOnException("auth", request, new AuthFailureError(networkResponse));
                                        } else if (statusCode == 301 || statusCode == 302) {
                                            attemptRetryOnException("redirect", request, new RedirectError(networkResponse));
                                        } else {
                                            throw new ServerError(networkResponse);
                                        }
                                    } else {
                                        throw new NetworkError(e);
                                    }
                                } else {
                                    throw new NoConnectionError(e);
                                }
                            }
                        }
                        if (httpResponsePerformRequest.getEntity() != null) {
                            try {
                                bArrEntityToBytes = entityToBytes(httpResponsePerformRequest.getEntity());
                            } catch (IOException e2) {
                                e = e2;
                                map = mapConvertHeaders;
                                httpResponsePerformRequest = httpResponsePerformRequest;
                                if (httpResponsePerformRequest != null) {
                                    statusCode = httpResponsePerformRequest.getStatusLine().getStatusCode();
                                    if (statusCode != 301) {
                                        VolleyLog.e("Request at %s has been redirected to %s", request.getOriginUrl(), request.getUrl());
                                    } else {
                                        VolleyLog.e("Request at %s has been redirected to %s", request.getOriginUrl(), request.getUrl());
                                    }
                                    if (bArr != null) {
                                        networkResponse = new NetworkResponse(statusCode, bArr, map, false, SystemClock.elapsedRealtime() - jElapsedRealtime);
                                        if (statusCode != 401) {
                                        }
                                        attemptRetryOnException("auth", request, new AuthFailureError(networkResponse));
                                    } else {
                                        throw new NetworkError(e);
                                    }
                                } else {
                                    throw new NoConnectionError(e);
                                }
                            }
                        } else {
                            bArrEntityToBytes = new byte[0];
                        }
                        byte[] bArr2 = bArrEntityToBytes;
                        try {
                            map2 = mapConvertHeaders;
                            try {
                                logSlowRequests(SystemClock.elapsedRealtime() - jElapsedRealtime, request, bArr2, statusLine);
                                if (statusCode2 < 200 || statusCode2 > 299) {
                                    throw new IOException();
                                }
                                return new NetworkResponse(statusCode2, bArr2, map2, false, SystemClock.elapsedRealtime() - jElapsedRealtime);
                            } catch (IOException e3) {
                                e = e3;
                                bArr = bArr2;
                                map = map2;
                                if (httpResponsePerformRequest != null) {
                                    statusCode = httpResponsePerformRequest.getStatusLine().getStatusCode();
                                    if (statusCode != 301) {
                                        VolleyLog.e("Request at %s has been redirected to %s", request.getOriginUrl(), request.getUrl());
                                    } else {
                                        VolleyLog.e("Request at %s has been redirected to %s", request.getOriginUrl(), request.getUrl());
                                    }
                                    if (bArr != null) {
                                        networkResponse = new NetworkResponse(statusCode, bArr, map, false, SystemClock.elapsedRealtime() - jElapsedRealtime);
                                        if (statusCode != 401) {
                                        }
                                        attemptRetryOnException("auth", request, new AuthFailureError(networkResponse));
                                    } else {
                                        throw new NetworkError(e);
                                    }
                                } else {
                                    throw new NoConnectionError(e);
                                }
                            }
                        } catch (IOException e4) {
                            e = e4;
                            map2 = mapConvertHeaders;
                        }
                    } catch (IOException e5) {
                        e = e5;
                        map = mapEmptyMap;
                    }
                } catch (IOException e6) {
                    e = e6;
                    map = mapEmptyMap;
                    bArr = null;
                }
            } catch (MalformedURLException e7) {
                throw new RuntimeException("Bad URL " + request.getUrl(), e7);
            } catch (SocketTimeoutException unused) {
                attemptRetryOnException("socket", request, new TimeoutError());
            } catch (ConnectTimeoutException unused2) {
                attemptRetryOnException("connection", request, new TimeoutError());
            }
        }
    }

    private void logSlowRequests(long j, Request<?> request, byte[] bArr, StatusLine statusLine) {
        if (DEBUG || j > SLOW_REQUEST_THRESHOLD_MS) {
            Object[] objArr = new Object[5];
            objArr[0] = request;
            objArr[1] = Long.valueOf(j);
            objArr[2] = bArr != null ? Integer.valueOf(bArr.length) : "null";
            objArr[3] = Integer.valueOf(statusLine.getStatusCode());
            objArr[4] = Integer.valueOf(request.getRetryPolicy().getCurrentRetryCount());
            VolleyLog.d("HTTP response for request=<%s> [lifetime=%d], [size=%s], [rc=%d], [retryCount=%s]", objArr);
        }
    }

    private static void attemptRetryOnException(String str, Request<?> request, VolleyError volleyError) throws VolleyError {
        RetryPolicy retryPolicy = request.getRetryPolicy();
        int timeoutMs = request.getTimeoutMs();
        try {
            retryPolicy.retry(volleyError);
            request.addMarker(String.format("%s-retry [timeout=%s]", str, Integer.valueOf(timeoutMs)));
        } catch (VolleyError e) {
            request.addMarker(String.format("%s-timeout-giveup [timeout=%s]", str, Integer.valueOf(timeoutMs)));
            throw e;
        }
    }

    private void addCacheHeaders(Map<String, String> map, Cache.Entry entry) {
        if (entry == null) {
            return;
        }
        if (entry.etag != null) {
            map.put("If-None-Match", entry.etag);
        }
        if (entry.lastModified > 0) {
            map.put("If-Modified-Since", DateUtils.formatDate(new Date(entry.lastModified)));
        }
    }

    protected void logError(String str, String str2, long j) {
        VolleyLog.v("HTTP ERROR(%s) %d ms to fetch %s", str, Long.valueOf(SystemClock.elapsedRealtime() - j), str2);
    }

    private byte[] entityToBytes(HttpEntity httpEntity) throws ServerError, IOException {
        PoolingByteArrayOutputStream poolingByteArrayOutputStream = new PoolingByteArrayOutputStream(this.mPool, (int) httpEntity.getContentLength());
        try {
            InputStream content = httpEntity.getContent();
            if (content == null) {
                throw new ServerError();
            }
            byte[] buf = this.mPool.getBuf(1024);
            while (true) {
                int i = content.read(buf);
                if (i == -1) {
                    break;
                }
                poolingByteArrayOutputStream.write(buf, 0, i);
            }
            byte[] byteArray = poolingByteArrayOutputStream.toByteArray();
            try {
                httpEntity.consumeContent();
            } catch (IOException unused) {
                VolleyLog.v("Error occured when calling consumingContent", new Object[0]);
            }
            this.mPool.returnBuf(buf);
            poolingByteArrayOutputStream.close();
            return byteArray;
        } catch (Throwable th) {
            try {
                httpEntity.consumeContent();
            } catch (IOException unused2) {
                VolleyLog.v("Error occured when calling consumingContent", new Object[0]);
            }
            this.mPool.returnBuf(null);
            poolingByteArrayOutputStream.close();
            throw th;
        }
    }

    protected static Map<String, String> convertHeaders(Header[] headerArr) {
        TreeMap treeMap = new TreeMap(String.CASE_INSENSITIVE_ORDER);
        for (int i = 0; i < headerArr.length; i++) {
            treeMap.put(headerArr[i].getName(), headerArr[i].getValue());
        }
        return treeMap;
    }
}
