package com.adaptris.core.management.jolokia;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.eclipse.jetty.server.Server;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.adaptris.core.management.webserver.JettyServerManager;

public class JettyServerWrapperTest {

  @AfterEach
  public void resetServerManagerStub() {
    JettyServerManager.reset();
  }

  @Test
  public void testDefaultMethods() throws Exception {
    JettyServerWrapper wrapper = new JettyServerWrapper() {
    };
    assertDoesNotThrow(wrapper::register);
    assertDoesNotThrow(wrapper::start);
    assertDoesNotThrow(wrapper::stop);
    assertDoesNotThrow(wrapper::destroy);
  }

  @Test
  public void testLifecycle() throws Exception {
    Server server = Mockito.mock(Server.class);
    Mockito.when(server.isStarted()).thenReturn(true);
    Mockito.when(server.isStopped()).thenReturn(true);
    try {
      JettyServerWrapperImpl wrapper = new JettyServerWrapperImpl(server);
      wrapper.register();
      wrapper.start();
    } finally {
      stopAndDestroy(server);
    }
  }

  @Test
  public void testLifecycle_StartNotStopped() throws Exception {
    Server server = Mockito.mock(Server.class);
    Mockito.when(server.isStopped()).thenReturn(false);
    try {
      JettyServerWrapperImpl wrapper = new JettyServerWrapperImpl(server);
      wrapper.register();
      wrapper.start();
    } finally {
      stopAndDestroy(server);
    }
  }

  @Test
  public void testLifecycle_HasException() throws Exception {
    Server server = Mockito.mock(Server.class);
    Mockito.when(server.isStopped()).thenReturn(true);
    Mockito.doThrow(new RuntimeException()).when(server).start();
    Mockito.doThrow(new RuntimeException()).when(server).stop();
    Mockito.doThrow(new RuntimeException()).when(server).destroy();
    JettyServerWrapperImpl wrapper = new JettyServerWrapperImpl(server);
    wrapper.register();
    wrapper.start(); // throws an exception which is then eaten quietly
    wrapper.stop();
    wrapper.destroy();
  }

  @Test
  public void testRegisterAndDestroyInvokesServerManager() {
    Server server = Mockito.mock(Server.class);
    JettyServerWrapperImpl wrapper = new JettyServerWrapperImpl(server);

    wrapper.register();
    wrapper.destroy();

    assertEquals("removeServer", JettyServerManager.getLastMethod());
    assertEquals(JolokiaComponent.class.getSimpleName(), JettyServerManager.getLastAddedServerId());
    assertEquals(server, JettyServerManager.getLastAddedServer());
    assertEquals(JolokiaComponent.class.getSimpleName(), JettyServerManager.getLastRemovedServerId());
  }

  @Test
  public void testRegisterHandlesServerManagerFailure() {
    Server server = Mockito.mock(Server.class);
    JettyServerManager.throwOnGetInstance = true;

    JettyServerWrapperImpl wrapper = new JettyServerWrapperImpl(server);
    assertDoesNotThrow(wrapper::register);
    assertNull(JettyServerManager.getLastMethod());
  }

  static void stopAndDestroy(Server c) {
    if (c != null) {
      executeQuietly(c::stop);
      executeQuietly(c::destroy);
    }
  }

  private static void executeQuietly(Runner r) {
    try {
      r.execute();
    } catch (Exception ignored) {

    }
  }

  @FunctionalInterface
  public interface Runner {
    void execute() throws Exception;
  }

}
