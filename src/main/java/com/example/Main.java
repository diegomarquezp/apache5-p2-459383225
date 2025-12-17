package com.example;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.apache.v5.Apache5HttpTransport;
import com.google.auth.http.HttpTransportFactory;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.HttpStorageOptions;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.TimeValue;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

  public static void main(String[] args) {
    ConnectionConfig apacheConnectionConfig = ConnectionConfig.custom().build();

    PoolingHttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder
        .create()
        .setMaxConnTotal(1)
        .setDefaultConnectionConfig(apacheConnectionConfig)
        .setMaxConnPerRoute(1)
        .build();

    CloseableHttpClient closeableClient = HttpClientBuilder
        .create()
        .setConnectionManager(connectionManager)
        .evictIdleConnections(TimeValue.ofMilliseconds(3000))
        .disableAutomaticRetries()
        .build();

    HttpTransport transport = new Apache5HttpTransport(closeableClient);

    HttpTransportFactory httpTransportFactory = new HttpTransportFactory() {
      public HttpTransport create() {
        return transport;
      }
    };

    HttpTransportOptions transportOptions = HttpStorageOptions.defaults()
        .getDefaultTransportOptions().toBuilder()
        .setConnectTimeout(2)
        .setReadTimeout(3)
        .setHttpTransportFactory(httpTransportFactory)
        .build();

    StorageOptions storageOptions = StorageOptions.newBuilder()
        .setProjectId("diegomarquezp-sandbox")
        .setTransportOptions(transportOptions)
        .build();

    Storage service = storageOptions.getService();
    service.get(BlobId.of("gcloud-test-bucket-temp-052c05bb-3613-4408-af21-1008bef936e7", "load.csv"));
  }
}