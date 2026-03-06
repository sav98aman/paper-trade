package com.papertrade.feeder;
public interface MarketDataFeeder {
    void start();
    void stop();
    boolean isRunning();
}
