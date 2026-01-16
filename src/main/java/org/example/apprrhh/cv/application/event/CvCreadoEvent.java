package org.example.apprrhh.cv.application.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class CvCreadoEvent extends ApplicationEvent {
    private final Long idCv;
    private final String modelo;

    public CvCreadoEvent(Object source, Long idCv, String modelo) {
        super(source);
        this.idCv = idCv;
        this.modelo = modelo;
    }
}
