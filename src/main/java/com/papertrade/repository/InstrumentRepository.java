package com.papertrade.repository;
import com.papertrade.entity.Instrument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface InstrumentRepository extends JpaRepository<Instrument, Long> {
    Optional<Instrument> findByTradingsymbol(String tradingsymbol);
    Optional<Instrument> findByInstrumentToken(String instrumentToken);
    boolean existsByTradingsymbol(String tradingsymbol);
    List<Instrument> findByTradingsymbolContainingIgnoreCaseOrNameContainingIgnoreCase(String sym, String name);
}
