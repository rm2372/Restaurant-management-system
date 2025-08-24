package com.epam.edai.run8.team14.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Data
@Configuration
@ConfigurationProperties(prefix = "rsa")
public class RsaConfigurationProperties {

    private String privateKey;
    private String publicKey;
    private Resource privateKeyFile;
    private Resource publicKeyFile;

    public RSAPublicKey rsaPublicKey() throws Exception {
        String keyData = getKeyData(publicKey, publicKeyFile);
        if (!StringUtils.hasText(keyData)) {
            throw new IllegalStateException("RSA public key is not provided or invalid. Check your configuration.");
        }
        return loadPublicKey(cleanPem(keyData));
    }

    /**
     * Loads RSA Private Key from the configured property or file.
     */
    public RSAPrivateKey rsaPrivateKey() throws Exception {
        String keyData = getKeyData(privateKey, privateKeyFile);
        if (!StringUtils.hasText(keyData)) {
            throw new IllegalStateException("RSA private key is not provided or invalid. Check your configuration.");
        }
        return loadPrivateKey(cleanPem(keyData));
    }

    private RSAPublicKey loadPublicKey(String base64Key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return (RSAPublicKey) keyFactory.generatePublic(spec);
    }

    private RSAPrivateKey loadPrivateKey(String base64Key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return (RSAPrivateKey) keyFactory.generatePrivate(spec);
    }

    /**
     * Cleans PEM headers, footers, and removes extra spaces or line breaks.
     */
    private String cleanPem(String pem) {
        if (pem == null || pem.isEmpty()) {
            throw new IllegalArgumentException("Key content cannot be null or empty.");
        }
        return pem.replaceAll("-----BEGIN (.*)-----", "") // Remove PEM header
                .replaceAll("-----END (.*)-----", "")   // Remove PEM footer
                .replaceAll("\\s+", "")                 // Remove any whitespace, newlines, etc.
                .trim();
    }

    /**
     * Reads key content from a file or uses the provided string.
     */
    private String getKeyData(String key, Resource keyFile) throws Exception {
        if (StringUtils.hasText(key)) {
            return key; // Key provided as a Base64 or PEM string in properties
        } else if (keyFile != null && keyFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(keyFile.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder keyBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    keyBuilder.append(line).append("\n"); // Retain line breaks for proper cleaning
                }
                return keyBuilder.toString();
            }
        }
        throw new IllegalStateException("No valid RSA key found in configuration. Check your properties or key files.");
    }


}