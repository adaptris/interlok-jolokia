package com.adaptris.core.management.jolokia;

import org.eclipse.jetty.server.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class JettyServerWrapperImpl implements JettyServerWrapper {

  protected transient Logger log = LoggerFactory.getLogger(this.getClass().getName());
  private static final String FRIENDLY_NAME = JolokiaComponent.class.getSimpleName();
  protected static final String SERVER_ID = JolokiaComponent.class.getSimpleName();
  private static final String METHOD_ADD_SERVER = "addServer";

  private Server server;

  JettyServerWrapperImpl(final Server server) {
    this.server = server;
  }

  @Override
  public void register() {
    invokeServerManager(METHOD_ADD_SERVER, SERVER_ID, server);
  }

  @Override
  public void start() {
    try {
      if (server.isStopped()) {
        server.start();
        log.debug("{} Started", FRIENDLY_NAME);
      }
    } catch (final Exception ex) {
      log.error("Exception while starting Jolokia(Jetty)", ex);
    }
  }

  @Override
  public void stop() {
    try {
      server.stop();
      server.join();
      log.debug("{} Stopped", FRIENDLY_NAME);
    } catch (final Exception ex) {
      log.error("Exception while stopping Jolokia(Jetty)", ex);
    }

  }

  @Override
  public void destroy() {
    try {
      invokeServerManager("removeServer", SERVER_ID);
      server.destroy();
      log.debug("{} Destroyed", FRIENDLY_NAME);
    } catch (final Exception ex) {
      log.error("Exception while destroying Jolokia(Jetty)", ex);
    }
  }

  private void invokeServerManager(String methodName, Object... args) {
    try {
      Class<?> managerType = Class.forName("com.adaptris.core.management.webserver.JettyServerManager");
      Object manager = managerType.getMethod("getInstance").invoke(null);
      if (METHOD_ADD_SERVER.equals(methodName)) {
        managerType.getMethod(METHOD_ADD_SERVER, String.class, Server.class).invoke(manager, args);
      } else {
        managerType.getMethod("removeServer", String.class).invoke(manager, args);
      }
    } catch (Exception | LinkageError ex) {
      log.debug("JettyServerManager unavailable for method {}", methodName, ex);
    }
  }

}