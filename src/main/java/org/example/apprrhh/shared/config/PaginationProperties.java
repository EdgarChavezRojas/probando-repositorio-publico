package org.example.apprrhh.shared.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "app.pagination")
public class PaginationProperties {

    private int pageSizeEvents = 7;//cambia en prod a 100 o mas para notificaciones

}

