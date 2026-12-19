package com.moonskulleu.underdroid.xenvironment.components;

import com.moonskulleu.underdroid.alsaserver.ALSAClient;
import com.moonskulleu.underdroid.alsaserver.ALSAClientConnectionHandler;
import com.moonskulleu.underdroid.alsaserver.ALSARequestHandler;
import com.moonskulleu.underdroid.xconnector.UnixSocketConfig;
import com.moonskulleu.underdroid.xconnector.XConnectorEpoll;
import com.moonskulleu.underdroid.xenvironment.EnvironmentComponent;

public class ALSAServerComponent extends EnvironmentComponent {
    private XConnectorEpoll connector;
    private final UnixSocketConfig socketConfig;
    private final ALSAClient.Options options;

    public ALSAServerComponent(UnixSocketConfig socketConfig, ALSAClient.Options options) {
        this.socketConfig = socketConfig;
        this.options = options;
    }

    @Override
    public void start() {
        if (connector != null) return;
        ALSAClient.assignFramesPerBuffer(environment.getContext());
        connector = new XConnectorEpoll(socketConfig, new ALSAClientConnectionHandler(options), new ALSARequestHandler());
        connector.setMultithreadedClients(true);
        connector.start();
    }

    @Override
    public void stop() {
        if (connector != null) {
            connector.destroy();
            connector = null;
        }
    }
}
