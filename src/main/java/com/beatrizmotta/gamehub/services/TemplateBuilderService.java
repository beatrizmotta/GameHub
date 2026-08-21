package com.beatrizmotta.gamehub.services;

import lombok.NoArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@NoArgsConstructor
public class TemplateBuilderService {

    private static ClassPathResource getResource(String templateFileName) {
        return new ClassPathResource("templates/" + templateFileName);
    }

    public static String getTemplateAsString(String templateFileName) throws RuntimeException {
        try {
            ClassPathResource resource = getResource(templateFileName);
            return new String(resource.getInputStream().readAllBytes());
        } catch (IOException e) {
            System.out.println(e.getMessage());
            throw new RuntimeException("Erro ao ler template de e-mail",e);
        }
    }
}
