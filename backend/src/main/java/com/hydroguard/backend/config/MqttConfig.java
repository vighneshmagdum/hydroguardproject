package com.hydroguard.backend.config;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;

@Configuration
public class MqttConfig {

    @Value("${mqtt.broker.url}")
    private String brokerUrl;

    @Value("${mqtt.client.id}")
    private String clientId;

    @Value("${mqtt.username:}")
    private String username;

    @Value("${mqtt.password:}")
    private String password;

    @Value("${mqtt.ca-cert-path:}")
    private String caCertPath;

    @Bean
    public MqttConnectOptions mqttConnectOptions() {

        MqttConnectOptions options = new MqttConnectOptions();

        options.setServerURIs(new String[]{brokerUrl});
        options.setCleanSession(true);
        options.setAutomaticReconnect(true);
        options.setConnectionTimeout(10);
        options.setKeepAliveInterval(60);

        if (username != null && !username.isBlank()) {
            options.setUserName(username);
        }

        if (password != null && !password.isBlank()) {
            options.setPassword(password.toCharArray());
        }

        /*
         * Configure TLS only when the MQTT broker uses SSL/TLS.
         *
         * Local:
         * tcp://localhost:1883
         *
         * Production:
         * ssl://13.206.18.251:8883
         */
        if (brokerUrl != null && brokerUrl.startsWith("ssl://")) {

            if (caCertPath == null || caCertPath.isBlank()) {
                throw new IllegalStateException(
                        "MQTT_CA_CERT_PATH is required when using an SSL MQTT broker."
                );
            }

            try {
                CertificateFactory certificateFactory =
                        CertificateFactory.getInstance("X.509");

                Certificate caCertificate;

                Path certificatePath = Path.of(caCertPath);

                if (!Files.exists(certificatePath)) {
                    throw new IllegalStateException(
                            "MQTT CA certificate not found: " + caCertPath
                    );
                }

                try (InputStream inputStream =
                             new FileInputStream(certificatePath.toFile())) {

                    caCertificate =
                            certificateFactory.generateCertificate(inputStream);
                }

                KeyStore trustStore =
                        KeyStore.getInstance(KeyStore.getDefaultType());

                trustStore.load(null, null);

                trustStore.setCertificateEntry(
                        "hydroguard-root-ca",
                        caCertificate
                );

                TrustManagerFactory trustManagerFactory =
                        TrustManagerFactory.getInstance(
                                TrustManagerFactory.getDefaultAlgorithm()
                        );

                trustManagerFactory.init(trustStore);

                SSLContext sslContext =
                        SSLContext.getInstance("TLS");

                sslContext.init(
                        null,
                        trustManagerFactory.getTrustManagers(),
                        null
                );

                options.setSocketFactory(
                        sslContext.getSocketFactory()
                );

            } catch (Exception exception) {

                throw new IllegalStateException(
                        "Failed to configure MQTT TLS using CA certificate: "
                                + caCertPath,
                        exception
                );
            }
        }

        return options;
    }

    @Bean
    public MqttPahoClientFactory mqttClientFactory(
            MqttConnectOptions mqttConnectOptions
    ) {

        DefaultMqttPahoClientFactory factory =
                new DefaultMqttPahoClientFactory();

        factory.setConnectionOptions(mqttConnectOptions);

        return factory;
    }
}