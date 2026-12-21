package com.adaptris.core.management.webserver;

import org.eclipse.jetty.server.Server;

public class JettyServerManager {

  public static boolean throwOnGetInstance;
  private static final JettyServerManager INSTANCE = new JettyServerManager();

  private String lastMethod;
  private String lastAddedServerId;
  private Server lastAddedServer;
  private String lastRemovedServerId;

  public static JettyServerManager getInstance() {
    if (throwOnGetInstance) {
      throw new IllegalStateException("Simulated failure");
    }
    return INSTANCE;
  }

  public void addServer(String id, Server server) {
    lastMethod = "addServer";
    lastAddedServerId = id;
    lastAddedServer = server;
  }

  public void removeServer(String id) {
    lastMethod = "removeServer";
    lastRemovedServerId = id;
  }

  public static void reset() {
    throwOnGetInstance = false;
    INSTANCE.lastMethod = null;
    INSTANCE.lastAddedServerId = null;
    INSTANCE.lastAddedServer = null;
    INSTANCE.lastRemovedServerId = null;
  }

  public static String getLastMethod() {
    return INSTANCE.lastMethod;
  }

  public static String getLastAddedServerId() {
    return INSTANCE.lastAddedServerId;
  }

  public static Server getLastAddedServer() {
    return INSTANCE.lastAddedServer;
  }

  public static String getLastRemovedServerId() {
    return INSTANCE.lastRemovedServerId;
  }
}
