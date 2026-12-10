// Copyright 2000-2020 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.coldFusion;

import java.io.File;

/**
 * Created by fedorkorotkov.
 */
public final class CfmlTestUtil {
  /**
   * The root of the test data directory
   */
  public static final String BASE_TEST_DATA_PATH = findTestDataPath();

  /**
   * The home of the JDK that runs the tests. The mock JDK of the monorepo is not in the IDE distribution.
   */
  public static String getTestJdkPath() {
    return System.getProperty("java.home");
  }

  private static String findTestDataPath() {
    File f = new File("src/test/testData");
    if (f.exists()) {
      return f.getAbsolutePath();
    }

    throw new IllegalStateException("Unable to find testData directory");
  }
}
