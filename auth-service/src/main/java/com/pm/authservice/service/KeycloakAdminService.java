package com.pm.authservice.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.RealmRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class KeycloakAdminService {
    @Value("${keycloak.admin.server-uri}")
    private String serverUrl;
    @Value("${keycloak.admin.realm}")
    private String adminRealm;
    @Value("${keycloak.admin.username}")
    private String adminUser;
    @Value("${keycloak.admin.password}")
    private String adminPassword;
    @Value("${keycloak.admin.client-id}")
    private String adminClientId;

    private final String realmToEnsure = "axelor-realm";
    private final String clientId = "axelor-spring-client";

    @PostConstruct
    public void init() {
        try (Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(adminRealm)
                .username(adminUser)
                .password(adminPassword)
                .clientId(adminClientId)
                .build()) {

            var realms = keycloak.realms().findAll();
            boolean exists = realms.stream()
                    .anyMatch(r -> r.getRealm().equalsIgnoreCase(realmToEnsure));
            if (!exists) {
                log.info("Creating realm: {}", realmToEnsure);
                RealmRepresentation realm = new RealmRepresentation();
                realm.setRealm(realmToEnsure);
                realm.setEnabled(true);
                keycloak.realms().create(realm);
            }

            var clients = keycloak.realm(realmToEnsure).clients();
            var existing = clients.findByClientId(clientId);
            if (existing == null || existing.isEmpty()) {
                log.info("Creating Keycloak client: {}", clientId);
                ClientRepresentation client = new ClientRepresentation();
                client.setClientId(clientId);
                client.setEnabled(true);
                client.setProtocol("openid-connect");
                client.setRedirectUris(List.of("http://localhost:8081/*"));
                clients.create(client);
            }

            log.info("Keycloak initialized successfully");

        } catch (Exception e) {
            log.error("Keycloak init error: {}", e.getMessage());
        }
    }
}
