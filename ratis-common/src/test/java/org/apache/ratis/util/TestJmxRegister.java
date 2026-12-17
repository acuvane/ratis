/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.ratis.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.management.ManagementFactory;
import java.util.Collections;

import org.junit.jupiter.api.Test;

public class TestJmxRegister {
  public interface DummyMXBean {
    int getValue();
  }

  static class Dummy implements DummyMXBean {
    @Override
    public int getValue() {
      return 1;
    }
  }

  @Test
  public void testJmxAvailableOnTheJvm() throws Exception {
    assertTrue(JmxRegister.isJmxAvailable());
    assertEquals(ManagementFactory.getRuntimeMXBean().getName(), JmxRegister.getJvmName());

    final JmxRegister register = new JmxRegister();
    final String name = "Ratis:service=TestJmxRegister,id=" + System.nanoTime();
    assertEquals(name, register.register(new Dummy(), Collections.singletonList(() -> name)));
    assertTrue(register.unregister());
    assertFalse(register.unregister());
  }

  @Test
  public void testGcTimesAndThreadDump() {
    assertFalse(JvmPauseMonitor.getGcTimes().isEmpty());
    final StringBuilder dump = new StringBuilder();
    JavaUtils.dumpAllThreads(dump::append);
    assertTrue(dump.length() > 0);
  }
}
