package com.calzadosdlopez.calzados_api.infrastructure.config;

import com.calzadosdlopez.calzados_api.application.service.ITokenRevocadoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenLimpiezaTask {

    private final ITokenRevocadoService tokenRevocadoService;

    // Se ejecuta cada 6 horas automáticamente
    // cron = "segundos minutos horas día-mes mes día-semana"
    // "0 0 */6 * * *" = al minuto 0, hora 0, cada 6 horas
    @Scheduled(cron = "0 0 */6 * * *")
    public void limpiarTokensExpirados() {
        log.info("Iniciando limpieza de tokens expirados...");
        tokenRevocadoService.limpiarExpirados();
        log.info("Limpieza de tokens expirados completada.");
    }
}
