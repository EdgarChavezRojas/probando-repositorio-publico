package org.example.apprrhh.shared.infrastructure;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.config.PageableHandlerMethodArgumentResolverCustomizer;

@Configuration
public class PageableConfig implements PageableHandlerMethodArgumentResolverCustomizer {

    @Override
    public void customize(PageableHandlerMethodArgumentResolver resolver) {

        Pageable defaultPageable = PageRequest.of(
                0, // page = 0
                10, // size = 10
                Sort.unsorted() // No ordenar por defecto
        );

        resolver.setFallbackPageable(defaultPageable);


        resolver.setMaxPageSize(100);
    }
}