package com.adobe.aem.CapStone.core.config;


import org.apache.sling.caconfig.annotation.Property;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "ProductWallConfig", description = "Configuration for Product Wall using Algolia")
    public @interface ProductWallConfig {

        @Property(label = "Facet Names", description = "This is a list of facets configured within Algolia")
        String[] facets() default {"productCategory"};

        @Property(label = "Index Name", description = "This is the index name you want to search")
        String indexName() default "purdy_products";
}
