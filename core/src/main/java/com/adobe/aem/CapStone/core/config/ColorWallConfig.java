package com.adobe.aem.CapStone.core.config;


import org.apache.sling.caconfig.annotation.Property;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "ColorWallConfig", description = "Configuration for Color Wall using Algolia")
public @interface ColorWallConfig {

    @Property(label = "Facet Names", description = "This is a list of facets configured within Algolia")
    String[] facets() default {"colorFamily","colorRetailer","colorShade"};

    @Property(label = "Index Name", description = "This is the index name you want to search")
    String indexName() default "valspar_colors";
}
