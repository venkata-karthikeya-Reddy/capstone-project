package com.adobe.aem.CapStone.core.services;



import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.CapStone.core.config.ColorWallConfig;


@Designate(ocd = ColorWallConfig.class)
@Component(service = ColorWallConfigservice.class , immediate = true)
public class ColorWallConfigservice {

    private static final Logger log = LoggerFactory.getLogger(ColorWallConfigservice.class);

    private String[] facets;
    private String indexName;

    @Activate
    @Modified
    public void activate(ColorWallConfig config) {
        facets = config.facets();
        indexName = config.indexName();

        // Log the values for debugging
        log.info("Activated ColorWallConfig with Facets: {}", String.join(", ", facets));
        log.info("Activated ColorWallConfig with Index Name: {}", indexName);
    }

    // Getter methods for the configuration properties
    public String[] getFacets() {
        return facets;
    }

    public String getIndexName() {
        return indexName;
    }
}
