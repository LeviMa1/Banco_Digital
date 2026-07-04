package br.com.levimarques.banco_digital.service;

import br.com.levimarques.banco_digital.entity.Account;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    public void notify(Account account, String message) {
        log.info("Notificação enviada para {} (conta {}): {}", account.getName(), account.getId(), message);
    }
}
