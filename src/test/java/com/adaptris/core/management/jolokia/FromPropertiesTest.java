package com.adaptris.core.management.jolokia;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Method;
import java.util.Properties;

import org.eclipse.jetty.util.thread.ThreadPool;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

public class FromPropertiesTest {

  @Test
  public void testConfigureThreadPoolIgnoresNonQueuedThreadPool() throws Exception {
    FromProperties fromProperties = new FromProperties(new Properties());
    Method configureThreadPool = FromProperties.class.getDeclaredMethod("configureThreadPool", ThreadPool.class);
    configureThreadPool.setAccessible(true);

    assertDoesNotThrow(() -> configureThreadPool.invoke(fromProperties, Mockito.mock(ThreadPool.class)));
  }

  @Test
  public void testBuildCreatesServer() throws Exception {
    Properties properties = new Properties();
    properties.setProperty(FromProperties.JOLOKIA_PORT_CFG_KEY, "18091");
    FromProperties fromProperties = new FromProperties(properties);

    assertNotNull(fromProperties.build());
  }
}
