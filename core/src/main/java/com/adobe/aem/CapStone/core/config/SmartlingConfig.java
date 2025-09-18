package com.adobe.aem.CapStone.core.config;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
    name = "Smartling Service Configuration",
    description = "Configuration for Smartling Translation Service"
)
public @interface SmartlingConfig {

    @AttributeDefinition(
        name = "Account ID",
        description = "Smartling account ID",
        type = AttributeType.STRING
    )
    public String accountId() default "417c8536";
    
    @AttributeDefinition(
        name = "User Identifier",
        description = "Smartling API user identifier",
        type = AttributeType.STRING
    )
    public String userIdentifier() default "earvryybsrsxkscgrrnemxpgwqwrwq";
    
    @AttributeDefinition(
        name = "User Secret",
        description = "Smartling API user secret",
        type = AttributeType.PASSWORD
    )
    public String userSecret() default "s2asl0gq9fvmire84sistnpk16YI]d76ivra0dfqg0afkha5un075ac";
    
    @AttributeDefinition(
        name = "API Base URL",
        description = "Base URL for Smartling API",
        type = AttributeType.STRING
    )
    public String apiBaseUrl() default "https://api-static.smartling.com";
    
    @AttributeDefinition(
        name = "Authentication Endpoint",
        description = "Endpoint for authentication (e.g., /auth-api/v2/authenticate)",
        type = AttributeType.STRING
    )
    public String authEndpoint() default "/auth-api/v2/authenticate";
    
    @AttributeDefinition(
        name = "Projects Endpoint Template",
        description = "Endpoint template for projects with {accountId} placeholder",
        type = AttributeType.STRING
    )
    public String projectsEndpoint() default "/accounts-api/v2/accounts/{accountId}/projects";
    
    @AttributeDefinition(
        name = "Jobs Endpoint Template",
        description = "Endpoint template for jobs with {projectId} placeholder",
        type = AttributeType.STRING
    )
    public String jobsEndpoint() default "/jobs-api/v3/projects/{projectId}/jobs";
    
    @AttributeDefinition(
        name = "Token Expiry Buffer (seconds)",
        description = "Buffer time before token expiry to refresh (default: 60)",
        type = AttributeType.INTEGER
    )
    public int tokenExpiryBuffer() default 60;

    @AttributeDefinition(
        name = "Proxy Enabled",
        description = "Enable proxy for Smartling API calls",
        type = AttributeType.BOOLEAN
    )public boolean proxyEnabled() default true;

    @AttributeDefinition(
        name ="Proxy Host",
        description = "Enter the Proxy Host Name",
        type = AttributeType.STRING
    )public String proxyHost() default "proxy.infosec.fedex.com";

    @AttributeDefinition(
        name = "Proxy Port",
        description = "Enter the Proxy Port Number",
        type = AttributeType.INTEGER
    )public int proxyPort() default 443;
}