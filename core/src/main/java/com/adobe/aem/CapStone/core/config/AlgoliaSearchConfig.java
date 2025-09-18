package com.adobe.aem.CapStone.core.config;

import org.apache.sling.caconfig.annotation.Property;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "AlgoliaSearchConfig", description = "Configuration for Algolia Search")
public @interface AlgoliaSearchConfig {

    @Property(label = "ApiUrl", description = "This is the index name you want to search")
    String apiUrl() default "https://hce7ghijfm-dsn.algolia.net/1/indexes/*/queries";

    @Property(label = "APIKey", description = "This is the index name you want to search")
     String apiKey() default "618b8bd2f9f304fb5a10d27728ff25b3";

    
     @Property(label = "APIKey", description = "This is the index name you want to search")
     String appId() default "HCE7GHIJFM";
}
