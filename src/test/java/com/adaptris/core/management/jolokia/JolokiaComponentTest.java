package com.adaptris.core.management.jolokia;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.util.concurrent.BrokenBarrierException;
import java.util.Properties;
import java.net.Socket;

import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import com.adaptris.interlok.junit.scaffolding.util.PortManager;
import com.adaptris.core.util.ManagedThreadFactory;

public class JolokiaComponentTest {

  static final Duration MAX_STARTUP_WAIT = Duration.ofSeconds(5);
  static final Duration STARTUP_POLL = Duration.ofMillis(100);

  @Test
  public void testFromProperties() throws Exception {
    JolokiaComponent jolokia = new JolokiaComponent();
    int portForServer = PortManager.nextUnusedPort(18080);
    try {
      Properties jettyConfig = new Properties();
      jettyConfig.setProperty(FromProperties.JOLOKIA_PORT_CFG_KEY, String.valueOf(portForServer));
      jolokia.init(jettyConfig);
      jolokia.start();
      Awaitility.await().atMost(MAX_STARTUP_WAIT).with().pollInterval(STARTUP_POLL)
          .until(() -> canConnect(portForServer));
    } finally {
      stopAndDestroy(jolokia);
      PortManager.release(portForServer);
    }
  }

  @Test
  public void testFromProperties_withUsernameAndPassword() throws Exception {
    JolokiaComponent jolokia = new JolokiaComponent();
    int portForServer = PortManager.nextUnusedPort(18080);
    try {
      Properties jettyConfig = new Properties();
      jettyConfig.setProperty(FromProperties.JOLOKIA_PORT_CFG_KEY, String.valueOf(portForServer));
      jettyConfig.setProperty(FromProperties.JOLOKIA_USERNAME_CFG_KEY, "admin");
      jettyConfig.setProperty(FromProperties.JOLOKIA_PASSWORD_CFG_KEY, "admin");
      jolokia.init(jettyConfig);
      jolokia.start();
      Awaitility.await().atMost(MAX_STARTUP_WAIT).with().pollInterval(STARTUP_POLL)
          .until(() -> canConnect(portForServer));
    } finally {
      stopAndDestroy(jolokia);
      PortManager.release(portForServer);
    }
  }

  @Test
  public void testStartHandlesWorkerBarrierException() throws Exception {
    JolokiaComponent jolokia = new JolokiaComponent();
    int portForServer = PortManager.nextUnusedPort(18080);
    Properties jettyConfig = new Properties();
    jettyConfig.setProperty(FromProperties.JOLOKIA_PORT_CFG_KEY, String.valueOf(portForServer));
    jolokia.init(jettyConfig);
    try (MockedStatic<ManagedThreadFactory> managedThreadFactory = Mockito.mockStatic(ManagedThreadFactory.class)) {
      managedThreadFactory.when(() -> ManagedThreadFactory.createThread(Mockito.anyString(), Mockito.any(Runnable.class)))
          .thenAnswer(invocation -> new Thread(() -> {
            Thread.currentThread().interrupt();
            ((Runnable) invocation.getArgument(1)).run();
          }));

      assertThrows(BrokenBarrierException.class, jolokia::start);
    } finally {
      stopAndDestroy(jolokia);
      PortManager.release(portForServer);
    }
  }

  private void stopAndDestroy(JolokiaComponent component) {
    try {
      if (component != null) {
        component.stop();
        component.destroy();
      }
    } catch (Exception e) {
    }
  }

  private boolean canConnect(int port) {
    try (Socket ignored = new Socket("127.0.0.1", port)) {
      return true;
    } catch (Exception e) {
      return false;
    }
  }

}
