package com.adobe.aem.CapStone.core.models;

import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.jcr.Session;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Model(adaptables = SlingHttpServletRequest.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class ImageFetcherModel {

    private static final Logger LOG = LoggerFactory.getLogger(ImageFetcherModel.class);

    @Self
    private SlingHttpServletRequest request;

    @Inject
    private QueryBuilder queryBuilder;

    @Inject
    private ResourceResolver resourceResolver;

    @ValueMapValue
    private String imagePath;  // This value is fetched from dialog

    public List<String> getImageUrls() {
        List<String> imageUrls = new ArrayList<>();

        try {
            if (imagePath == null || imagePath.isEmpty()) {
                LOG.warn("No path specified in dialog");
                return imageUrls;
            }


            // Build the query parameters
            Map<String, String> queryMap = new HashMap<>();
            queryMap.put("path", imagePath);
            queryMap.put("type", "dam:Asset");
            queryMap.put("property", "jcr:content/metadata/dc:format");
            queryMap.put("property.value", "image/jpeg");
            queryMap.put("p.limit", "-1");

            Query query = queryBuilder.createQuery(PredicateGroup.create(queryMap), resourceResolver.adaptTo(Session.class));
            SearchResult searchResult = query.getResult();
            // int count=0;
            for (Hit hit : searchResult.getHits()) {
                // if (count >= 3) break;
                String assetPath = hit.getPath();
                imageUrls.add(assetPath);
                // count ++;
            }
            LOG.info("Images Fetched Successfully");

        } catch (Exception e) {
            LOG.error("Error fetching images", e);
        }

        return imageUrls;
        
    }
    
}
