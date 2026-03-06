package com.papertrade.websocket;
import com.papertrade.domain.model.Quote;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
@Component @RequiredArgsConstructor
public class QuoteBroadcaster {
    private final SimpMessagingTemplate tpl;
    public void broadcast(Quote q){ tpl.convertAndSend("/topic/quote/"+q.getTradingsymbol(),q); }
}
