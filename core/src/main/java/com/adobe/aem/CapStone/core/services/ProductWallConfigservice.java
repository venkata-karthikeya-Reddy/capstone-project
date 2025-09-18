package com.adobe.aem.CapStone.core.services;


import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.CapStone.core.config.ProductWallConfig;

@Component(service = ProductWallConfigservice.class )
@Designate(ocd = ProductWallConfig.class, factory = true)

public class ProductWallConfigservice {
    private static final Logger log = LoggerFactory.getLogger(ProductWallConfigservice.class);

    private String[] facets;
    private String indexName;

    @Activate
    @Modified
    public void activate(ProductWallConfig config) {
        facets = config.facets();
        indexName = config.indexName();

        // Log the values for debugging
        log.info("Activated ProductWallConfig with Facets: {}", String.join(", ", facets));
        log.info("Activated ProductWallConfig with Index Name: {}", indexName);
    }

    // Getter methods for the configuration properties
    public String[] getFacets() {
        return facets;
    }

    public String getIndexName() {
        return indexName;
    }
}   



