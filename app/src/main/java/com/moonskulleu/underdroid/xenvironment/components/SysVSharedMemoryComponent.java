package com.moonskulleu.underdroid.xenvironment.components;

import com.moonskulleu.underdroid.sysvshm.SysVSHMConnectionHandler;
import com.moonskulleu.underdroid.sysvshm.SysVSHMRequestHandler;
import com.moonskulleu.underdroid.sysvshm.SysVSharedMemory;
import com.moonskulleu.underdroid.xconnector.UnixSocketConfig;
import com.moonskulleu.underdroid.xconnector.XConnectorEpoll;
import com.moonskulleu.underdroid.xenvironment.EnvironmentComponent;
import com.moonskulleu.underdroid.xserver.SHMSegmentManager;
import com.moonskulleu.underdroid.xserver.XServer;

public class SysVSharedMemoryComponent extends EnvironmentComponent {
    private XConnectorEpoll connector;
    public final UnixSocketConfig socketConfig;
    private SysVSharedMemory sysVSharedMemory;
    private final XServer xServer;

    public SysVSharedMemoryComponent(XServer xServer, UnixSocketConfig socketConfig) {
        this.xServer = xServer;
        this.socketConfig = socketConfig;
    }

    @Override
    public void start() {
        if (connector != null) return;
        sysVSharedMemory = new SysVSharedMemory();
        connector = new XConnectorEpoll(socketConfig, new SysVSHMConnectionHandler(sysVSharedMemory), new SysVSHMRequestHandler());
        connector.start();

        xServer.setSHMSegmentManager(new SHMSegmentManager(sysVSharedMemory));
    }

    @Override
    public void stop() {
        if (connector != null) {
            connector.destroy();
            connector = null;
        }

        sysVSharedMemory.deleteAll();
    }
}
